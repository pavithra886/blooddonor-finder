<?php
/**
 * Donor Setting Model
 * Blood Donor Finder
 */

require_once __DIR__ . '/../config/database.php';

class DonorSetting {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public function findByUserId(int $userId): array {
        $stmt = $this->db->prepare('SELECT * FROM donor_settings WHERE user_id = :uid LIMIT 1');
        $stmt->execute(['uid' => $userId]);
        $row = $stmt->fetch();
        if (!$row) {
            return [
                'userId' => $userId,
                'nearbyRequestsAlert' => true,
                'urgentAlerts' => true,
                'soundVibration' => true,
                'alertRadiusKm' => 5.0,
                'geofenceEnabled' => true
            ];
        }
        return [
            'userId' => (int)$row['user_id'],
            'nearbyRequestsAlert' => (bool)$row['nearby_requests_alert'],
            'urgentAlerts' => (bool)$row['urgent_alerts'],
            'soundVibration' => (bool)$row['sound_vibration'],
            'alertRadiusKm' => (float)$row['alert_radius_km'],
            'geofenceEnabled' => (bool)$row['geofence_enabled']
        ];
    }

    public function saveSettings(int $userId, array $data): bool {
        $stmt = $this->db->prepare('
            INSERT INTO donor_settings (
                user_id, nearby_requests_alert, urgent_alerts, sound_vibration, alert_radius_km, geofence_enabled, updated_at
            ) VALUES (
                :uid, :nearby, :urgent, :sound, :radius, :geo, NOW()
            )
            ON DUPLICATE KEY UPDATE
                nearby_requests_alert = VALUES(nearby_requests_alert),
                urgent_alerts = VALUES(urgent_alerts),
                sound_vibration = VALUES(sound_vibration),
                alert_radius_km = VALUES(alert_radius_km),
                geofence_enabled = VALUES(geofence_enabled),
                updated_at = NOW()
        ');

        return $stmt->execute([
            'uid' => $userId,
            'nearby' => isset($data['nearbyRequestsAlert']) ? ($data['nearbyRequestsAlert'] ? 1 : 0) : 1,
            'urgent' => isset($data['urgentAlerts']) ? ($data['urgentAlerts'] ? 1 : 0) : 1,
            'sound' => isset($data['soundVibration']) ? ($data['soundVibration'] ? 1 : 0) : 1,
            'radius' => isset($data['alertRadiusKm']) ? (float)$data['alertRadiusKm'] : 5.0,
            'geo' => isset($data['geofenceEnabled']) ? ($data['geofenceEnabled'] ? 1 : 0) : 1
        ]);
    }
}

