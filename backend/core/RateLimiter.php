<?php
/**
 * Rate Limiter for Authentication & Sensitive Endpoints
 * Blood Donor Finder
 */

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/Response.php';

class RateLimiter {
    public static function check(string $identifier, string $type = 'login', int $maxAttempts = 5, int $decayMinutes = 15): void {
        $db = Database::getConnection();

        // Check if currently blocked
        $stmt = $db->prepare('
            SELECT * FROM otp_attempts 
            WHERE identifier = :identifier AND attempt_type = :type
            LIMIT 1
        ');
        $stmt->execute([
            'identifier' => $identifier,
            'type' => $type
        ]);
        $record = $stmt->fetch();

        if ($record) {
            if ($record['blocked_until'] && strtotime($record['blocked_until']) > time()) {
                $waitSecs = strtotime($record['blocked_until']) - time();
                $waitMins = ceil($waitSecs / 60);
                Response::tooManyRequests("Too many {$type} attempts. Please wait {$waitMins} minute(s) before trying again.");
            }

            // Check if window has expired to reset
            $lastAttemptTime = strtotime($record['last_attempt_at']);
            if ((time() - $lastAttemptTime) > ($decayMinutes * 60)) {
                // Reset counter
                $update = $db->prepare('
                    UPDATE otp_attempts 
                    SET attempts_count = 1, blocked_until = NULL, last_attempt_at = NOW()
                    WHERE id = :id
                ');
                $update->execute(['id' => $record['id']]);
                return;
            }

            if ($record['attempts_count'] >= $maxAttempts) {
                // Block for decayMinutes
                $blockedUntil = date('Y-m-d H:i:s', time() + ($decayMinutes * 60));
                $update = $db->prepare('
                    UPDATE otp_attempts 
                    SET blocked_until = :blocked, attempts_count = attempts_count + 1, last_attempt_at = NOW()
                    WHERE id = :id
                ');
                $update->execute([
                    'blocked' => $blockedUntil,
                    'id' => $record['id']
                ]);
                Response::tooManyRequests("Too many {$type} attempts. You have been locked out for {$decayMinutes} minutes.");
            } else {
                // Increment
                $update = $db->prepare('
                    UPDATE otp_attempts 
                    SET attempts_count = attempts_count + 1, last_attempt_at = NOW()
                    WHERE id = :id
                ');
                $update->execute(['id' => $record['id']]);
            }
        } else {
            // First attempt record
            $insert = $db->prepare('
                INSERT INTO otp_attempts (identifier, attempt_type, attempts_count, last_attempt_at)
                VALUES (:identifier, :type, 1, NOW())
            ');
            $insert->execute([
                'identifier' => $identifier,
                'type' => $type
            ]);
        }
    }

    public static function clear(string $identifier, string $type = 'login'): void {
        $db = Database::getConnection();
        $stmt = $db->prepare('DELETE FROM otp_attempts WHERE identifier = :identifier AND attempt_type = :type');
        $stmt->execute([
            'identifier' => $identifier,
            'type' => $type
        ]);
    }

    public static function getClientIp(): string {
        if (!empty($_SERVER['HTTP_CLIENT_IP'])) {
            return $_SERVER['HTTP_CLIENT_IP'];
        }
        if (!empty($_SERVER['HTTP_X_FORWARDED_FOR'])) {
            return explode(',', $_SERVER['HTTP_X_FORWARDED_FOR'])[0];
        }
        return $_SERVER['REMOTE_ADDR'] ?? '127.0.0.1';
    }
}

