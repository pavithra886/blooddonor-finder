<?php
/**
 * Geofence Controller
 * Blood Donor Finder
 */

require_once __DIR__ . '/../services/GeofenceService.php';
require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/Validator.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';

class GeofenceController {
    private GeofenceService $service;

    public function __construct() {
        $this->service = new GeofenceService();
    }

    /**
     * GET /me/geofences
     * Returns geofence circular regions that the Android client's GeofencingClient should register.
     */
    public function getUserGeofences(): void {
        $auth = AuthMiddleware::authenticate();
        $geofences = $this->service->getGeofencesForUser((int)$auth['id']);
        Response::success('Active geofences for device monitoring', [
            'count' => count($geofences),
            'geofences' => $geofences
        ]);
    }

    /**
     * POST /me/geofence-event
     * Invoked when phone enters or dwells inside an alert geofence
     */
    public function handleGeofenceEvent(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();

        $geofenceId = $body['geofence_id'] ?? '';
        $transition = $body['transition'] ?? 'ENTER'; // 'ENTER' or 'DWELL'
        $requestId = !empty($body['request_id']) ? (int)$body['request_id'] : null;

        error_log("[Geofence Event] User {$auth['id']} triggered {$transition} on {$geofenceId} (Request: {$requestId})");

        Response::success('Geofence event logged successfully', [
            'geofence_id' => $geofenceId,
            'transition' => $transition,
            'acknowledged' => true
        ]);
    }
}

