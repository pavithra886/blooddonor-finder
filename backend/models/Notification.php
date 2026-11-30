<?php
/**
 * Notification Model
 * Blood Donor Finder
 */

require_once __DIR__ . '/../config/database.php';

class NotificationModel {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public function getForUser(int $userId): array {
        $stmt = $this->db->prepare('
            SELECT * FROM notifications 
            WHERE user_id = :uid 
            ORDER BY created_at DESC 
            LIMIT 50
        ');
        $stmt->execute(['uid' => $userId]);
        $rows = $stmt->fetchAll();

        return array_map(function($r) {
            $created = strtotime($r['created_at']);
            $diffMinutes = round((time() - $created) / 60);
            if ($diffMinutes < 60) {
                $timeAgo = max(1, $diffMinutes) . 'm ago';
            } elseif ($diffMinutes < 1440) {
                $timeAgo = round($diffMinutes / 60) . 'h ago';
            } else {
                $timeAgo = date('d M', $created);
            }

            return [
                'id' => $r['notification_code'],
                'numericId' => (int)$r['id'],
                'title' => $r['title'],
                'message' => $r['message'],
                'time' => $timeAgo,
                'isRead' => (bool)$r['is_read'],
                'iconType' => $r['icon_type'],
                'actionRoute' => $r['action_route'] ?? null,
                'requestId' => $r['request_id'] ? (int)$r['request_id'] : null
            ];
        }, $rows);
    }

    public function markAllAsRead(int $userId): bool {
        $stmt = $this->db->prepare('UPDATE notifications SET is_read = 1 WHERE user_id = :uid');
        return $stmt->execute(['uid' => $userId]);
    }

    public function markAsRead(int $userId, string $codeOrId): bool {
        $stmt = $this->db->prepare('
            UPDATE notifications 
            SET is_read = 1 
            WHERE user_id = :uid AND (notification_code = :code OR id = :numId)
        ');
        return $stmt->execute([
            'uid' => $userId,
            'code' => $codeOrId,
            'numId' => is_numeric($codeOrId) ? (int)$codeOrId : 0
        ]);
    }

    /**
     * Detects newly nearby compatible donors for a recipient and stores deduplicated notifications.
     */
    public function checkAndCreateNearbyDonorNotifications(
        int $recipientId,
        float $lat,
        float $lng,
        string $bloodGroup,
        float $radiusKm = 10.0
    ): array {
        require_once __DIR__ . '/../core/Geo.php';

        // Respect user notification preference
        $stmtPref = $this->db->prepare('SELECT emergency_notifications_enabled FROM users WHERE id = :id LIMIT 1');
        $stmtPref->execute(['id' => $recipientId]);
        $pref = $stmtPref->fetch();
        if ($pref && isset($pref['emergency_notifications_enabled']) && (int)$pref['emergency_notifications_enabled'] === 0) {
            return ['nearby_count' => 0, 'new_notifications' => []];
        }

        $effLat = "COALESCE(NULLIF(d.latitude, 0), NULLIF(u.lat, 0))";
        $effLng = "COALESCE(NULLIF(d.longitude, 0), NULLIF(u.lng, 0))";
        $haversine = Geo::getHaversineSql($lat, $lng, $effLat, $effLng);

        $sql = "
            SELECT d.user_id as donor_user_id, d.full_name, d.blood_group,
                   {$haversine} as distance_km
            FROM donors d
            INNER JOIN users u ON u.id = d.user_id
            INNER JOIN blood_compatibility c
                ON c.recipient_group = :bg
                AND c.donor_group = d.blood_group
                AND c.is_compatible = 1
            WHERE d.availability_status = 'available'
              AND u.is_available = 1
              AND u.`current_role` = 'Donor'
              AND COALESCE(u.is_demo, 0) = 0
              AND COALESCE(u.email, '') NOT LIKE '%@example.com'
              AND d.user_id != :uid
              AND {$effLat} IS NOT NULL
              AND {$effLng} IS NOT NULL
            HAVING distance_km <= :rad
            ORDER BY distance_km ASC
            LIMIT 25
        ";
        $stmt = $this->db->prepare($sql);
        $stmt->execute([
            'bg' => strtoupper(trim($bloodGroup)),
            'uid' => $recipientId,
            'rad' => $radiusKm
        ]);
        $donors = $stmt->fetchAll();

        $created = [];
        foreach ($donors as $d) {
            $donorUid = (int)$d['donor_user_id'];
            $distKm = (float)$d['distance_km'];
            $dGroup = $d['blood_group'];

            if ($distKm <= 0.5) {
                $tier = '500m';
                $distLabel = max(1, (int)round($distKm * 1000)) . ' meters away';
            } elseif ($distKm <= 1.0) {
                $tier = '1km';
                $distLabel = 'within 1 km';
            } elseif ($distKm <= 2.0) {
                $tier = '2km';
                $distLabel = 'within 2 km';
            } elseif ($distKm <= 5.0) {
                $tier = '5km';
                $distLabel = 'within 5 km';
            } else {
                $tier = 'radius';
                $distLabel = sprintf('within %.0f km', $radiusKm);
            }

            $route = "donor_map?donor_id={$donorUid}&tier={$tier}";

            // Deduplicate: skip if we already notified for this donor within the last 30 minutes at this or any tier
            $stmtDup = $this->db->prepare('
                SELECT id FROM notifications
                WHERE user_id = :uid
                  AND action_route LIKE :routePattern
                  AND created_at >= (NOW() - INTERVAL 30 MINUTE)
                LIMIT 1
            ');
            $stmtDup->execute([
                'uid' => $recipientId,
                'routePattern' => "donor_map?donor_id={$donorUid}&%"
            ]);
            if ($stmtDup->fetch()) {
                continue;
            }

            $title = "Nearby Compatible {$dGroup} Donor";
            $message = "A compatible {$dGroup} donor ({$d['full_name']}) is available {$distLabel}.";
            $code = 'nb_' . $recipientId . '_' . $donorUid . '_' . time() . '_' . mt_rand(10, 99);

            $stmtIns = $this->db->prepare('
                INSERT INTO notifications (notification_code, user_id, title, message, icon_type, action_route, is_read, created_at)
                VALUES (:code, :uid, :title, :msg, "radar", :route, 0, NOW())
            ');
            $stmtIns->execute([
                'code' => $code,
                'uid' => $recipientId,
                'title' => $title,
                'msg' => $message,
                'route' => $route
            ]);

            $created[] = [
                'id' => $code,
                'donor_id' => $donorUid,
                'donor_name' => $d['full_name'],
                'blood_group' => $dGroup,
                'distance_km' => round($distKm, 2),
                'tier' => $tier,
                'title' => $title,
                'message' => $message,
                'action_route' => $route
            ];
        }

        return [
            'nearby_count' => count($donors),
            'new_notifications' => $created
        ];
    }
}

