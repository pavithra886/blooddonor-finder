<?php
/**
 * REST API Entry Point & Route Registry
 * Blood Donor Finder
 */

date_default_timezone_set('Asia/Kolkata');

require_once __DIR__ . '/../config/database.php';

$isProduction = strtolower((string)(getenv('APP_ENV') ?: 'development')) === 'production';
ini_set('display_errors', $isProduction ? '0' : '1');
ini_set('log_errors', '1');

$allowedOrigin = getenv('CORS_ALLOWED_ORIGIN') ?: '*';
header('X-Content-Type-Options: nosniff');
header("Access-Control-Allow-Origin: {$allowedOrigin}");
header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization, X-Requested-With, Accept');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

require_once __DIR__ . '/../core/Router.php';

// Controllers
require_once __DIR__ . '/../controllers/AuthController.php';
require_once __DIR__ . '/../controllers/UserController.php';
require_once __DIR__ . '/../controllers/DonorController.php';
require_once __DIR__ . '/../controllers/RequestController.php';
require_once __DIR__ . '/../controllers/HomeController.php';
require_once __DIR__ . '/../controllers/NotificationController.php';
require_once __DIR__ . '/../controllers/BloodBankController.php';
require_once __DIR__ . '/../controllers/DonationController.php';
require_once __DIR__ . '/../controllers/FeedbackController.php';
require_once __DIR__ . '/../controllers/AreaController.php';
require_once __DIR__ . '/../controllers/CompatibilityController.php';
require_once __DIR__ . '/../controllers/GeofenceController.php';
require_once __DIR__ . '/../controllers/EmergencyController.php';
require_once __DIR__ . '/../controllers/LocationController.php';
require_once __DIR__ . '/../controllers/TrackingController.php';
require_once __DIR__ . '/../controllers/AiController.php';

$router = new Router();

// ================= AI Blood Assistant (AI Blood Guide) =================
$router->post('/ai/chat', [AiController::class, 'chat']);
$router->post('/ai/blood-guide', [AiController::class, 'chat']);
$router->get('/ai/conversations', [AiController::class, 'listConversations']);
$router->get('/ai/conversations/{id}', [AiController::class, 'getConversation']);
$router->delete('/ai/conversations/{id}', [AiController::class, 'deleteConversation']);
$router->post('/ai/conversations/{id}/clear', [AiController::class, 'clearConversation']);
$router->post('/ai/regenerate', [AiController::class, 'regenerate']);

// ================= 1. Auth Endpoints (Screens 05 - 07) =================
$router->post('/auth/send-otp', [AuthController::class, 'sendOtp']);
$router->post('/auth/verify-otp', [AuthController::class, 'verifyOtp']);
$router->post('/auth/verify', [AuthController::class, 'verifyOtp']);
$router->post('/auth/email-register', [AuthController::class, 'emailRegister']);
$router->post('/auth/email-login', [AuthController::class, 'emailLogin']);
$router->post('/auth/logout', [AuthController::class, 'logout']);
$router->post('/auth/refresh', [AuthController::class, 'refresh']);

// ================= 2. Profile & Account (Screens 07, 08, 32) =================
$router->get('/me', [UserController::class, 'getProfile']);
$router->put('/me', [UserController::class, 'updateProfile']);
$router->post('/me/role', [UserController::class, 'updateRole']);
$router->put('/me/role', [UserController::class, 'updateRole']);
$router->post('/me/register-profile', [UserController::class, 'registerProfile']);
$router->put('/me/permissions', [UserController::class, 'updatePermissions']);
$router->put('/me/fcm-token', [UserController::class, 'updateFcmToken']);
$router->put('/me/location', [UserController::class, 'updateLocation']);
$router->put('/me/settings', [UserController::class, 'updateSettings']);
$router->delete('/me', [UserController::class, 'deleteAccount']);

// ================= 3. Home Feed (Screen 09) =================
$router->get('/home', [HomeController::class, 'index']);

// ================= 4. Donor Search & Profiles (Screens 10, 11, 25, 26) =================
$router->get('/donors/search', [DonorController::class, 'search']);
$router->get('/donors/find', [DonorController::class, 'find']);
$router->get('/donors/pins', [DonorController::class, 'getNearbyPins']);
$router->get('/donors/{id}', [DonorController::class, 'getDonorProfile']);
$router->get('/donors/{id}/contact', [DonorController::class, 'getContactInfo']);

// ================= 5. Donor Alerts & Dashboard (Screens 19, 27) =================
$router->get('/me/alert-settings', [DonorController::class, 'getAlertSettings']);
$router->put('/me/alert-settings', [DonorController::class, 'updateAlertSettings']);
$router->put('/me/availability', [UserController::class, 'updateAvailability']);
$router->get('/me/dashboard', [UserController::class, 'getDashboard']);

// ================= 6. Eligibility (Screen 28) =================
$router->post('/me/eligibility-check', [UserController::class, 'checkEligibility']);
$router->get('/me/eligibility', [UserController::class, 'getEligibility']);

