<?php
/**
 * Donor Profile Model
 */

require_once __DIR__ . '/../config/database.php';

class DonorProfile {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public static function getCompatibleBloodGroups(string $recipientGroup): array {
        $group = strtoupper(trim($recipientGroup));
        $compatibility = [
            'O-'  => ['O-'],
            'O+'  => ['O+', 'O-'],
            'A-'  => ['A-', 'O-'],
            'A+'  => ['A+', 'A-', 'O+', 'O-'],
            'B-'  => ['B-', 'O-'],
            'B+'  => ['B+', 'B-', 'O+', 'O-'],
            'AB-' => ['AB-', 'A-', 'B-', 'O-'],
            'AB+' => ['AB+', 'AB-', 'A+', 'A-', 'B+', 'B-', 'O+', 'O-']
        ];
        return $compatibility[$group] ?? [$group];
    }

    public function findByUserId(int $userId): ?array {
        $stmt = $this->db->prepare('
            SELECT d.*, u.full_name as name, u.phone, u.blood_group as bloodGroup, u.age, u.area as location, u.avatar_url
            FROM donor_profiles d
            INNER JOIN users u ON u.id = d.user_id
            WHERE d.user_id = :userId
            LIMIT 1
        ');
        $stmt->execute(['userId' => $userId]);
        $row = $stmt->fetch();
        return $row ?: null;
    }

    public function createOrUpdate(int $userId, array $data): bool {
        $existing = $this->findByUserId($userId);
        if ($existing) {
            $stmt = $this->db->prepare('
                UPDATE donor_profiles 
                SET is_available = :is_available, alert_radius_km = :alert_radius_km, bio = :bio
                WHERE user_id = :user_id
            ');
            return $stmt->execute([
                'is_available' => isset($data['is_available']) ? (int)$data['is_available'] : $existing['is_available'],
                'alert_radius_km' => $data['alert_radius_km'] ?? $existing['alert_radius_km'],
                'bio' => $data['bio'] ?? $existing['bio'],
                'user_id' => $userId
            ]);
        } else {
            $stmt = $this->db->prepare('
                INSERT INTO donor_profiles (user_id, initials, is_available, alert_radius_km, distance_km, score, last_donation, days_rested, bio)
                VALUES (:user_id, :initials, :is_available, :alert_radius_km, :distance_km, :score, :last_donation, :days_rested, :bio)
            ');
            return $stmt->execute([
                'user_id' => $userId,
                'initials' => $data['initials'] ?? 'DN',
                'is_available' => isset($data['is_available']) ? (int)$data['is_available'] : 1,
                'alert_radius_km' => $data['alert_radius_km'] ?? 5.0,
                'distance_km' => $data['distance_km'] ?? 1.5,
                'score' => $data['score'] ?? 95,
                'last_donation' => $data['last_donation'] ?? '15 Jun 2026',
                'days_rested' => $data['days_rested'] ?? 120,
                'bio' => $data['bio'] ?? 'Registered volunteer donor ready to assist.'
            ]);
        }
    }

    public function searchDonors(string $bloodGroup, float $radiusKm = 10.0, bool $includeCompatible = true, int $page = 1, int $limit = 20): array {
        $targetGroups = $includeCompatible ? self::getCompatibleBloodGroups($bloodGroup) : [strtoupper(trim($bloodGroup))];

        $inClause = implode(',', array_fill(0, count($targetGroups), '?'));
        $offset = ($page - 1) * $limit;

        $sql = "
            SELECT 
                CONCAT('d', d.id) as id,
                u.full_name as name,
                d.initials,
                u.age,
                u.area as location,
                d.distance_km as distanceKm,
                u.blood_group as bloodGroup,
                d.score,
                d.last_donation as lastDonation,
                u.phone,
                COALESCE(d.bio, '') as bio,
                (d.is_available = 1) as isAvailable,
                d.days_rested as daysRested
            FROM donor_profiles d
            INNER JOIN users u ON u.id = d.user_id
            WHERE u.blood_group IN ({$inClause})
              AND d.is_available = 1
              AND d.distance_km <= ?
            ORDER BY d.score DESC, d.distance_km ASC
            LIMIT ? OFFSET ?
        ";

        $params = array_merge($targetGroups, [$radiusKm, $limit, $offset]);
        $stmt = $this->db->prepare($sql);
        $stmt->execute($params);
        $rows = $stmt->fetchAll();

        // Format to match Android model
        return array_map(function($r) {
            $r['distanceKm'] = (float)$r['distanceKm'];
            $r['score'] = (int)$r['score'];
            $r['daysRested'] = (int)$r['daysRested'];
            $r['age'] = (int)$r['age'];
            $r['isAvailable'] = (bool)$r['isAvailable'];
            return $r;
        }, $rows);
    }

    public function toggleAvailability(int $userId, bool $available): bool {
        $stmt = $this->db->prepare('UPDATE donor_profiles SET is_available = :avail WHERE user_id = :userId');
        return $stmt->execute([
            'avail' => $available ? 1 : 0,
            'userId' => $userId
        ]);
    }

    public function getSettings(int $userId): array {
        $stmt = $this->db->prepare('SELECT * FROM donor_settings WHERE user_id = :userId LIMIT 1');
        $stmt->execute(['userId' => $userId]);
        $row = $stmt->fetch();
        if (!$row) {
            return [
                'nearbyRequestsAlert' => true,
                'urgentAlerts' => true,
                'soundVibration' => true,
                'alertRadiusKm' => 3.0
            ];
        }
        return [
            'nearbyRequestsAlert' => (bool)$row['nearby_requests_alert'],
            'urgentAlerts' => (bool)$row['urgent_alerts'],
            'soundVibration' => (bool)$row['sound_vibration'],
            'alertRadiusKm' => (float)$row['alert_radius_km']
        ];
    }

    public function saveSettings(int $userId, array $settings): bool {
        $stmt = $this->db->prepare('
            INSERT INTO donor_settings (user_id, nearby_requests_alert, urgent_alerts, sound_vibration, alert_radius_km)
            VALUES (:uid, :nearby, :urgent, :sound, :radius)
            ON DUPLICATE KEY UPDATE
                nearby_requests_alert = VALUES(nearby_requests_alert),
                urgent_alerts = VALUES(urgent_alerts),
                sound_vibration = VALUES(sound_vibration),
                alert_radius_km = VALUES(alert_radius_km)
        ');
        return $stmt->execute([
            'uid' => $userId,
            'nearby' => !empty($settings['nearbyRequestsAlert']) ? 1 : 0,
            'urgent' => !empty($settings['urgentAlerts']) ? 1 : 0,
            'sound' => !empty($settings['soundVibration']) ? 1 : 0,
            'radius' => $settings['alertRadiusKm'] ?? 3.0
        ]);
    }
}

