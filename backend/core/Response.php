<?php
/**
 * Response Helper for REST API
 * Blood Donor Finder
 */

class Response {
    public static function json(bool $success, string $message = '', mixed $data = null, int $statusCode = 200): void {
        $allowedOrigin = getenv('CORS_ALLOWED_ORIGIN') ?: '*';
        http_response_code($statusCode);
        header('Content-Type: application/json; charset=utf-8');
        header('X-Content-Type-Options: nosniff');
        header('X-Frame-Options: DENY');
        header('Referrer-Policy: strict-origin-when-cross-origin');
        header('Cache-Control: no-store, no-cache, must-revalidate');
        header("Access-Control-Allow-Origin: {$allowedOrigin}");
        header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
        header('Access-Control-Allow-Headers: Content-Type, Authorization, X-Requested-With, Accept');
        
        echo json_encode([
            'success' => $success,
            'message' => $message,
            'data' => $data
        ], JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
        exit();
    }

    public static function success(string $message = 'Success', mixed $data = null, int $statusCode = 200): void {
        self::json(true, $message, $data, $statusCode);
    }

    public static function error(string $message = 'An error occurred', int $statusCode = 400, mixed $data = null): void {
        self::json(false, $message, $data, $statusCode);
    }

    public static function unauthorized(string $message = 'Unauthorized or token expired'): void {
        self::json(false, $message, null, 401);
    }

    public static function forbidden(string $message = 'Access forbidden'): void {
        self::json(false, $message, null, 403);
    }

    public static function notFound(string $message = 'Resource not found'): void {
        self::json(false, $message, null, 404);
    }

    public static function tooManyRequests(string $message = 'Too many requests. Please try again later.'): void {
        self::json(false, $message, null, 429);
    }
}
