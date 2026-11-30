<?php
/**
 * Geofencing & Proximity Notification Service
 * Blood Donor Finder
 */

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../core/Geo.php';
require_once __DIR__ . '/FcmService.php';

class GeofenceService {
    private PDO $db;
    private FcmService $fcm;

    public function __construct() {
        $this->db = Database::getConnection();
        $this->fcm = new FcmService();
    }

    /**
     * Finds candidate donors within radius_km of the request hospital coordinates
     * using Bounding-Box Index Pre-filtering + SQL Haversine Distance.
     */
    public function findDonorsInRange(int $requestId, float $radiusKm, bool $checkAlertSettings = true): array {
        // 1. Fetch request details
        $stmt = $this->db->prepare('SELECT * FROM blood_requests WHERE id = :id LIMIT 1');
        $stmt->execute(['id' => $requestId]);
        $req = $stmt->fetch();
        if (!$req) {
            return [];
        }

        $hospitalLat = (float)$req['lat'];
        $hospitalLng = (float)$req['lng'];
        $bloodGroup = strtoupper(trim($req['blood_group']));

        // 2. Compute Haversine distance against registered available donors
        $effLat = "COALESCE(NULLIF(d.latitude, 0), NULLIF(u.lat, 0))";
        $effLng = "COALESCE(NULLIF(d.longitude, 0), NULLIF(u.lng, 0))";
        $haversine = Geo::getHaversineSql($hospitalLat, $hospitalLng, $effLat, $effLng);

        // 3. Query opted-in available donors from `donors` joined with `users`
        $sql = "
            SELECT
                u.id, d.donor_id, d.full_name,
                COALESCE(NULLIF(d.phone_number, ''), NULLIF(u.phone, '')) as phone,
                d.blood_group,
                {$effLat} as lat, {$effLng} as lng,
                u.fcm_token, d.last_donation_date,
                COALESCE(s.alert_radius_km, 5.0) as donor_alert_radius_km,
                COALESCE(s.nearby_requests_alert, 1) as nearby_requests_alert,
                COALESCE(s.urgent_alerts, 1) as urgent_alerts,
                DATEDIFF(NOW(), COALESCE(d.last_donation_date, '2025-01-01')) as days_rested,
                CASE WHEN {$effLat} IS NOT NULL AND {$effLng} IS NOT NULL THEN {$haversine} ELSE NULL END as distance_km
            FROM donors d
            INNER JOIN users u ON u.id = d.user_id
            LEFT JOIN donor_settings s ON s.user_id = u.id
            INNER JOIN blood_compatibility c
                ON c.recipient_group = :recip_group
                AND c.donor_group = d.blood_group
                AND c.is_compatible = 1
            WHERE d.availability_status = 'available'
              AND u.`current_role` = 'Donor'
              AND u.is_available = 1
              AND COALESCE(u.is_demo, 0) = 0
              AND COALESCE(u.email, '') NOT LIKE '%@example.com'
              AND d.user_id != :recip_user_id
            HAVING (distance_km IS NULL OR distance_km <= :radius_km)
        ";

        if ($checkAlertSettings) {
            $sql .= " AND (distance_km IS NULL OR distance_km <= donor_alert_radius_km) AND nearby_requests_alert = 1";
        }

        $sql .= " ORDER BY (distance_km IS NULL) ASC, distance_km ASC";

        $stmtDonors = $this->db->prepare($sql);
        $stmtDonors->execute([
            'recip_group' => $bloodGroup,
            'recip_user_id' => $req['recipient_id'],
            'radius_km' => $radiusKm
        ]);

        return $stmtDonors->fetchAll();
    }

