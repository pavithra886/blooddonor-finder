<?php
/**
 * Authentication Middleware
 * Validates Bearer API Tokens
 */

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/Response.php';

class AuthMiddleware {
    public static function authenticate(): array {
        $headers = self::getAuthorizationHeader();

        if (empty($headers)) {
            Response::unauthorized('Authorization header missing. Expected: Bearer <token>');
        }

        if (!preg_match('/Bearer\s(\S+)/', $headers, $matches)) {
            Response::unauthorized('Invalid authorization format. Expected: Bearer <token>');
        }

        $token = $matches[1];
        $db = Database::getConnection();

        $stmt = $db->prepare('
            SELECT u.* 
            FROM api_tokens t
            INNER JOIN users u ON u.id = t.user_id
            WHERE t.token = :token AND t.expires_at > NOW()
            LIMIT 1
        ');
        $stmt->execute(['token' => $token]);
        $user = $stmt->fetch();

        if (!$user) {
            Response::unauthorized('Session expired or invalid token. Please log in again.');
        }

        return $user;
    }

    private static function getAuthorizationHeader(): ?string {
        if (isset($_SERVER['HTTP_AUTHORIZATION'])) {
            return trim($_SERVER['HTTP_AUTHORIZATION']);
        }
        if (isset($_SERVER['REDIRECT_HTTP_AUTHORIZATION'])) {
            return trim($_SERVER['REDIRECT_HTTP_AUTHORIZATION']);
        }
        if (function_exists('apache_request_headers')) {
            $requestHeaders = apache_request_headers();
            if (isset($requestHeaders['Authorization'])) {
                return trim($requestHeaders['Authorization']);
            }
            if (isset($requestHeaders['authorization'])) {
                return trim($requestHeaders['authorization']);
            }
        }
        return null;
    }
}

