<?php
/**
 * Emergency Blood Request Model
 * Handles the dedicated Emergency Blood Request lifecycle, matching, and responses.
 */

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../core/Geo.php';

class EmergencyRequestModel {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    /**
     * Create dedicated emergency request with anti-duplicate protection.
     */
    public function create(int $requesterId, array $data): array {
        // Prevent duplicate submissions within last 5 minutes for same patient and blood group
        $stmtCheck = $this->db->prepare('
            SELECT id, emergency_code FROM emergency_requests 
            WHERE requester_id = :uid 
              AND blood_group = :bg 
              AND patient_name = :pname 
              AND request_status NOT IN ("FULFILLED", "CANCELLED", "EXPIRED")
              AND created_at >= DATE_SUB(NOW(), INTERVAL 5 MINUTE)
            LIMIT 1
        ');
        $stmtCheck->execute([
            'uid' => $requesterId,
            'bg' => strtoupper(trim($data['blood_group'])),
            'pname' => trim($data['patient_name'] ?? 'Patient')
        ]);
        $existing = $stmtCheck->fetch();
        if ($existing) {
            return $this->findById((int)$existing['id']);
        }

        $code = 'EMG' . mt_rand(1000, 9999);
        $lat = (float)($data['hospital_latitude'] ?? $data['lat'] ?? 13.0805);
        $lng = (float)($data['hospital_longitude'] ?? $data['lng'] ?? 80.2801);

        $stmt = $this->db->prepare('
            INSERT INTO emergency_requests (
                emergency_code, requester_id, patient_name, patient_age, blood_group,
                units_required, hospital_name, hospital_address, hospital_latitude, hospital_longitude,
                contact_name, contact_phone, urgency, required_datetime, additional_notes,
                search_radius_km, request_status, created_at, updated_at
            ) VALUES (
                :code, :uid, :pname, :page, :bg,
                :units, :hname, :haddr, :lat, :lng,
                :cname, :cphone, :urgency, :req_time, :notes,
                :radius, "CREATED", NOW(), NOW()
            )
        ');

        $stmt->execute([
            'code' => $code,
            'uid' => $requesterId,
            'pname' => trim($data['patient_name'] ?? 'Emergency Patient'),
            'page' => (int)($data['patient_age'] ?? 30),
            'bg' => strtoupper(trim($data['blood_group'])),
            'units' => (int)($data['units_required'] ?? $data['units'] ?? 1),
            'hname' => trim($data['location_name'] ?? $data['hospital_name'] ?? 'Recipient GPS Location'),
            'haddr' => trim($data['location_address'] ?? $data['hospital_address'] ?? 'Current GPS Location, Chennai'),
            'lat' => $lat,
            'lng' => $lng,
            'cname' => trim($data['contact_name'] ?? 'Contact Person'),
            'cphone' => trim($data['contact_phone'] ?? '+919840123456'),
            'urgency' => strtoupper($data['urgency'] ?? 'URGENT'),
            'req_time' => trim($data['required_datetime'] ?? $data['needed_by'] ?? 'Immediate'),
            'notes' => $data['additional_notes'] ?? null,
            'radius' => (float)($data['search_radius_km'] ?? 5.0)
        ]);

        $id = (int)$this->db->lastInsertId();

        // Audit log
        $this->logAction($id, $requesterId, 'CREATED', "Emergency request {$code} created");

        return $this->findById($id);
    }

    public function findById(int $id): ?array {
        $stmt = $this->db->prepare('
            SELECT e.*, u.full_name as requester_name, u.phone as requester_phone,
                   d.full_name as accepted_donor_name, d.phone as accepted_donor_phone,
                   (SELECT COUNT(*) FROM emergency_donor_responses r WHERE r.emergency_request_id = e.id) as notified_count,
                   (SELECT COUNT(*) FROM emergency_donor_responses r WHERE r.emergency_request_id = e.id AND r.response_status = "ACCEPTED") as accepted_count,
                   (SELECT COUNT(*) FROM emergency_donor_responses r WHERE r.emergency_request_id = e.id AND r.response_status = "REJECTED") as rejected_count
            FROM emergency_requests e
            INNER JOIN users u ON u.id = e.requester_id
            LEFT JOIN users d ON d.id = e.accepted_donor_id
            WHERE e.id = :id
            LIMIT 1
        ');
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();
        return $row ? $this->formatRow($row) : null;
    }

    public function findByCode(string $code): ?array {
        $stmt = $this->db->prepare('SELECT id FROM emergency_requests WHERE emergency_code = :c LIMIT 1');
        $stmt->execute(['c' => $code]);
        $row = $stmt->fetch();
        return $row ? $this->findById((int)$row['id']) : null;
    }

    public function listActive(int $limit = 20): array {
        $stmt = $this->db->prepare('
            SELECT e.*, u.full_name as requester_name, u.phone as requester_phone,
                   d.full_name as accepted_donor_name, d.phone as accepted_donor_phone,
                   (SELECT COUNT(*) FROM emergency_donor_responses r WHERE r.emergency_request_id = e.id) as notified_count
            FROM emergency_requests e
            INNER JOIN users u ON u.id = e.requester_id
            LEFT JOIN users d ON d.id = e.accepted_donor_id
            WHERE e.request_status NOT IN ("FULFILLED", "CANCELLED", "EXPIRED")
            ORDER BY e.created_at DESC
            LIMIT :lim
        ');
        $stmt->bindValue(':lim', $limit, PDO::PARAM_INT);
        $stmt->execute();
        return array_map([$this, 'formatRow'], $stmt->fetchAll());
    }

    /**
     * Finds and alerts matching donors within search radius.
     */
    public function dispatchEmergencyAlerts(int $emergencyId, float $radiusKm): array {
        $emg = $this->findById($emergencyId);
        if (!$emg) return [];

        $hLat = (float)$emg['hospitalLatitude'];
        $hLng = (float)$emg['hospitalLongitude'];
        $bg = $emg['bloodGroup'];

        // Geodesic search for donors from dedicated donors table
        $box = Geo::boundingBox($hLat, $hLng, $radiusKm);
        $effLat = "COALESCE(NULLIF(d.latitude, 0), NULLIF(u.lat, 0))";
        $effLng = "COALESCE(NULLIF(d.longitude, 0), NULLIF(u.lng, 0))";
        $haversine = Geo::getHaversineSql($hLat, $hLng, $effLat, $effLng);

        $sql = "
            SELECT d.user_id as id, d.full_name,
                   COALESCE(NULLIF(d.phone_number, ''), NULLIF(u.phone, '')) as phone,
                   d.blood_group, {$effLat} as lat, {$effLng} as lng, u.is_demo,
                   {$haversine} as distance_km
            FROM donors d
            INNER JOIN users u ON u.id = d.user_id
            INNER JOIN blood_compatibility c 
                ON c.recipient_group = :bg 
                AND c.donor_group = d.blood_group 
                AND c.is_compatible = 1
            WHERE d.availability_status = 'available'
              AND u.`current_role` = 'Donor'
              AND COALESCE(u.is_demo, 0) = 0
              AND u.is_available = 1
              AND u.is_location_sharing_enabled = 1
              AND d.user_id != :req_id
              AND {$effLat} BETWEEN :min_lat AND :max_lat
              AND {$effLng} BETWEEN :min_lng AND :max_lng
            HAVING distance_km <= :rad
            ORDER BY distance_km ASC
        ";

        $stmt = $this->db->prepare($sql);
        $stmt->execute([
            'bg' => $bg,
            'req_id' => $emg['requesterId'],
            'min_lat' => $box['min_lat'],
            'max_lat' => $box['max_lat'],
            'min_lng' => $box['min_lng'],
            'max_lng' => $box['max_lng'],
            'rad' => $radiusKm
        ]);
        $donors = $stmt->fetchAll();

        $dispatched = [];
        foreach ($donors as $d) {
            $did = (int)$d['id'];
            $dist = (float)$d['distance_km'];

            // Insert into emergency_donor_responses (ignore if already notified in earlier tier)
            $stmtInsert = $this->db->prepare('
                INSERT IGNORE INTO emergency_donor_responses (
                    emergency_request_id, donor_id, distance_km, notification_status, response_status, notified_at
                ) VALUES (:eid, :did, :dist, "SENT", "PENDING", NOW())
            ');
            $stmtInsert->execute([
                'eid' => $emergencyId,
                'did' => $did,
                'dist' => $dist
            ]);

            if ($stmtInsert->rowCount() > 0) {
                // In-app notification
                $notifCode = 'emg_' . mt_rand(1000, 9999);
                $msg = "EMERGENCY: {$bg} blood required urgently at {$emg['hospitalName']}. You are {$dist} km away.";
                $this->db->prepare('
                    INSERT INTO notifications (notification_code, user_id, title, message, icon_type, action_route, request_id, is_read, created_at)
                    VALUES (:code, :uid, "🚨 CRITICAL BLOOD ALERT", :msg, "shield", :route, :req_id, 0, NOW())
                ')->execute([
                    'code' => $notifCode,
                    'uid' => $did,
                    'msg' => $msg,
                    'route' => "/emergency/{$emergencyId}",
                    'req_id' => $emergencyId
                ]);

                $dispatched[] = [
                    'donor_id' => $did,
                    'full_name' => $d['full_name'],
                    'blood_group' => $d['blood_group'],
                    'distance_km' => $dist
                ];
            }
        }

        // Update emergency status to DONORS_NOTIFIED if previously CREATED
        $this->db->prepare('
            UPDATE emergency_requests 
            SET request_status = "DONORS_NOTIFIED", search_radius_km = :r, updated_at = NOW() 
            WHERE id = :id AND request_status IN ("CREATED", "SEARCHING")
        ')->execute(['r' => $radiusKm, 'id' => $emergencyId]);

        $this->logAction($emergencyId, $emg['requesterId'], 'NOTIFIED', count($dispatched) . " donors notified at {$radiusKm} km radius");

        return $dispatched;
    }

    /**
     * Donor accepts emergency request.
     */
    public function acceptEmergency(int $emergencyId, int $donorId): bool {
        // Concurrency protection: check if request already fulfilled or accepted
        $stmt = $this->db->prepare('SELECT id, request_status, accepted_donor_id FROM emergency_requests WHERE id = :id FOR UPDATE');
        $stmt->execute(['id' => $emergencyId]);
        $emg = $stmt->fetch();
        if (!$emg || in_array($emg['request_status'], ['FULFILLED', 'CANCELLED', 'EXPIRED'])) {
            return false;
        }

        // Update response record
        $this->db->prepare('
            UPDATE emergency_donor_responses 
            SET response_status = "ACCEPTED", responded_at = NOW() 
            WHERE emergency_request_id = :eid AND donor_id = :did
        ')->execute(['eid' => $emergencyId, 'did' => $donorId]);

        // Assign donor to emergency request
        $this->db->prepare('
            UPDATE emergency_requests 
            SET request_status = "DONOR_ACCEPTED", accepted_donor_id = :did, updated_at = NOW() 
            WHERE id = :id
        ')->execute(['did' => $donorId, 'id' => $emergencyId]);

        $this->logAction($emergencyId, $donorId, 'ACCEPTED', "Donor accepted emergency assignment");
        return true;
    }

    /**
     * Donor rejects emergency request.
     */
    public function rejectEmergency(int $emergencyId, int $donorId): bool {
        $this->db->prepare('
            UPDATE emergency_donor_responses 
            SET response_status = "REJECTED", responded_at = NOW() 
            WHERE emergency_request_id = :eid AND donor_id = :did
        ')->execute(['eid' => $emergencyId, 'did' => $donorId]);

        $this->logAction($emergencyId, $donorId, 'REJECTED', "Donor declined emergency request");
        return true;
    }

    /**
     * Cancel emergency request.
     */
    public function cancelEmergency(int $emergencyId, int $requesterId): bool {
        $ok = $this->db->prepare('
            UPDATE emergency_requests 
            SET request_status = "CANCELLED", closed_at = NOW(), updated_at = NOW() 
            WHERE id = :id AND requester_id = :uid
        ')->execute(['id' => $emergencyId, 'uid' => $requesterId]);

        $this->logAction($emergencyId, $requesterId, 'CANCELLED', "Requester cancelled emergency");
        return $ok;
    }

    /**
     * Close / fulfill emergency request.
     */
    public function closeEmergency(int $emergencyId, int $requesterId): bool {
        $ok = $this->db->prepare('
            UPDATE emergency_requests 
            SET request_status = "FULFILLED", closed_at = NOW(), updated_at = NOW() 
            WHERE id = :id AND requester_id = :uid
        ')->execute(['id' => $emergencyId, 'uid' => $requesterId]);

        $this->logAction($emergencyId, $requesterId, 'FULFILLED', "Emergency blood donation marked fulfilled");
        return $ok;
    }

    /**
     * Get tracking details and responses.
     */
    public function getTracking(int $emergencyId): ?array {
        $emg = $this->findById($emergencyId);
        if (!$emg) return null;

        $stmtResponses = $this->db->prepare('
            SELECT r.*, u.full_name as donor_name, u.phone as donor_phone, u.blood_group as donor_blood_group,
                   u.area_name as donor_area, u.is_demo
            FROM emergency_donor_responses r
            INNER JOIN users u ON u.id = r.donor_id
            WHERE r.emergency_request_id = :eid
            ORDER BY r.response_status ASC, r.distance_km ASC
        ');
        $stmtResponses->execute(['eid' => $emergencyId]);
        $responses = $stmtResponses->fetchAll();

        $stmtAudit = $this->db->prepare('
            SELECT * FROM emergency_audit_logs 
            WHERE emergency_request_id = :eid 
            ORDER BY created_at ASC
        ');
        $stmtAudit->execute(['eid' => $emergencyId]);
        $auditLogs = $stmtAudit->fetchAll();

        return [
            'emergency' => $emg,
            'responses' => array_map(function($r) {
                return [
                    'donorId' => (int)$r['donor_id'],
                    'donorName' => $r['donor_name'],
                    'donorPhone' => $r['donor_phone'],
                    'bloodGroup' => $r['donor_blood_group'],
                    'areaName' => $r['donor_area'] ?? 'Chennai',
                    'distanceKm' => (float)$r['distance_km'],
                    'responseStatus' => $r['response_status'],
                    'notifiedAt' => $r['notified_at'],
                    'respondedAt' => $r['responded_at'],
                    'isDemo' => (bool)$r['is_demo']
                ];
            }, $responses),
            'auditLogs' => $auditLogs
        ];
    }

    private function logAction(int $emergencyId, int $actorId, string $action, string $details): void {
        $stmt = $this->db->prepare('
            INSERT INTO emergency_audit_logs (emergency_request_id, actor_id, action, details, created_at)
            VALUES (:eid, :aid, :act, :det, NOW())
        ');
        $stmt->execute([
            'eid' => $emergencyId,
            'aid' => $actorId,
            'act' => $action,
            'det' => $details
        ]);
    }

    private function formatRow(array $row): array {
        return [
            'id' => $row['emergency_code'],
            'numericId' => (int)$row['id'],
            'requesterId' => (int)$row['requester_id'],
            'patientName' => $row['patient_name'],
            'patientAge' => (int)$row['patient_age'],
            'bloodGroup' => $row['blood_group'],
            'unitsRequired' => (int)$row['units_required'],
            'hospitalName' => $row['hospital_name'],
            'hospitalAddress' => $row['hospital_address'],
            'hospitalLatitude' => (float)$row['hospital_latitude'],
            'hospitalLongitude' => (float)$row['hospital_longitude'],
            'contactName' => $row['contact_name'],
            'contactPhone' => $row['contact_phone'],
            'urgency' => $row['urgency'],
            'requiredDatetime' => $row['required_datetime'],
            'additionalNotes' => $row['additional_notes'],
            'searchRadiusKm' => (float)$row['search_radius_km'],
            'requestStatus' => $row['request_status'],
            'acceptedDonorId' => isset($row['accepted_donor_id']) ? (int)$row['accepted_donor_id'] : null,
            'acceptedDonorName' => $row['accepted_donor_name'] ?? null,
            'acceptedDonorPhone' => $row['accepted_donor_phone'] ?? null,
            'notifiedCount' => (int)($row['notified_count'] ?? 0),
            'acceptedCount' => (int)($row['accepted_count'] ?? 0),
            'rejectedCount' => (int)($row['rejected_count'] ?? 0),
            'createdAt' => $row['created_at'],
            'updatedAt' => $row['updated_at']
        ];
    }
}

