<?php
/**
 * Blood Request Controller
 * Blood Donor Finder
 */

require_once __DIR__ . '/../models/BloodRequest.php';
require_once __DIR__ . '/../models/User.php';
require_once __DIR__ . '/../services/MatchService.php';
require_once __DIR__ . '/../services/GeofenceService.php';
require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/Validator.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';

class RequestController {
    private BloodRequestModel $model;
    private MatchService $matchService;
    private GeofenceService $geofenceService;

    public function __construct() {
        $this->model = new BloodRequestModel();
        $this->matchService = new MatchService();
        $this->geofenceService = new GeofenceService();
    }

    /**
     * POST /requests (Screens 12, 18)
     */
    public function create(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();
        $v = Validator::make($body);

        $v->bloodGroup('blood_group')
          ->integer('units', 1, 10);

        if ($v->fails()) {
            Response::error($v->getFirstError(), 422, $v->getErrors());
        }

        $created = $this->model->create((int)$auth['id'], $body);

        // Auto trigger AI match ranking & geofence notification dispatch
        $radiusKm = floatval($body['alert_radius_km'] ?? 5.0);
        $this->matchService->matchDonorsForRequest((int)$created['numericId'], $radiusKm);
        $this->geofenceService->notifyDonorsInRange((int)$created['numericId'], $radiusKm);

        Response::success('Blood request created successfully', $created, 201);
    }

    /**
     * GET /requests?status=pending|accepted|fulfilled (Screen 22)
     */
    public function list(): void {
        $auth = AuthMiddleware::optional();
        $userId = $auth ? (int)$auth['id'] : (isset($_GET['user_id']) ? (int)$_GET['user_id'] : null);
        $status = $_GET['status'] ?? null;
        $type = $_GET['type'] ?? null;
        $page = intval($_GET['page'] ?? 1);
        $limit = intval($_GET['limit'] ?? 20);

        if (!$userId || $userId <= 0) {
            Response::success('Blood requests', [
                'count' => 0,
                'requests' => [],
                'stats' => [
                    'pending' => 0,
                    'accepted' => 0,
                    'fulfilled' => 0,
                    'has_donor_activity' => false,
                    'registered_donors_count' => 0
                ]
            ]);
            return;
        }

        $list = $this->model->listRequests($status, $page, $limit, $type, $userId);
        $stats = $this->model->getRequestStats($userId);

        Response::success('Blood requests', [
            'count' => count($list),
            'requests' => $list,
            'stats' => $stats
        ]);
    }

    /**
     * GET /requests/stats
     */
    public function stats(): void {
        $auth = AuthMiddleware::optional();
        $userId = $auth ? (int)$auth['id'] : (isset($_GET['user_id']) ? (int)$_GET['user_id'] : null);
        if (!$userId) {
            Response::success('Request statistics', [
                'pending' => 0,
                'accepted' => 0,
                'fulfilled' => 0,
                'has_donor_activity' => false,
                'registered_donors_count' => 0
            ]);
            return;
        }

        $stats = $this->model->getRequestStats($userId);
        Response::success('Request statistics', $stats);
    }

    /**
     * GET /requests/{id} (Screens 20-21)
     */
    public function getOne(array $params): void {
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode)
            ? $this->model->findById((int)$idOrCode)
            : $this->model->findByCode($idOrCode);

        if (!$req) {
            Response::notFound('Blood request not found');
        }