    /**
     * Broadcasts emergency geofence notifications to all matching donors in range.
     * Inserts request_donor_matches, notifications rows, request_timeline, and sends FCM pushes.
     */
    public function notifyDonorsInRange(int $requestId, float $radiusKm): array {
        $donors = $this->findDonorsInRange($requestId, $radiusKm, false);

        // Fetch request info
        $stmt = $this->db->prepare('SELECT * FROM blood_requests WHERE id = :id LIMIT 1');
        $stmt->execute(['id' => $requestId]);
        $req = $stmt->fetch();

        $notifiedCount = 0;
        $notifiedDonorIds = [];

        foreach ($donors as $donor) {
            $donorId = (int)$donor['id'];

            // Check if already matched
            $stmtCheck = $this->db->prepare('SELECT id FROM request_donor_matches WHERE request_id = :rid AND donor_id = :did');
            $stmtCheck->execute(['rid' => $requestId, 'did' => $donorId]);
            $exists = $stmtCheck->fetch();

            $dist = (float)$donor['distance_km'];
            $restDays = (int)$donor['days_rested'];

            // Match score calculation
            $bloodScore = ($donor['blood_group'] === $req['blood_group']) ? 40 : 30;
            $distFactor = max(0.0, 1.0 - ($dist / 20.0));
            $distScore = (int)round(30.0 * pow($distFactor, 1.3));
            $restScore = ($restDays >= 90) ? 20 : 10;
            $relScore = 10;
            $totalScore = min(100, $bloodScore + $distScore + $restScore + $relScore);

            $reason = ($donor['blood_group'] === $req['blood_group'])
                ? "Exact match, {$dist} km away at {$req['hospital_name']}."
                : "Compatible match, {$dist} km away.";

            if (!$exists) {
                // Insert into request_donor_matches
                $stmtInsert = $this->db->prepare('
                    INSERT INTO request_donor_matches (
                        request_id, donor_id, score, blood_score, distance_score, 
                        rest_score, reliability_score, distance_km, reason, notified, notified_at, status
                    ) VALUES (
                        :rid, :did, :score, :b_score, :d_score,
                        :r_score, :rel_score, :dist, :reason, 1, NOW(), "PENDING"
                    )
                ');
                $stmtInsert->execute([
                    'rid' => $requestId,
                    'did' => $donorId,
                    'score' => $totalScore,
                    'b_score' => $bloodScore,
                    'd_score' => $distScore,
                    'r_score' => $restScore,
                    'rel_score' => $relScore,
                    'dist' => $dist,
                    'reason' => $reason
                ]);

                // Create in-app notification row
                $notifCode = 'n' . mt_rand(1000, 9999);
                $stmtNotif = $this->db->prepare('
                    INSERT INTO notifications (notification_code, user_id, title, message, icon_type, action_route, request_id, is_read, created_at)
                    VALUES (:code, :uid, :title, :msg, "radar", :route, :req_id, 0, NOW())
                ');
                $stmtNotif->execute([
                    'code' => $notifCode,
                    'uid' => $donorId,
                    'title' => "Emergency {$req['blood_group']} Request nearby",
                    'msg' => "{$req['units_needed']} unit(s) needed at {$req['hospital_name']} ({$dist} km away).",
                    'route' => "donor_response",
                    'req_id' => $requestId
                ]);

                // Send Push Notification
                if (!empty($donor['fcm_token'])) {
                    $this->fcm->sendToDevice(
                        $donor['fcm_token'],
                        "ðŸš¨ Emergency {$req['blood_group']} Blood Request",
                        "Needed at {$req['hospital_name']} ({$dist} km away). Can you donate?",
                        [
                            'request_id' => (string)$requestId,
                            'request_code' => $req['request_code'],
                            'urgency' => $req['urgency']
                        ]
                    );
                }

                $notifiedCount++;
                $notifiedDonorIds[] = $donorId;
            }
        }

        // Update request alert radius & timeline
        $stmtUpdate = $this->db->prepare('
            UPDATE blood_requests 
            SET alert_radius_km = :radius, updated_at = NOW() 
            WHERE id = :id
        ');
        $stmtUpdate->execute(['radius' => $radiusKm, 'id' => $requestId]);

        // Insert timeline event
        $stmtTimeline = $this->db->prepare('
            INSERT INTO request_timeline (request_id, stage, title, description, actor_id, created_at)
            VALUES (:rid, "BROADCASTED", :title, :desc, :actor_id, NOW())
        ');
        $stmtTimeline->execute([
            'rid' => $requestId,
            'title' => "Geofence Alert Dispatched ({$radiusKm} km)",
            'desc' => "Notified {$notifiedCount} verified nearby donors around {$req['hospital_name']}.",
            'actor_id' => $req['recipient_id']
        ]);

        return [
            'request_id' => $requestId,
            'radius_km' => $radiusKm,
            'donors_notified' => $notifiedCount,
            'total_in_range' => count($donors)
        ];
    }

    /**
     * Returns list of geofences the Android phone should register:
     * - The donor's home area geofence
     * - Top nearest active requests (up to 20)
     */
    public function getGeofencesForUser(int $userId): array {
        $stmtUser = $this->db->prepare('
            SELECT u.id, u.lat, u.lng, u.area_name, COALESCE(s.alert_radius_km, 5.0) as radius_km
            FROM users u
            LEFT JOIN donor_settings s ON s.user_id = u.id
            WHERE u.id = :id
        ');
        $stmtUser->execute(['id' => $userId]);
        $user = $stmtUser->fetch();
        if (!$user) {
            return [];
        }

        $geofences = [];

        // 1. Donor's home area geofence
        if (!empty($user['lat']) && !empty($user['lng'])) {
            $geofences[] = [
                'id' => "geo_home_{$user['id']}",
                'type' => 'donor_area',
                'title' => 'Home Area Alert Zone',
                'lat' => (float)$user['lat'],
                'lng' => (float)$user['lng'],
                'radius_m' => (float)$user['radius_km'] * 1000.0,
                'request_id' => null
            ];
        }

        // 2. Active emergency requests around the user (up to 19 nearest)
        $userLat = (float)($user['lat'] ?? 12.9784);
        $userLng = (float)($user['lng'] ?? 77.6408);
        $haversine = Geo::getHaversineSql($userLat, $userLng, 'r.lat', 'r.lng');

        $stmtReqs = $this->db->prepare("
            SELECT r.id, r.request_code, r.hospital_name, r.lat, r.lng, r.alert_radius_km, {$haversine} as distance_km
            FROM blood_requests r
            WHERE r.status = 'PENDING'
            ORDER BY distance_km ASC
            LIMIT 19
        ");
        $stmtReqs->execute();
        $requests = $stmtReqs->fetchAll();

        foreach ($requests as $r) {
            $geofences[] = [
                'id' => "geo_req_{$r['id']}",
                'type' => 'request_hospital',
                'title' => "Hospital: {$r['hospital_name']} (#{$r['request_code']})",
                'lat' => (float)$r['lat'],
                'lng' => (float)$r['lng'],
                'radius_m' => (float)$r['alert_radius_km'] * 1000.0,
                'request_id' => (int)$r['id']
            ];
        }

        return $geofences;
    }
}

