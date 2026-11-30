<?php
/**
 * AI Blood Guide Controller
 * Blood Donor Finder - Medical AI Blood Assistant Proxy
 *
 * Authenticates users via AuthMiddleware and proxies requests to the
 * Python FastAPI RAG microservice on port 8000.
 */

require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';

class AiController {

    private const FASTAPI_DEFAULT_URL = 'http://127.0.0.1:8000';
    private const SAFETY_DISCLAIMER = "⚠️ Medical Safety Notice: AI Blood Guide provides educational information only. It cannot diagnose diseases, determine personal donor eligibility, or replace doctors and blood bank professionals. In a medical emergency, call 112 / 108 or proceed to the nearest emergency department.";

    private function getFastApiBaseUrl(): string {
        $url = getenv('AI_SERVICE_URL');
        return ($url !== false && $url !== '') ? rtrim($url, '/') : self::FASTAPI_DEFAULT_URL;
    }

    /**
     * Require authenticated user and return positive integer user_id.
     */
    private function requireAuthenticatedUserId(): int {
        $auth = AuthMiddleware::authenticate();
        $userId = (int)($auth['id'] ?? 0);
        if ($userId <= 0) {
            Response::unauthorized('Authenticated user required.');
        }
        return $userId;
    }

    /**
     * POST /ai/chat
     * Body: { "message": "...", "history": [ ... ], "conversation_id": "..." }
     */
    public function chat(): void {
        $userId = $this->requireAuthenticatedUserId();

        $raw = file_get_contents('php://input');
        $data = json_decode($raw, true) ?? [];

        $message = trim($data['message'] ?? '');
        $history = $data['history'] ?? [];
        $conversationId = $data['conversation_id'] ?? null;

        if (empty($message)) {
            Response::error('Message cannot be empty', 400);
            return;
        }

        $res = $this->proxyRequest('POST', $this->getFastApiBaseUrl() . '/ai/chat', [
            'message' => $message,
            'conversation_id' => $conversationId,
            'user_id' => $userId,
            'history' => $history
        ], 35);

        $this->handleChatLikeResponse($res, 'AI response generated', $conversationId);
    }

    /**
     * GET /ai/conversations
     */
    public function listConversations(): void {
        $userId = $this->requireAuthenticatedUserId();
        $url = $this->getFastApiBaseUrl() . "/ai/conversations?user_id={$userId}";
        $res = $this->proxyRequest('GET', $url, null, 10);

        if ($res['http_code'] === 0) {
            Response::error('AI service is currently unavailable.', 502);
            return;
        }
        if ($res['http_code'] >= 400) {
            Response::error($res['data']['detail'] ?? 'Failed to load conversations', $res['http_code']);
            return;
        }
        Response::success('Conversations loaded', $res['data']['conversations'] ?? []);
    }

    /**
     * GET /ai/conversations/{id}
     */
    public function getConversation(array $params): void {
        $userId = $this->requireAuthenticatedUserId();
        $convId = urlencode($params['id'] ?? '');
        $url = $this->getFastApiBaseUrl() . "/ai/conversations/{$convId}?user_id={$userId}";
        $res = $this->proxyRequest('GET', $url, null, 10);

        if ($res['http_code'] === 0) {
            Response::error('AI service is currently unavailable.', 502);
            return;
        }
        if ($res['http_code'] === 403) {
            Response::error($res['data']['detail'] ?? 'Unauthorized: conversation belongs to another user.', 403);
            return;
        }
        if ($res['http_code'] === 404 || empty($res['data']['conversation'])) {
            Response::notFound('Conversation not found');
            return;
        }
        if ($res['http_code'] >= 400) {
            Response::error($res['data']['detail'] ?? 'Failed to load conversation', $res['http_code']);
            return;
        }
        Response::success('Conversation loaded', $res['data']['conversation']);
    }

    /**
     * DELETE /ai/conversations/{id}
     */
    public function deleteConversation(array $params): void {
        $userId = $this->requireAuthenticatedUserId();
        $convId = urlencode($params['id'] ?? '');
        $url = $this->getFastApiBaseUrl() . "/ai/conversations/{$convId}?user_id={$userId}";
        $res = $this->proxyRequest('DELETE', $url, null, 10);

        if ($res['http_code'] === 0) {
            Response::error('AI service is currently unavailable.', 502);
            return;
        }
        if ($res['http_code'] === 403) {
            Response::error($res['data']['detail'] ?? 'Unauthorized: conversation belongs to another user.', 403);
            return;
        }
        if ($res['http_code'] === 404) {
            Response::notFound('Conversation not found');
            return;
        }
        if ($res['http_code'] !== 200) {
            Response::error($res['data']['detail'] ?? 'Failed to delete conversation', $res['http_code'] ?: 502);
            return;
        }
        Response::success('Conversation deleted');
    }

