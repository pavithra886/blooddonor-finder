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
}

