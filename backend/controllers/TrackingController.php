<?php
/**
 * Real-Time GPS Donor Tracking Controller
 * Blood Donor Finder
 */

require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/Validator.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';
require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../core/Geo.php';

class TrackingController {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
        $this->ensureTable();
    }

    private function ensureTable(): void {
        $sql = "
            CREATE TABLE IF NOT EXISTS `donor_tracking_sessions` (
                `id` INT AUTO_INCREMENT PRIMARY KEY,
                `request_id` INT NULL,
                `recipient_id` INT NOT NULL,
                `donor_id` INT NOT NULL,
                `status` ENUM('REQUESTED', 'ACCEPTED', 'REJECTED', 'ACTIVE', 'STOPPED') DEFAULT 'REQUESTED',
                `donor_lat` DECIMAL(10, 7) NULL,
                `donor_lng` DECIMAL(10, 7) NULL,
                `donor_accuracy` FLOAT NULL,
                `distance_km` FLOAT NULL,
                `last_location_update` DATETIME NULL,
                `permission_granted_at` DATETIME NULL,
                `stopped_at` DATETIME NULL,
                `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                FOREIGN KEY (`recipient_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
                FOREIGN KEY (`donor_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
                INDEX `idx_tracking_status` (`status`),
                INDEX `idx_tracking_req` (`request_id`, `donor_id`)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
        ";
        $this->db->exec($sql);
    }

    /**
     * POST /tracking/request
     * Recipient initiates tracking session with donor consent.
     */
    public function requestTracking(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();

        $donorId = (int)($body['donor_id'] ?? 0);
        $requestIdParam = $body['request_id'] ?? null;

        if ($donorId <= 0) {
            Response::error('Invalid donor ID', 422);
        }

        // Verify donor exists
        $stmtDonor = $this->db->prepare('SELECT id, full_name, phone, blood_group, lat, lng, is_available FROM users WHERE id = :id');
        $stmtDonor->execute(['id' => $donorId]);
        $donor = $stmtDonor->fetch();
        if (!$donor) {
            Response::notFound('Donor not found');
        }

        $recipientId = (int)$auth['id'];
        $numericRequestId = null;

        if ($requestIdParam) {
            if (is_numeric($requestIdParam)) {
                $numericRequestId = (int)$requestIdParam;
            } else {
                $stmtReq = $this->db->prepare('SELECT id FROM blood_requests WHERE request_code = :c');
                $stmtReq->execute(['c' => (string)$requestIdParam]);
                $rRow = $stmtReq->fetch();
                if ($rRow) $numericRequestId = (int)$rRow['id'];
            }
        }

        // Check if there is already an active or requested session
        $stmtFind = $this->db->prepare('
            SELECT id, status FROM donor_tracking_sessions 
            WHERE recipient_id = :rid AND donor_id = :did AND status IN ("REQUESTED", "ACCEPTED", "ACTIVE")
            ORDER BY id DESC LIMIT 1
        ');
        $stmtFind->execute(['rid' => $recipientId, 'did' => $donorId]);
        $existing = $stmtFind->fetch();

        if ($existing) {
            $sessionId = (int)$existing['id'];
            $status = $existing['status'];
        } else {
            // Create new tracking session in REQUESTED state
            $stmtInsert = $this->db->prepare('
                INSERT INTO donor_tracking_sessions (request_id, recipient_id, donor_id, status, created_at, updated_at)
                VALUES (:req_id, :rec_id, :donor_id, "REQUESTED", NOW(), NOW())
            ');
            $stmtInsert->execute([
                'req_id' => $numericRequestId,
                'rec_id' => $recipientId,
                'donor_id' => $donorId
            ]);
            $sessionId = (int)$this->db->lastInsertId();
            $status = 'REQUESTED';

            // Send in-app notification to donor asking for tracking permission
            $recipientName = $auth['full_name'] ?? 'A blood recipient';
            $notifCode = 'track_' . mt_rand(1000, 9999);
            $this->db->prepare('
                INSERT INTO notifications (notification_code, user_id, title, message, icon_type, action_route, request_id, is_read, created_at)
                VALUES (:code, :uid, "📍 Live GPS Tracking Request", :msg, "map", :route, :req_id, 0, NOW())
            ')->execute([
                'code' => $notifCode,
                'uid' => $donorId,
                'msg' => "{$recipientName} requested to track your live GPS location for blood donation. Tap to accept or decline.",
                'route' => "/tracking/{$sessionId}",
                'req_id' => $numericRequestId
            ]);
        }

        Response::success('Tracking request initiated. Waiting for donor permission.', [
            'sessionId' => $sessionId,
            'status' => $status,
            'donorId' => $donorId,
            'donorName' => $donor['full_name'],
            'bloodGroup' => $donor['blood_group'],
            'recipientId' => $recipientId,
            'isLiveTrackingActive' => ($status === 'ACTIVE')
        ]);
    }

    /**
     * POST /tracking/{id}/respond
     * Donor accepts or declines tracking request.
     */
    public function respondTracking(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $sessionId = (int)($params['id'] ?? 0);
        $body = Validator::getJsonBody();
        $action = strtolower(trim($body['action'] ?? 'accept'));

        $stmt = $this->db->prepare('SELECT * FROM donor_tracking_sessions WHERE id = :id');
        $stmt->execute(['id' => $sessionId]);
        $session = $stmt->fetch();
        if (!$session) {
            Response::notFound('Tracking session not found');
        }

        $donorId = (int)$auth['id'];
        if ((int)$session['donor_id'] !== $donorId && (int)$auth['id'] !== 1) { // allow if donor or system
            Response::error('Only the targeted donor can accept or decline this tracking request.', 403);
        }

        if ($action === 'accept') {
            // Get donor current location
            $stmtDLoc = $this->db->prepare('SELECT lat, lng, location_accuracy FROM users WHERE id = :id');
            $stmtDLoc->execute(['id' => $donorId]);
            $dLoc = $stmtDLoc->fetch();

            $donorLat = ($dLoc && !empty($dLoc['lat']) && (float)$dLoc['lat'] != 0.0) ? (float)$dLoc['lat'] : null;
            $donorLng = ($dLoc && !empty($dLoc['lng']) && (float)$dLoc['lng'] != 0.0) ? (float)$dLoc['lng'] : null;
            $acc = $dLoc && $dLoc['location_accuracy'] ? (float)$dLoc['location_accuracy'] : null;

            // Get recipient location
            $recLat = null;
            $recLng = null;
            if ($session['request_id']) {
                $sReq = $this->db->prepare('SELECT lat, lng FROM blood_requests WHERE id = :id');
                $sReq->execute(['id' => (int)$session['request_id']]);
                $rRow = $sReq->fetch();
                if ($rRow && !empty($rRow['lat']) && (float)$rRow['lat'] != 0.0) {
                    $recLat = (float)$rRow['lat'];
                    $recLng = (float)$rRow['lng'];
                }
            }
            if ($recLat === null || $recLng === null) {
                $sUser = $this->db->prepare('SELECT lat, lng FROM users WHERE id = :id');
                $sUser->execute(['id' => (int)$session['recipient_id']]);
                $uRow = $sUser->fetch();
                if ($uRow && !empty($uRow['lat']) && (float)$uRow['lat'] != 0.0) {
                    $recLat = (float)$uRow['lat'];
                    $recLng = (float)$uRow['lng'];
                }
            }

            $distKm = ($recLat !== null && $recLng !== null && $donorLat !== null && $donorLng !== null)
                ? Geo::distance($recLat, $recLng, $donorLat, $donorLng)
                : null;

            $stmtUp = $this->db->prepare('
                UPDATE donor_tracking_sessions 
                SET status = "ACTIVE",
                    donor_lat = :dlat,
                    donor_lng = :dlng,
                    donor_accuracy = :acc,
                    distance_km = :dist,
                    permission_granted_at = NOW(),
                    last_location_update = NOW(),
                    updated_at = NOW()
                WHERE id = :id
            ');
            $stmtUp->execute([
                'dlat' => $donorLat,
                'dlng' => $donorLng,
                'acc' => $acc,
                'dist' => $distKm,
                'id' => $sessionId
            ]);

            // Notify recipient
            $this->db->prepare('
                INSERT INTO notifications (notification_code, user_id, title, message, icon_type, action_route, request_id, is_read, created_at)
                VALUES (:code, :uid, "✅ Live Tracking Accepted", :msg, "check", :route, :req_id, 0, NOW())
            ')->execute([
                'code' => 'accept_' . mt_rand(1000, 9999),
                'uid' => (int)$session['recipient_id'],
                'msg' => "Donor has agreed to share live GPS location. Tracking is now active on your map.",
                'route' => "/tracking/{$sessionId}",
                'req_id' => $session['request_id']
            ]);

            Response::success('Tracking accepted! Live GPS sharing is active.', [
                'sessionId' => $sessionId,
                'status' => 'ACTIVE',
                'donorLat' => $donorLat,
                'donorLng' => $donorLng,
                'distanceKm' => $distKm !== null ? round($distKm, 2) : null
            ]);
        } else {
            $this->db->prepare('UPDATE donor_tracking_sessions SET status = "REJECTED", updated_at = NOW() WHERE id = :id')
                ->execute(['id' => $sessionId]);

            // Notify recipient
            $this->db->prepare('
                INSERT INTO notifications (notification_code, user_id, title, message, icon_type, action_route, request_id, is_read, created_at)
                VALUES (:code, :uid, "❌ Tracking Request Declined", :msg, "shield", :route, :req_id, 0, NOW())
            ')->execute([
                'code' => 'decline_' . mt_rand(1000, 9999),
                'uid' => (int)$session['recipient_id'],
                'msg' => "Donor declined live location sharing.",
                'route' => "/tracking/{$sessionId}",
                'req_id' => $session['request_id']
            ]);

            Response::success('Tracking request declined.', [
                'sessionId' => $sessionId,
                'status' => 'REJECTED'
            ]);
        }
    }

    /**
     * POST /tracking/donor-location
     * Donor updates live GPS coordinate.
     */
    public function updateDonorLocation(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();

        $lat = floatval($body['latitude'] ?? $body['lat'] ?? 0.0);
        $lng = floatval($body['longitude'] ?? $body['lng'] ?? 0.0);
        $acc = isset($body['accuracy']) ? floatval($body['accuracy']) : 10.0;

        if (($lat == 0.0 && $lng == 0.0) || $lat < -90.0 || $lat > 90.0 || $lng < -180.0 || $lng > 180.0) {
            Response::error('Invalid GPS coordinates', 422);
        }

        $donorId = (int)$auth['id'];

        // Update user's location and log to location_logs + donors
        $this->db->prepare('
            UPDATE users SET 
                lat = :lat, lng = :lng, location_accuracy = :acc, location_updated_at = NOW(), is_online = 1
            WHERE id = :uid
        ')->execute(['lat' => $lat, 'lng' => $lng, 'acc' => $acc, 'uid' => $donorId]);

        $this->db->prepare('
            INSERT INTO location_logs (user_id, lat, lng, accuracy, recorded_at)
            VALUES (:uid, :lat, :lng, :acc, NOW())
        ')->execute(['uid' => $donorId, 'lat' => $lat, 'lng' => $lng, 'acc' => $acc]);

        require_once __DIR__ . '/../models/Donor.php';
        (new Donor())->syncFromUserId($donorId);

        // Find active tracking sessions for this donor
        $stmtSessions = $this->db->prepare('
            SELECT s.id, s.recipient_id, s.request_id, 
                   COALESCE(NULLIF(r.lat, 0), NULLIF(u.lat, 0)) as rec_lat,
                   COALESCE(NULLIF(r.lng, 0), NULLIF(u.lng, 0)) as rec_lng
            FROM donor_tracking_sessions s
            LEFT JOIN blood_requests r ON r.id = s.request_id
            LEFT JOIN users u ON u.id = s.recipient_id
            WHERE s.donor_id = :did AND s.status = "ACTIVE"
        ');
        $stmtSessions->execute(['did' => $donorId]);
        $activeSessions = $stmtSessions->fetchAll();

        foreach ($activeSessions as $s) {
            $dist = (!empty($s['rec_lat']) && !empty($s['rec_lng']))
                ? Geo::distance((float)$s['rec_lat'], (float)$s['rec_lng'], $lat, $lng)
                : null;
            $this->db->prepare('
                UPDATE donor_tracking_sessions 
                SET donor_lat = :lat, donor_lng = :lng, donor_accuracy = :acc, distance_km = :dist, last_location_update = NOW()
                WHERE id = :sid
            ')->execute([
                'lat' => $lat,
                'lng' => $lng,
                'acc' => $acc,
                'dist' => $dist,
                'sid' => (int)$s['id']
            ]);
        }

        Response::success('Donor live location updated', [
            'latitude' => $lat,
            'longitude' => $lng,
            'activeTrackingSessions' => count($activeSessions)
        ]);
    }

    /**
     * GET /tracking/{id}
     * Recipient reads current session info and donor moving coordinates.
     */
    public function getSession(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $sessionId = (int)($params['id'] ?? 0);

        $stmt = $this->db->prepare('
            SELECT s.*, 
                   d.full_name as donor_name, d.phone as donor_phone, d.blood_group as donor_blood_group,
                   d.area_name as donor_area, d.is_available as donor_available,
                   COALESCE(r.lat, u.lat, 13.0827) as recipient_lat,
                   COALESCE(r.lng, u.lng, 80.2707) as recipient_lng,
                   COALESCE(r.hospital_name, "Current GPS Location") as location_name
            FROM donor_tracking_sessions s
            INNER JOIN users d ON d.id = s.donor_id
            LEFT JOIN blood_requests r ON r.id = s.request_id
            LEFT JOIN users u ON u.id = s.recipient_id
            WHERE s.id = :id
        ');
        $stmt->execute(['id' => $sessionId]);
        $s = $stmt->fetch();

        if (!$s) {
            Response::notFound('Tracking session not found');
        }

        $isActive = ($s['status'] === 'ACTIVE');

        Response::success('Tracking session status', [
            'sessionId' => (int)$s['id'],
            'requestId' => $s['request_id'] ? (int)$s['request_id'] : null,
            'status' => $s['status'],
            'isLiveTrackingActive' => $isActive,
            'donorId' => (int)$s['donor_id'],
            'donorName' => $s['donor_name'],
            'donorPhone' => $s['donor_phone'],
            'donorBloodGroup' => $s['donor_blood_group'],
            'donorArea' => $s['donor_area'] ?? 'Chennai',
            'donorAvailable' => (bool)$s['donor_available'],
            'donorLat' => $isActive ? ($s['donor_lat'] ? (float)$s['donor_lat'] : null) : null,
            'donorLng' => $isActive ? ($s['donor_lng'] ? (float)$s['donor_lng'] : null) : null,
            'donorAccuracy' => $isActive && $s['donor_accuracy'] ? (float)$s['donor_accuracy'] : null,
            'distanceKm' => $isActive && $s['distance_km'] ? round((float)$s['distance_km'], 2) : null,
            'lastLocationUpdate' => $s['last_location_update'],
            'permissionGrantedAt' => $s['permission_granted_at'],
            'recipientLat' => (float)$s['recipient_lat'],
            'recipientLng' => (float)$s['recipient_lng'],
            'recipientLocationName' => $s['location_name']
        ]);
    }

    /**
     * GET /tracking/active?request_id=&donor_id=
     * Queries existing active tracking session for this request & donor.
     */
    public function getActiveSession(): void {
        $auth = AuthMiddleware::authenticate();
        $donorId = (int)($_GET['donor_id'] ?? 0);
        $requestIdParam = $_GET['request_id'] ?? null;

        $numericRequestId = null;
        if ($requestIdParam) {
            if (is_numeric($requestIdParam)) {
                $numericRequestId = (int)$requestIdParam;
            } else {
                $stmtReq = $this->db->prepare('SELECT id FROM blood_requests WHERE request_code = :c');
                $stmtReq->execute(['c' => (string)$requestIdParam]);
                $rRow = $stmtReq->fetch();
                if ($rRow) $numericRequestId = (int)$rRow['id'];
            }
        }

        $sql = '
            SELECT s.*, 
                   d.full_name as donor_name, d.phone as donor_phone, d.blood_group as donor_blood_group,
                   d.area_name as donor_area, d.is_available as donor_available,
                   COALESCE(r.lat, u.lat, 13.0827) as recipient_lat,
                   COALESCE(r.lng, u.lng, 80.2707) as recipient_lng,
                   COALESCE(r.hospital_name, "Current GPS Location") as location_name
            FROM donor_tracking_sessions s
            INNER JOIN users d ON d.id = s.donor_id
            LEFT JOIN blood_requests r ON r.id = s.request_id
            LEFT JOIN users u ON u.id = s.recipient_id
            WHERE s.recipient_id = :rid
        ';
        $params = ['rid' => (int)$auth['id']];

        if ($donorId > 0) {
            $sql .= ' AND s.donor_id = :did';
            $params['did'] = $donorId;
        }
        if ($numericRequestId) {
            $sql .= ' AND s.request_id = :reqid';
            $params['reqid'] = $numericRequestId;
        }

        $sql .= ' ORDER BY s.id DESC LIMIT 1';

        $stmt = $this->db->prepare($sql);
        $stmt->execute($params);
        $s = $stmt->fetch();

        if (!$s) {
            Response::notFound('No active tracking session found');
        }

        $isActive = ($s['status'] === 'ACTIVE');

        Response::success('Active tracking session', [
            'sessionId' => (int)$s['id'],
            'requestId' => $s['request_id'] ? (int)$s['request_id'] : null,
            'status' => $s['status'],
            'isLiveTrackingActive' => $isActive,
            'donorId' => (int)$s['donor_id'],
            'donorName' => $s['donor_name'],
            'donorPhone' => $s['donor_phone'],
            'donorBloodGroup' => $s['donor_blood_group'],
            'donorArea' => $s['donor_area'] ?? 'Chennai',
            'donorAvailable' => (bool)$s['donor_available'],
            'donorLat' => $isActive ? ($s['donor_lat'] ? (float)$s['donor_lat'] : null) : null,
            'donorLng' => $isActive ? ($s['donor_lng'] ? (float)$s['donor_lng'] : null) : null,
            'donorAccuracy' => $isActive && $s['donor_accuracy'] ? (float)$s['donor_accuracy'] : null,
            'distanceKm' => $isActive && $s['distance_km'] ? round((float)$s['distance_km'], 2) : null,
            'lastLocationUpdate' => $s['last_location_update'],
            'permissionGrantedAt' => $s['permission_granted_at'],
            'recipientLat' => (float)$s['recipient_lat'],
            'recipientLng' => (float)$s['recipient_lng'],
            'recipientLocationName' => $s['location_name']
        ]);
    }

    /**
     * POST /tracking/{id}/stop
     * Stop active tracking session.
     */
    public function stopTracking(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $sessionId = (int)($params['id'] ?? 0);

        $stmt = $this->db->prepare('SELECT * FROM donor_tracking_sessions WHERE id = :id');
        $stmt->execute(['id' => $sessionId]);
        $s = $stmt->fetch();
        if (!$s) {
            Response::notFound('Tracking session not found');
        }

        $userId = (int)$auth['id'];
        if ($userId !== (int)$s['recipient_id'] && $userId !== (int)$s['donor_id'] && $userId !== 1) {
            Response::error('You do not have permission to stop this session', 403);
        }

        $this->db->prepare('
            UPDATE donor_tracking_sessions 
            SET status = "STOPPED", stopped_at = NOW(), updated_at = NOW() 
            WHERE id = :id
        ')->execute(['id' => $sessionId]);

        // Notify other party
        $notifyTarget = ($userId === (int)$s['recipient_id']) ? (int)$s['donor_id'] : (int)$s['recipient_id'];
        $this->db->prepare('
            INSERT INTO notifications (notification_code, user_id, title, message, icon_type, action_route, request_id, is_read, created_at)
            VALUES (:code, :uid, "🛑 Tracking Session Stopped", :msg, "shield", :route, :req_id, 0, NOW())
        ')->execute([
            'code' => 'stop_' . mt_rand(1000, 9999),
            'uid' => $notifyTarget,
            'msg' => "Live GPS tracking session has been stopped.",
            'route' => "/tracking/{$sessionId}",
            'req_id' => $s['request_id']
        ]);

        Response::success('Tracking session stopped successfully', [
            'sessionId' => $sessionId,
            'status' => 'STOPPED'
        ]);
    }

    /**
     * GET /tracking/request/{id}
     * Strictly private: only the recipient who created the request and the donor who accepted it can view.
     */
    public function getRequestLiveTracking(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $userId = (int)$auth['id'];
        $requestId = (int)($params['id'] ?? 0);

        $stmt = $this->db->prepare('
            SELECT r.*, d.full_name as donor_name
            FROM blood_requests r
            LEFT JOIN users d ON d.id = r.accepted_donor_id
            WHERE r.id = :id
            LIMIT 1
        ');
        $stmt->execute(['id' => $requestId]);
        $req = $stmt->fetch();
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $recipientId = (int)$req['recipient_id'];
        $acceptedDonorId = (int)($req['accepted_donor_id'] ?? 0);
        if ($userId !== $recipientId && ($acceptedDonorId === 0 || $userId !== $acceptedDonorId)) {
            Response::error('Access denied: only the request recipient and accepted donor can view private live tracking.', 403);
        }

        $activeStatuses = ['ACCEPTED', 'DONOR_SELECTED', 'TRAVELLING', 'REACHED_HOSPITAL', 'DONOR_REACHED'];
        if (!in_array(strtoupper((string)$req['status']), $activeStatuses, true) || $acceptedDonorId === 0) {
            Response::success('Private live tracking is not active for this request.', [
                'can_view' => false,
                'request_status' => $req['status'],
                'tracking' => null
            ]);
        }

        $sStmt = $this->db->prepare('
            SELECT * FROM donor_tracking_sessions
            WHERE request_id = :rid AND donor_id = :did
            ORDER BY id DESC LIMIT 1
        ');
        $sStmt->execute(['rid' => $requestId, 'did' => $acceptedDonorId]);
        $session = $sStmt->fetch();

        if (!$session || $session['status'] === 'STOPPED') {
            Response::success('Donor is not currently sharing live information.', [
                'can_view' => true,
                'request_status' => $req['status'],
                'is_sharing' => false,
                'tracking' => null
            ]);
        }

        Response::success('Private live tracking retrieved.', [
            'can_view' => true,
            'request_status' => $req['status'],
            'is_sharing' => true,
            'tracking' => [
                'session_id' => (int)$session['id'],
                'request_id' => $requestId,
                'donor_id' => $acceptedDonorId,
                'donor_name' => $req['donor_name'] ?? 'Donor',
                'donor_lat' => $session['donor_lat'] !== null ? (float)$session['donor_lat'] : null,
                'donor_lng' => $session['donor_lng'] !== null ? (float)$session['donor_lng'] : null,
                'availability_status' => $session['availability_status'] ?? 'AVAILABLE',
                'travel_status' => $session['travel_status'] ?? 'PREPARING',
                'eta_text' => $session['eta_text'] ?? '',
                'status_message' => $session['status_message'] ?? '',
                'last_location_update' => $session['last_location_update'] ?? $session['updated_at'],
                'hospital_name' => $req['hospital_name'] ?? '',
                'hospital_lat' => $req['lat'] !== null ? (float)$req['lat'] : null,
                'hospital_lng' => $req['lng'] !== null ? (float)$req['lng'] : null
            ]
        ]);
    }

    /**
     * POST /tracking/live-update
     * Accepted donor updates private live location, availability, travel status, ETA, message, or stops sharing.
     */
    public function updateRequestLiveInfo(): void {
        $auth = AuthMiddleware::authenticate();
        $donorId = (int)$auth['id'];
        $body = json_decode(file_get_contents('php://input'), true) ?? [];

        $requestId = (int)($body['request_id'] ?? 0);
        if ($requestId <= 0) {
            Response::error('request_id is required', 422);
        }

        $stmt = $this->db->prepare('SELECT * FROM blood_requests WHERE id = :id LIMIT 1');
        $stmt->execute(['id' => $requestId]);
        $req = $stmt->fetch();
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        if ((int)($req['accepted_donor_id'] ?? 0) !== $donorId) {
            Response::error('Only the donor who accepted this request can update live information.', 403);
        }

        $activeStatuses = ['ACCEPTED', 'DONOR_SELECTED', 'TRAVELLING', 'REACHED_HOSPITAL', 'DONOR_REACHED'];
        if (!in_array(strtoupper((string)$req['status']), $activeStatuses, true)) {
            Response::error('Live sharing is only available for active accepted requests.', 422);
        }

        $isSharing = !isset($body['is_sharing']) || (bool)$body['is_sharing'];
        $recipientId = (int)$req['recipient_id'];

        $existingStmt = $this->db->prepare('
            SELECT id FROM donor_tracking_sessions
            WHERE request_id = :rid AND donor_id = :did
            ORDER BY id DESC LIMIT 1
        ');
        $existingStmt->execute(['rid' => $requestId, 'did' => $donorId]);
        $existing = $existingStmt->fetch();

        if (!$isSharing) {
            if ($existing) {
                $this->db->prepare('
                    UPDATE donor_tracking_sessions
                    SET status = "STOPPED", stopped_at = NOW(), updated_at = NOW()
                    WHERE id = :id
                ')->execute(['id' => $existing['id']]);
            }
            Response::success('Live information sharing stopped.', ['is_sharing' => false]);
        }

        $lat = isset($body['lat']) && $body['lat'] !== '' ? (float)$body['lat'] : null;
        $lng = isset($body['lng']) && $body['lng'] !== '' ? (float)$body['lng'] : null;
        $accuracy = isset($body['accuracy']) ? (float)$body['accuracy'] : null;
        $availability = trim((string)($body['availability_status'] ?? 'AVAILABLE'));
        $travelStatus = trim((string)($body['travel_status'] ?? 'PREPARING'));
        $etaText = trim((string)($body['eta_text'] ?? ''));
        $statusMessage = trim((string)($body['status_message'] ?? ''));

        if ($existing) {
            $this->db->prepare('
                UPDATE donor_tracking_sessions
                SET status = "ACTIVE",
                    donor_lat = COALESCE(:lat, donor_lat),
                    donor_lng = COALESCE(:lng, donor_lng),
                    donor_accuracy = COALESCE(:acc, donor_accuracy),
                    availability_status = :avail,
                    travel_status = :travel,
                    eta_text = :eta,
                    status_message = :msg,
                    last_location_update = NOW(),
                    stopped_at = NULL,
                    updated_at = NOW()
                WHERE id = :id
            ')->execute([
                'lat' => $lat,
                'lng' => $lng,
                'acc' => $accuracy,
                'avail' => $availability,
                'travel' => $travelStatus,
                'eta' => $etaText,
                'msg' => $statusMessage,
                'id' => $existing['id']
            ]);
        } else {
            $this->db->prepare('
                INSERT INTO donor_tracking_sessions
                    (request_id, recipient_id, donor_id, status, donor_lat, donor_lng, donor_accuracy,
                     availability_status, travel_status, eta_text, status_message, last_location_update, permission_granted_at, created_at)
                VALUES
                    (:rid, :rec_id, :did, "ACTIVE", :lat, :lng, :acc, :avail, :travel, :eta, :msg, NOW(), NOW(), NOW())
            ')->execute([
                'rid' => $requestId,
                'rec_id' => $recipientId,
                'did' => $donorId,
                'lat' => $lat,
                'lng' => $lng,
                'acc' => $accuracy,
                'avail' => $availability,
                'travel' => $travelStatus,
                'eta' => $etaText,
                'msg' => $statusMessage
            ]);
        }

        // Notify recipient of live update
        $summaryParts = array_filter([
            $travelStatus ? str_replace('_', ' ', $travelStatus) : null,
            $etaText ? "ETA: {$etaText}" : null,
            $statusMessage ?: null
        ]);
        $notifBody = !empty($summaryParts)
            ? implode(' · ', $summaryParts)
            : 'Donor updated their live location and status.';

        $this->db->prepare('
            INSERT INTO notifications (user_id, title, body, type, is_read, reference_id, created_at)
            VALUES (:uid, "Donor Live Update", :body, "TRACKING_UPDATE", 0, :ref, NOW())
        ')->execute([
            'uid' => $recipientId,
            'body' => $notifBody,
            'ref' => $requestId
        ]);

        Response::success('Live information updated.', [
            'is_sharing' => true,
            'request_id' => $requestId,
            'availability_status' => $availability,
            'travel_status' => $travelStatus,
            'eta_text' => $etaText,
            'status_message' => $statusMessage
        ]);
    }
}