        Response::success('Request details', $req);
    }

    /**
     * POST /requests/{id}/match (Screens 13-14: AI algorithmic ranking)
     */
    public function runMatch(array $params): void {
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $radius = isset($_GET['radius_km']) ? floatval($_GET['radius_km']) : null;
        $matchResult = $this->matchService->matchDonorsForRequest((int)$req['numericId'], $radius);

        Response::success('AI donor ranking calculated', $matchResult);
    }

    /**
     * GET /requests/{id}/matches/{donorId}/breakdown (Screen 14: Score breakdown)
     */
    public function getMatchBreakdown(array $params): void {
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $donorId = (int)preg_replace('/[^0-9]/', '', $params['donorId'] ?? '0');
        $breakdown = $this->matchService->getBreakdown((int)$req['numericId'], $donorId);

        if (!$breakdown) {
            Response::notFound('Match breakdown not found for this donor');
        }

        Response::success('Match score breakdown', $breakdown);
    }

    /**
     * POST /requests/{id}/send-to-donor (Screen 16: Direct dispatch)
     */
    public function sendToDonor(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $body = Validator::getJsonBody();
        $donorId = (int)preg_replace('/[^0-9]/', '', $body['donor_id'] ?? '0');

        Response::success('Request dispatched directly to donor', [
            'request_id' => $req['id'],
            'donor_id' => $donorId,
            'status' => 'PENDING'
        ]);
    }

    /**
     * POST /requests/{id}/geofence-notify (Screens 17-18: Broadcast geofence alert)
     */
    public function geofenceNotify(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $body = Validator::getJsonBody();
        $radiusKm = floatval($body['radius_km'] ?? $req['alertRadiusKm']);

        $res = $this->geofenceService->notifyDonorsInRange((int)$req['numericId'], $radiusKm);
        Response::success('Geofence broadcast alert sent to nearby donors', $res);
    }

    /**
     * GET /requests/{id}/donors-in-range?radius_km= (Screen 17: live count preview)
     */
    public function getDonorsInRangePreview(array $params): void {
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $radiusKm = floatval($_GET['radius_km'] ?? $req['alertRadiusKm']);
        $donors = $this->geofenceService->findDonorsInRange((int)$req['numericId'], $radiusKm, false);

        Response::success('Donors in range count', [
            'radiusKm' => $radiusKm,
            'count' => count($donors)
        ]);
    }

    /**
     * POST /requests/{id}/respond (Screens 20-21: accept/decline)
     */
    public function respond(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $body = Validator::getJsonBody();
        $action = strtolower($body['action'] ?? 'accept'); // 'accept' or 'decline'

        $this->model->respondToRequest((int)$req['numericId'], (int)$auth['id'], $action);
        $updated = $this->model->findById((int)$req['numericId']);

        Response::success($action === 'accept' ? 'Request accepted! Hospital notified.' : 'Request declined.', $updated);
    }

    /**
     * GET /requests/{id}/timeline (Screen 23)
     */
    public function getTimeline(array $params): void {
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $timeline = $this->model->getTimeline((int)$req['numericId']);
        Response::success('Request timeline', $timeline);
    }

    /**
     * POST /requests/{id}/cancel (Screen 23)
     */
    public function cancel(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $ok = $this->model->cancelRequest((int)$req['numericId'], (int)$auth['id']);
        if (!$ok) {
            Response::error('Unable to cancel request. Only the requester can cancel it.', 403);
        }
        Response::success('Request cancelled');
    }

    /**
     * POST /requests/{id}/fulfill (Screen 23)
     */
    public function fulfill(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $ok = $this->model->fulfillRequest((int)$req['numericId'], (int)$auth['id']);
        if (!$ok) {
            Response::error('Unable to fulfill request. Only the requester can fulfill it.', 403);
        }
        Response::success('Request fulfilled successfully');
    }

    /**
     * GET /requests/{id}/accepted-donor (Screen 24: Donor accepted card)
     */
    public function getAcceptedDonor(array $params): void {
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $donor = $this->model->getAcceptedDonor((int)$req['numericId']);
        if (!$donor) {
            Response::success('No donor accepted yet', null);
            return;
        }

        Response::success('Accepted donor details', $donor);
    }

    /**
     * GET /requests/{id}/matches
     */
    public function getMatches(array $params): void {
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $matches = $this->model->getMatchesForRequest((int)$req['numericId']);
        Response::success('Matched donors', [
            'request' => $req,
            'matches' => $matches
        ]);
    }

    /**
     * POST /requests/{id}/select-donor
     */
    public function selectDonor(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $body = Validator::getJsonBody();
        $donorId = (int)($body['donor_id'] ?? 0);
        if ($donorId <= 0) {
            Response::error('Invalid donor ID', 422);
        }

        $ok = $this->model->selectDonor((int)$req['numericId'], (int)$auth['id'], $donorId);
        if (!$ok) {
            Response::error('Failed to select donor. Ensure you are the requester.', 403);
        }

        Response::success('Donor selected successfully. Waiting for donor arrival.', [
            'request_id' => $req['id'],
            'donor_id' => $donorId,
            'status' => 'DONOR_SELECTED'
        ]);
    }

    /**
     * POST /requests/{id}/transit-status
     */
    public function updateTransitStatus(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $body = Validator::getJsonBody();
        $status = $body['status'] ?? '';

        $ok = $this->model->updateTransitStatus((int)$req['numericId'], (int)$auth['id'], $status);
        if (!$ok) {
            Response::error('Failed to update transit status', 400);
        }

        Response::success('Transit status updated', [
            'status' => $status
        ]);
    }

    /**
     * POST /requests/{id}/expand-radius
     */
    public function expandRadius(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idOrCode = $params['id'] ?? '';
        $req = is_numeric($idOrCode) ? $this->model->findById((int)$idOrCode) : $this->model->findByCode($idOrCode);
        if (!$req) {
            Response::notFound('Blood request not found');
        }

        $body = Validator::getJsonBody();
        $currentRadius = (float)($req['alertRadiusKm'] ?? 5.0);
        $newRadius = isset($body['radius_km']) ? (float)$body['radius_km'] : ($currentRadius < 10.0 ? 10.0 : ($currentRadius < 20.0 ? 20.0 : 30.0));

        $res = $this->geofenceService->notifyDonorsInRange((int)$req['numericId'], $newRadius);

        $db = Database::getConnection();
        $db->prepare('UPDATE blood_requests SET alert_radius_km = :r WHERE id = :id')->execute([
            'r' => $newRadius,
            'id' => (int)$req['numericId']
        ]);

        Response::success("Search radius expanded to {$newRadius} km", [
            'previousRadiusKm' => $currentRadius,
            'newRadiusKm' => $newRadius,
            'newMatchesCount' => count($res['notified_donors'] ?? [])
        ]);
    }
}

