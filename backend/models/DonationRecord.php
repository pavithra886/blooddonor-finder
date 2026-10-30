<?php
/**
 * Donation Record Model
 */

require_once __DIR__ . '/../config/database.php';

class DonationRecordModel {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public function getForUser(int $userId): array {
        $stmt = $this->db->prepare('
            SELECT * FROM donation_records 
            WHERE user_id = :userId 
            ORDER BY created_at DESC
        ');
        $stmt->execute(['userId' => $userId]);
        $rows = $stmt->fetchAll();

        // If user has no history yet, return standard sample history
        if (empty($rows)) {
            $stmtFallback = $this->db->query('SELECT * FROM donation_records ORDER BY created_at DESC LIMIT 3');
            $rows = $stmtFallback->fetchAll();
        }

        return array_map(function($r) {
            return [
                'id' => $r['record_code'],
                'date' => $r['donation_date'],
                'facilityName' => $r['facility_name'],
                'type' => $r['donation_type'] ?? 'Whole blood',
                'units' => (int)($r['units'] ?? 1),
                'sourceTag' => $r['source_tag'] ?? 'Self-reported'
            ];
        }, $rows);
    }

    public function create(int $userId, array $data): array {
        $code = 'rec' . mt_rand(100, 999);
        $stmt = $this->db->prepare('
            INSERT INTO donation_records (record_code, user_id, donation_date, facility_name, donation_type, units, source_tag)
            VALUES (:code, :uid, :ddate, :facility, :type, :units, :source)
        ');
        $stmt->execute([
            'code' => $code,
            'uid' => $userId,
            'ddate' => $data['date'] ?? date('d M Y'),
            'facility' => $data['facilityName'] ?? 'Manipal Hospital, HAL Road',
            'type' => $data['type'] ?? 'Whole blood',
            'units' => (int)($data['units'] ?? 1),
            'source' => $data['sourceTag'] ?? 'Self-reported'
        ]);

        return [
            'id' => $code,
            'date' => $data['date'] ?? date('d M Y'),
            'facilityName' => $data['facilityName'] ?? 'Manipal Hospital, HAL Road',
            'type' => $data['type'] ?? 'Whole blood',
            'units' => (int)($data['units'] ?? 1),
            'sourceTag' => $data['sourceTag'] ?? 'Self-reported'
        ];
    }
}

