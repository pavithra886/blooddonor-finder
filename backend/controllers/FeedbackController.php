<?php
/**
 * Donation Feedback Controller
 * Blood Donor Finder
 */

require_once __DIR__ . '/../models/Feedback.php';
require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/Validator.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';

class FeedbackController {
    private Feedback $model;

    public function __construct() {
        $this->model = new Feedback();
    }

    /**
     * POST /donations/{id}/feedback
     */
    public function submit(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = trim((string)($params['id'] ?? ''));
        if ($idOrCode === '') {
            Response::error('Donation reference is required.', 422);
        }

        $body = Validator::getJsonBody();
        $rating = isset($body['rating']) ? (int)$body['rating'] : 0;
        $comment = trim((string)($body['comment'] ?? ''));

        $res = $this->model->submitForDonation((int)$auth['id'], $idOrCode, $rating, $comment);
        if (!$res['ok']) {
            Response::error($res['message'], $res['code']);
        }

        Response::success('Feedback submitted successfully', $res, 201);
    }

    /**
     * GET /donors/{id}/feedback
     */
    public function getDonorFeedback(array $params): void {
        AuthMiddleware::authenticate();
        $idParam = preg_replace('/[^0-9]/', '', (string)($params['id'] ?? ''));
        if ($idParam === '') {
            Response::notFound('Donor not found');
        }
        $stats = $this->model->getStatsForDonor((int)$idParam);
        Response::success('Donor feedback retrieved', $stats);
    }

    /**
     * GET /me/feedback
     */
    public function getMyFeedback(): void {
        $auth = AuthMiddleware::authenticate();
        $stats = $this->model->getStatsForDonor((int)$auth['id']);
        Response::success('Donor feedback retrieved', $stats);
    }
}