// ================= 7. Blood Requests (Screens 12 - 14, 16 - 18, 20 - 24) =================
$router->post('/requests', [RequestController::class, 'create']);
$router->get('/requests', [RequestController::class, 'list']);
$router->get('/requests/stats', [RequestController::class, 'stats']);
$router->get('/requests/{id}', [RequestController::class, 'getOne']);
$router->get('/requests/{id}/matches', [RequestController::class, 'getMatches']);
$router->post('/requests/{id}/match', [RequestController::class, 'runMatch']);
$router->get('/requests/{id}/matches/{donorId}/breakdown', [RequestController::class, 'getMatchBreakdown']);
$router->post('/requests/{id}/select-donor', [RequestController::class, 'selectDonor']);
$router->post('/requests/{id}/transit-status', [RequestController::class, 'updateTransitStatus']);
$router->post('/requests/{id}/expand-radius', [RequestController::class, 'expandRadius']);
$router->post('/requests/{id}/send-to-donor', [RequestController::class, 'sendToDonor']);
$router->post('/requests/{id}/geofence-notify', [RequestController::class, 'geofenceNotify']);
$router->get('/requests/{id}/donors-in-range', [RequestController::class, 'getDonorsInRangePreview']);
$router->post('/requests/{id}/respond', [RequestController::class, 'respond']);
$router->get('/requests/{id}/timeline', [RequestController::class, 'getTimeline']);
$router->post('/requests/{id}/cancel', [RequestController::class, 'cancel']);
$router->post('/requests/{id}/fulfill', [RequestController::class, 'fulfill']);
$router->post('/requests/{id}/donor-reached', [RequestController::class, 'donorReached']);
$router->post('/requests/{id}/donor-complete', [RequestController::class, 'donorComplete']);
$router->post('/requests/{id}/recipient-confirm', [RequestController::class, 'recipientConfirm']);
$router->get('/requests/{id}/accepted-donor', [RequestController::class, 'getAcceptedDonor']);

// ================= Dedicated Emergency Blood Request System =================
$router->post('/emergency/create', [EmergencyController::class, 'create']);
$router->get('/emergency/active', [EmergencyController::class, 'listActive']);
$router->get('/emergency/{id}', [EmergencyController::class, 'getOne']);
$router->post('/emergency/{id}/accept', [EmergencyController::class, 'accept']);
$router->post('/emergency/{id}/reject', [EmergencyController::class, 'reject']);
$router->post('/emergency/{id}/escalate', [EmergencyController::class, 'escalate']);
$router->post('/emergency/{id}/cancel', [EmergencyController::class, 'cancel']);
$router->post('/emergency/{id}/close', [EmergencyController::class, 'close']);
$router->get('/emergency/{id}/tracking', [EmergencyController::class, 'getTracking']);

// ================= Location Sharing & Smart Nearby Donors =================
$router->post('/location/update', [LocationController::class, 'update']);
$router->post('/location/sharing', [LocationController::class, 'toggleSharing']);
$router->get('/location/status', [LocationController::class, 'getStatus']);
$router->post('/location/stop', [LocationController::class, 'stopSharing']);
$router->get('/donors/nearby', [LocationController::class, 'searchNearby']);
$router->post('/donors/nearby', [LocationController::class, 'searchNearby']);

// ================= Real-Time GPS Donor Tracking (Sessions & Live Updates) =================
$router->post('/tracking/request', [TrackingController::class, 'requestTracking']);
$router->post('/tracking/donor-location', [TrackingController::class, 'updateDonorLocation']);
$router->get('/tracking/active', [TrackingController::class, 'getActiveSession']);
$router->get('/tracking/request/{id}', [TrackingController::class, 'getRequestLiveTracking']);
$router->post('/tracking/live-update', [TrackingController::class, 'updateRequestLiveInfo']);
$router->get('/tracking/{id}', [TrackingController::class, 'getSession']);
$router->post('/tracking/{id}/respond', [TrackingController::class, 'respondTracking']);
$router->post('/tracking/{id}/stop', [TrackingController::class, 'stopTracking']);

// ================= 8. Geofencing (Phone Sync & Events) =================
$router->get('/me/geofences', [GeofenceController::class, 'getUserGeofences']);
$router->post('/me/geofence-event', [GeofenceController::class, 'handleGeofenceEvent']);

// ================= 9. Donation History (Screen 29) =================
$router->get('/me/donations', [DonationController::class, 'list']);
$router->post('/me/donations', [DonationController::class, 'create']);
$router->post('/donations/{id}/feedback', [FeedbackController::class, 'submit']);
$router->get('/donors/{id}/feedback', [FeedbackController::class, 'getDonorFeedback']);
$router->get('/me/feedback', [FeedbackController::class, 'getMyFeedback']);

// ================= 10. Notifications (Screen 30) =================
$router->get('/notifications', [NotificationController::class, 'list']);
$router->post('/notifications/read-all', [NotificationController::class, 'markAllRead']);
$router->post('/notifications/nearby-check', [NotificationController::class, 'checkNearbyDonors']);
$router->post('/notifications/{id}/read', [NotificationController::class, 'markRead']);

// ================= 11. Facilities, Areas & Compatibility (Screens 07, 15, 31) =================
$router->get('/blood-banks', [BloodBankController::class, 'list']);
$router->get('/facilities', [BloodBankController::class, 'list']);
$router->get('/facilities/nearby', [BloodBankController::class, 'list']);
$router->get('/areas', [AreaController::class, 'search']);
$router->get('/compatibility/{group}', [CompatibilityController::class, 'getMatrix']);

// Root health check
$router->get('/', function() {
    require_once __DIR__ . '/../core/Response.php';
    Response::success('Blood Donor Finder API v1.0', [
        'version' => '1.0.0',
        'status'  => 'running',
        'db'      => 'connected'
    ]);
});

// Dispatch matching route
$router->dispatch();

