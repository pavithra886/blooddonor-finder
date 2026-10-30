<?php
/**
 * Blood Request Model
 */

require_once __DIR__ . '/../config/database.php';

class BloodRequestModel {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public function create(array $data): array {
        // Generate unique code e.g. BL1042
        $randomNum = mt_rand(1000, 9999);
        $code = 'BL' . $randomNum;

        $stmt = $this->db->prepare('
            INSERT INTO blood_requests (
                request_code, recipient_user_id, recipient_name, blood_group, units, 
                hospital_name, needed_by_time, urgency, status, alert_radius_km, notified_count, contact_phone
            ) VALUES (
                :code, :user_id, :recipient_name, :blood_group, :units,
                :hospital_name, :needed_by, :urgency, :status, :radius, :notified, :contact
            )
        ');

        $stmt->execute([
            'code' => $code,
            'user_id' => $data['recipient_user_id'],
            'recipient_name' => $data['recipient_name'],
            'blood_group' => strtoupper(trim($data['blood_group'])),
            'units' => (int)($data['units'] ?? 1),
            'hospital_name' => $data['hospital_name'],
            'needed_by' => $data['needed_by_time'] ?? 'Today, 2:00 PM',
            'urgency' => strtoupper($data['urgency'] ?? 'URGENT'),
            'status' => 'PENDING',
            'radius' => (int)($data['alert_radius_km'] ?? 3),
            'notified' => (int)($data['notified_count'] ?? 8),
            'contact' => $data['contact_phone'] ?? '+91 98765 43210'
        ]);

        return $this->findByCode($code);
    }

    public function findByCode(string $code): ?array {
        $stmt = $this->db->prepare('SELECT * FROM blood_requests WHERE request_code = :code LIMIT 1');
        $stmt->execute(['code' => $code]);
        $row = $stmt->fetch();
        return $row ? $this->formatRequest($row) : null;
    }

    public function findActiveForUser(int $userId): ?array {
        $stmt = $this->db->prepare('
            SELECT * FROM blood_requests 
            WHERE (recipient_user_id = :uid OR accepted_donor_id = :uid)
              AND status IN ("PENDING", "ACCEPTED")
            ORDER BY created_at DESC 
            LIMIT 1
        ');
        $stmt->execute(['uid' => $userId]);
        $row = $stmt->fetch();
        if (!$row) {
            // Return latest request in database as fallback if user has no personal requests
            $stmtFallback = $this->db->query('SELECT * FROM blood_requests ORDER BY created_at DESC LIMIT 1');
            $row = $stmtFallback->fetch();
        }
        return $row ? $this->formatRequest($row) : null;
    }

    public function listRequests(?string $statusFilter = null, int $page = 1, int $limit = 20): array {
        $offset = ($page - 1) * $limit;
        if (!empty($statusFilter) && strtoupper($statusFilter) !== 'ALL') {
            $stmt = $this->db->prepare('SELECT * FROM blood_requests WHERE status = :status ORDER BY created_at DESC LIMIT :limit OFFSET :offset');
            $stmt->bindValue(':status', strtoupper($statusFilter));
            $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
            $stmt->bindValue(':offset', $offset, PDO::PARAM_INT);
            $stmt->execute();
        } else {
            $stmt = $this->db->prepare('SELECT * FROM blood_requests ORDER BY created_at DESC LIMIT :limit OFFSET :offset');
            $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
            $stmt->bindValue(':offset', $offset, PDO::PARAM_INT);
            $stmt->execute();
        }

        $rows = $stmt->fetchAll();
        return array_map([$this, 'formatRequest'], $rows);
    }

    public function accept(string $code, int $donorUserId): ?array {
        $stmt = $this->db->prepare('
            UPDATE blood_requests 
            SET status = "ACCEPTED", accepted_donor_id = :donor_id, updated_at = NOW()
            WHERE request_code = :code
        ');
        $stmt->execute([
            'donor_id' => $donorUserId,
            'code' => $code
        ]);
        return $this->findByCode($code);
    }

    private function formatRequest(array $row): array {
        return [
            'id' => $row['request_code'],
            'recipientName' => $row['recipient_name'],
            'bloodGroup' => $row['blood_group'],
            'units' => (int)$row['units'],
            'hospitalName' => $row['hospital_name'],
            'neededByTime' => $row['needed_by_time'],
            'urgency' => $row['urgency'],
            'status' => $row['status'],
            'alertRadiusKm' => (int)$row['alert_radius_km'],
            'notifiedCount' => (int)$row['notified_count'],
            'createdAt' => date('H:i', strtotime($row['created_at'])),
            'contactPhone' => $row['contact_phone']
        ];
    }
}