    /**
     * POST /ai/conversations/{id}/clear
     */
    public function clearConversation(array $params): void {
        $userId = $this->requireAuthenticatedUserId();
        $convId = urlencode($params['id'] ?? '');
        $url = $this->getFastApiBaseUrl() . "/ai/conversations/{$convId}/clear?user_id={$userId}";
        $res = $this->proxyRequest('POST', $url, [], 10);

        if ($res['http_code'] === 0) {
            Response::error('AI service is currently unavailable.', 502);
            return;
        }
        if ($res['http_code'] === 403) {
            Response::error($res['data']['detail'] ?? 'Unauthorized: conversation belongs to another user.', 403);
            return;
        }
        if ($res['http_code'] === 404) {
            Response::notFound('Conversation not found');
            return;
        }
        if ($res['http_code'] !== 200) {
            Response::error($res['data']['detail'] ?? 'Failed to clear conversation', $res['http_code'] ?: 502);
            return;
        }
        Response::success('Conversation cleared');
    }

    /**
     * POST /ai/regenerate
     */
    public function regenerate(): void {
        $userId = $this->requireAuthenticatedUserId();
        $raw = file_get_contents('php://input');
        $data = json_decode($raw, true) ?? [];
        $data['user_id'] = $userId;

        $res = $this->proxyRequest('POST', $this->getFastApiBaseUrl() . '/ai/regenerate', $data, 35);
        $this->handleChatLikeResponse($res, 'Response regenerated', $data['conversation_id'] ?? null);
    }

    /**
     * Normalize FastAPI chat/regenerate responses and surface explicit errors.
     */
    private function handleChatLikeResponse(array $res, string $successMsg, ?string $fallbackConvId): void {
        $httpCode = $res['http_code'];
        $decoded = $res['data'];

        if ($httpCode === 0) {
            Response::error('AI service is currently unavailable. Please ensure the AI service is running.', 502);
            return;
        }

        if (!empty($decoded['error'])) {
            $status = ($httpCode >= 400 && $httpCode < 600) ? $httpCode : 503;
            Response::error($decoded['error_detail'] ?? 'AI service configuration error', $status, $decoded);
            return;
        }

        if ($httpCode >= 400) {
            Response::error($decoded['detail'] ?? 'AI service request failed', $httpCode);
            return;
        }

        if ($httpCode === 200 && !empty($decoded['reply'])) {
            Response::success($successMsg, [
                'reply' => $decoded['reply'],
                'disclaimer' => $decoded['disclaimer'] ?? self::SAFETY_DISCLAIMER,
                'is_emergency' => $decoded['is_emergency'] ?? false,
                'sources' => $decoded['sources'] ?? [],
                'suggested_followups' => $decoded['suggested_followups'] ?? [],
                'conversation_id' => $decoded['conversation_id'] ?? $fallbackConvId
            ]);
            return;
        }

        Response::error('Invalid response from AI service', 502);
    }

    /**
     * Execute an HTTP request to the FastAPI microservice.
     */
    private function proxyRequest(string $method, string $url, ?array $body = null, int $timeout = 10): array {
        $ch = curl_init($url);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_TIMEOUT, $timeout);
        curl_setopt($ch, CURLOPT_CONNECTTIMEOUT, 5);

        if ($method === 'POST') {
            curl_setopt($ch, CURLOPT_POST, true);
            curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($body ?? []));
            curl_setopt($ch, CURLOPT_HTTPHEADER, ['Content-Type: application/json']);
        } elseif ($method !== 'GET') {
            curl_setopt($ch, CURLOPT_CUSTOMREQUEST, $method);
        }

        $response = curl_exec($ch);
        $httpCode = (int)curl_getinfo($ch, CURLINFO_HTTP_CODE);
        $curlErr = curl_error($ch);
        curl_close($ch);

        $decoded = is_string($response) ? (json_decode($response, true) ?? []) : [];
        return [
            'http_code' => $httpCode,
            'data' => $decoded,
            'error' => $curlErr
        ];
    }
}
