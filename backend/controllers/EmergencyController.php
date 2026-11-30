<?php
/**
 * Dedicated Emergency Blood Request Controller
 * Blood Donor Finder
 */

require_once __DIR__ . '/../models/EmergencyRequest.php';
require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/Validator.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';

class EmergencyController {
    private EmergencyRequestModel $model;

    public function __construct() {
        $this->model = new EmergencyRequestModel();
    }

    /**
     * POST /emergency/create
     */
    public function create(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();
        $v = Validator::make($body);

        $v->bloodGroup('blood_group')
          ->required('patient_name')
          ->required('contact_phone');

        if ($v->fails()) {
            Response::error($v->getFirstError(), 422, $v->getErrors());
        }

        $created = $this->model->create((int)$auth['id'], $body);

        // Immediate initial 5km radius alert dispatch
        $initialRadius = floatval($body['search_radius_km'] ?? 5.0);
        $notified = $this->model->dispatchEmergencyAlerts((int)$created['numericId'], $initialRadius);

        $fresh = $this->model->findById((int)$created['numericId']);
        Response::success('Emergency blood request broadcasted successfully', [
            'emergency' => $fresh,
            'initial_notified_count' => count($notified)
        ], 201);
    }

    /**
     * GET /emergency/active
     */
    public function listActive(): void {
        $limit = intval($_GET['limit'] ?? 20);
        $list = $this->model->listActive($limit);
        Response::success('Active emergency requests', [
            'count' => count($list),
            'emergencies' => $list
        ]);
    }

    /**
     * GET /emergency/{id}
     */
    public function getOne(array $params): void {
        $idOrCode = $params['id'] ?? '';
        $emg = is_numeric($idOrCode)
            ? $this->model->findById((int)$idOrCode)
            : $this->model->findByCode($idOrCode);

        if (!$emg) {
            Response::notFound('Emergency request not found');
        }
        Response::success('Emergency request details', $emg);
    }

    /**
     * POST /emergency/{id}/accept
     */
    public function accept(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $emg = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$emg) Response::notFound('Emergency request not found');

        $ok = $this->model->acceptEmergency((int)$emg['numericId'], (int)$auth['id']);
        if (!$ok) {
            Response::error('Could not accept emergency. Request may already be assigned, expired or cancelled.', 400);
        }

        Response::success('Emergency request accepted! Requester and hospital have been notified.', [
            'emergency_id' => $emg['id'],
            'status' => 'DONOR_ACCEPTED'
        ]);
    }

    /**
     * POST /emergency/{id}/reject
     */
    public function reject(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $emg = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$emg) Response::notFound('Emergency request not found');

        $this->model->rejectEmergency((int)$emg['numericId'], (int)$auth['id']);
        Response::success('Emergency declined. Continuing search for nearby donors.');
    }

    /**
     * POST /emergency/{id}/escalate
     */
    public function escalate(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $emg = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$emg) Response::notFound('Emergency request not found');

        $body = Validator::getJsonBody();
        $curRadius = (float)$emg['searchRadiusKm'];
        $newRadius = isset($body['radius_km']) ? (float)$body['radius_km'] : ($curRadius < 10.0 ? 10.0 : ($curRadius < 20.0 ? 20.0 : 50.0));

        $newlyNotified = $this->model->dispatchEmergencyAlerts((int)$emg['numericId'], $newRadius);

        Response::success("Emergency radius escalated to {$newRadius} km", [
            'previous_radius_km' => $curRadius,
            'new_radius_km' => $newRadius,
            'new_notified_count' => count($newlyNotified)
        ]);
    }

    /**
     * POST /emergency/{id}/cancel
     */
    public function cancel(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $emg = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$emg) Response::notFound('Emergency request not found');

        $ok = $this->model->cancelEmergency((int)$emg['numericId'], (int)$auth['id']);
        if (!$ok) Response::error('Only the emergency requester can cancel this request.', 403);
        Response::success('Emergency request cancelled');
    }

    /**
     * POST /emergency/{id}/close
     */
    public function close(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $emg = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$emg) Response::notFound('Emergency request not found');

        $ok = $this->model->closeEmergency((int)$emg['numericId'], (int)$auth['id']);
        if (!$ok) Response::error('Only the emergency requester can close this request.', 403);
        Response::success('Emergency blood donation fulfilled and closed successfully');
    }

    /**
     * GET /emergency/{id}/tracking
     */
    public function getTracking(array $params): void {
        $idOrCode = $params['id'] ?? '';
        $emg = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$emg) Response::notFound('Emergency request not found');

        $tracking = $this->model->getTracking((int)$emg['numericId']);
        Response::success('Emergency tracking status', $tracking);
    }
}

