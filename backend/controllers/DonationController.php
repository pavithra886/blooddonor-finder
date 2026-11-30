<?php
/**
 * Donation History Controller
 * Blood Donor Finder (Screen 29)
 */

require_once __DIR__ . '/../models/Donation.php';
require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/Validator.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';

class DonationController {
    private Donation $model;

    public function __construct() {
        $this->model = new Donation();
    }

    /**
     * GET /me/donations
     */
    public function list(): void {
        $auth = AuthMiddleware::authenticate();
        $history = $this->model->getForUser((int)$auth['id']);
        Response::success('Donation history', [
            'totalCount' => count($history),
            'history' => $history
        ]);
    }

    /**
     * POST /me/donations
     */
    public function create(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();
        $v = Validator::make($body);
        $v->required('facilityName');

        if ($v->fails()) {
            Response::error($v->getFirstError(), 422, $v->getErrors());
        }

        $created = $this->model->create((int)$auth['id'], $body);
        Response::success('Donation record logged successfully', $created, 201);
    }
}

