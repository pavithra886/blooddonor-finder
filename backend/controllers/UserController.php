<?php
/**
 * User & Profile Controller
 * Blood Donor Finder
 */

require_once __DIR__ . '/../models/User.php';
require_once __DIR__ . '/../models/Donor.php';
require_once __DIR__ . '/../models/DonorSetting.php';
require_once __DIR__ . '/../models/BloodRequest.php';
require_once __DIR__ . '/../models/Donation.php';
require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/Validator.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';

class UserController {
    private User $userModel;
    private Donor $donorModel;
    private DonorSetting $settingModel;
    private BloodRequestModel $requestModel;
    private Donation $donationModel;

    public function __construct() {
        $this->userModel = new User();
        $this->donorModel = new Donor();
        $this->settingModel = new DonorSetting();
        $this->requestModel = new BloodRequestModel();
        $this->donationModel = new Donation();
    }

    /**
     * GET /me
     */
    public function getProfile(): void {
        $auth = AuthMiddleware::authenticate();
        $user = $this->userModel->findById((int)$auth['id']);
        unset($user['password_hash']);
        Response::success('Profile retrieved', $user);
    }

    /**
     * PUT /me
     */
    public function updateProfile(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();

        // Never overwrite existing non-empty profile fields with empty strings or whitespace
        foreach (['full_name', 'blood_group', 'area_name', 'gender', 'current_role'] as $nonEmptyField) {
            if (array_key_exists($nonEmptyField, $body) && trim((string)$body[$nonEmptyField]) === '') {
                unset($body[$nonEmptyField]);
            }
        }
        if (array_key_exists('phone', $body) && $body['phone'] !== null && trim((string)$body['phone']) === '') {
            unset($body['phone']);
        }

        $v = Validator::make($body);
        if (!empty($body['blood_group'])) {
            $body['blood_group'] = strtoupper(trim((string)$body['blood_group']));
            $v->bloodGroup('blood_group');
        }
        if (!empty($body['phone'])) {
            $body['phone'] = trim((string)$body['phone']);
            $v->phone('phone');
        }
        if (array_key_exists('age', $body) && $body['age'] !== null && $body['age'] !== '') {
            $targetRole = $body['current_role'] ?? $auth['current_role'] ?? 'Recipient';
            $minAge = ($targetRole === 'Donor') ? 18 : 1;
            $maxAge = ($targetRole === 'Donor') ? 65 : 120;
            $v->integer('age', $minAge, $maxAge, "Age must be between {$minAge} and {$maxAge}.");
        }
        if (!empty($body['gender'])) {
            $body['gender'] = ucfirst(strtolower(trim((string)$body['gender'])));
            $v->in('gender', ['Male', 'Female', 'Other']);
        }
        if ($v->fails()) {
            Response::error($v->getFirstError(), 422, $v->getErrors());
        }

        // Keep age and date_of_birth consistent without overwriting a manual age edit with stale DOB
        if (!empty($body['date_of_birth'])) {
            $body['date_of_birth'] = trim((string)$body['date_of_birth']);
        } elseif (array_key_exists('age', $body) && $body['age'] !== null) {
            $body['date_of_birth'] = null;
        }

        $this->userModel->update((int)$auth['id'], $body);
        $this->donorModel->syncFromUserId((int)$auth['id']);
        $updated = $this->userModel->findById((int)$auth['id']);
        unset($updated['password_hash']);

        Response::success('Profile updated successfully', $updated);
    }

    /**
     * POST /me/register-profile (Screen 07)
     * Full profile creation with Age 18-65 validation, role, blood group, area
     */
    public function registerProfile(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();
        $v = Validator::make($body);

        $v->required('full_name')
          ->integer('age', 18, 65, 'Age must be between 18 and 65 for blood donation safety.')
          ->bloodGroup('blood_group')
          ->required('area_name')
          ->in('current_role', ['Donor', 'Recipient']);

        if (!empty($body['phone'])) {
            $v->phone('phone');
        }

        if ($v->fails()) {
            Response::error($v->getFirstError(), 422, $v->getErrors());
        }

        $updateData = [
            'full_name' => $body['full_name'],
            'age' => (int)$body['age'],
            'gender' => $body['gender'] ?? 'Other',
            'blood_group' => $body['blood_group'],
            'area_name' => $body['area_name'],
            'current_role' => $body['current_role'],
            'last_donation_date' => $body['last_donation_date'] ?? null
        ];
        if (!empty($body['phone'])) {
            $updateData['phone'] = trim((string)$body['phone']);
        }
        if (!empty($body['date_of_birth'])) {
            $updateData['date_of_birth'] = trim((string)$body['date_of_birth']);
        }

        $this->userModel->update((int)$auth['id'], $updateData);

        $this->donorModel->syncFromUserId((int)$auth['id']);
        $updated = $this->userModel->findById((int)$auth['id']);
        unset($updated['password_hash']);

        Response::success('Profile completed successfully', $updated);
    }

    /**
     * PUT /me/permissions (Screen 08)
     */
    public function updatePermissions(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();

        $this->userModel->update((int)$auth['id'], [
            'notification_permission' => $body['notification_permission'] ?? 'prompt',
            'location_permission' => $body['location_permission'] ?? 'prompt',
            'background_location_permission' => $body['background_location_permission'] ?? 'prompt'
        ]);

        Response::success('Permissions updated');
    }

    /**
     * PUT /me/fcm-token
     */
    public function updateFcmToken(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();
        $token = $body['fcm_token'] ?? '';

        if (empty($token)) {
            Response::error('fcm_token is required', 400);
        }

        $this->userModel->update((int)$auth['id'], ['fcm_token' => $token]);
        Response::success('FCM token registered successfully');
    }

    /**
     * PUT /me/location (Throttled GPS updates from WorkManager)
     */
    public function updateLocation(): void {
        $auth = AuthMiddleware::authenticate();
        $userId = (int)$auth['id'];
        $body = Validator::getJsonBody();

        $lat = isset($body['lat']) ? (float)$body['lat'] : null;
        $lng = isset($body['lng']) ? (float)$body['lng'] : null;
        $acc = isset($body['accuracy']) ? (float)$body['accuracy'] : null;

        if ($lat === null || $lng === null || ($lat == 0.0 && $lng == 0.0) || $lat < -90.0 || $lat > 90.0 || $lng < -180.0 || $lng > 180.0) {
            Response::error('Valid non-zero lat and lng coordinates are required', 400);
        }
        if ($acc !== null && $acc > 5000.0) {
            Response::error('GPS accuracy is too low (> 5000 m). Please wait for a better GPS fix.', 422);
        }

        $db = Database::getConnection();
        require_once __DIR__ . '/../core/Geo.php';

        // Server-side throttle: update if >= 10s elapsed, previous coords were missing/zero, or moved >= 25m
        $stmtCheck = $db->prepare('
            SELECT lat, lng, UNIX_TIMESTAMP(location_updated_at) as last_time
            FROM users WHERE id = :id LIMIT 1
        ');
        $stmtCheck->execute(['id' => $userId]);
        $curr = $stmtCheck->fetch();

        $now = time();
        $lastTime = (int)($curr['last_time'] ?? 0);
        $prevLat = isset($curr['lat']) ? (float)$curr['lat'] : 0.0;
        $prevLng = isset($curr['lng']) ? (float)$curr['lng'] : 0.0;
        $missingPrev = ($prevLat == 0.0 && $prevLng == 0.0);
        $movedKm = $missingPrev ? 999.0 : Geo::distance($prevLat, $prevLng, $lat, $lng);

        if ($missingPrev || ($now - $lastTime) >= 10 || $movedKm >= 0.025) {
            // Update user table
            $stmtUpdate = $db->prepare('
                UPDATE users 
                SET lat = :lat, lng = :lng, location_accuracy = :acc, is_online = 1, location_updated_at = NOW()
                WHERE id = :id
            ');
            $stmtUpdate->execute([
                'lat' => $lat,
                'lng' => $lng,
                'acc' => $acc,
                'id' => $userId
            ]);

            // Insert into location_logs
            $stmtLog = $db->prepare('
                INSERT INTO location_logs (user_id, lat, lng, accuracy, recorded_at)
                VALUES (:uid, :lat, :lng, :acc, NOW())
            ');
            $stmtLog->execute([
                'uid' => $userId,
                'lat' => $lat,
                'lng' => $lng,
                'acc' => $acc
            ]);
        }

        $this->donorModel->syncFromUserId((int)$auth['id']);
        Response::success('Location recorded successfully', [
            'lat' => $lat,
            'lng' => $lng,
            'accuracy' => $acc,
            'location_updated_at' => date('Y-m-d H:i:s')
        ]);
    }

    /**
     * PUT /me/availability (Screen 27: Available toggle)
     */
    public function updateAvailability(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();
        $available = !empty($body['is_available']);

        $updateFields = ['is_available' => $available ? 1 : 0];
        if ($available) {
            $db = Database::getConnection();
            $db->prepare('UPDATE users SET is_available = 1, is_online = 1, is_location_sharing_enabled = 1 WHERE id = :id')
               ->execute(['id' => (int)$auth['id']]);
        } else {
            $this->userModel->update((int)$auth['id'], $updateFields);
        }
        $this->donorModel->syncFromUserId((int)$auth['id']);
        Response::success('Availability status updated', ['is_available' => $available]);
    }

    /**
     * POST /me/role or PUT /me/role (Role switching)
     */
    public function updateRole(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();
        $role = $body['current_role'] ?? $body['role'] ?? 'Recipient';
        if (!in_array($role, ['Donor', 'Recipient'])) {
            Response::error('Role must be Donor or Recipient', 400);
        }

        $this->userModel->update((int)$auth['id'], ['current_role' => $role]);
        $this->donorModel->syncFromUserId((int)$auth['id']);
        $updated = $this->userModel->findById((int)$auth['id']);
        unset($updated['password_hash']);
        Response::success('Role updated successfully', $updated);
    }

    /**
     * GET /me/dashboard (Screen 27: Donor Dashboard)
     */
    public function getDashboard(): void {
        $auth = AuthMiddleware::authenticate();
        $userId = (int)$auth['id'];

        $user = $this->userModel->findById($userId);
        $settings = $this->settingModel->findByUserId($userId);
        $activeRequest = $this->requestModel->findActiveRequestForUser($userId);
        $donations = $this->donationModel->getForUser($userId);
        $latestVerified = $this->donationModel->getLatestVerifiedForUser($userId);

        $daysRested = $latestVerified ? $latestVerified['daysAgo'] : null;
        $readinessScore = $daysRested === null
            ? 80
            : min(100, max(60, 60 + ($daysRested >= 90 ? 30 : 10) + count($donations) * 2));

        Response::success('Donor dashboard data', [
            'donorName' => $user['full_name'],
            'donorBloodGroup' => $user['blood_group'],
            'isAvailable' => (bool)$user['is_available'],
            'geofenceActive' => (bool)$settings['geofenceEnabled'],
            'alertRadiusKm' => (float)$settings['alertRadiusKm'],
            'daysRested' => $daysRested,
            'donationReadinessScore' => $readinessScore,
            'totalDonations' => count($donations),
            'acceptedRequest' => $activeRequest
        ]);
    }

    /**
     * Build unified real eligibility payload from DB user profile + verified donations.
     */
    private function buildEligibilityPayload(array $user, int $userId): array {
        // 1. Dynamic age from date_of_birth, or stored age if explicitly provided
        $dob = $user['date_of_birth'] ?? null;
        $age = null;
        if (!empty($dob)) {
            try {
                $dobDt = new DateTime($dob);
                $nowDt = new DateTime('today');
                $age = (int)$dobDt->diff($nowDt)->y;
            } catch (Exception $e) {
                $age = null;
            }
        } elseif (isset($user['age']) && is_numeric($user['age']) && (int)$user['age'] > 0) {
            $age = (int)$user['age'];
        }

        // 2. Weight (only if actually entered)
        $weightKg = (isset($user['weight_kg']) && is_numeric($user['weight_kg']) && (float)$user['weight_kg'] > 0)
            ? round((float)$user['weight_kg'], 1)
            : null;

        // 3. Verified completed donation ONLY
        $latestVerified = $this->donationModel->getLatestVerifiedForUser($userId);
        $lastDonationDate = $latestVerified ? $latestVerified['formattedDate'] : null;
        $daysSinceLastDonation = $latestVerified ? $latestVerified['daysAgo'] : null;

        // 4. Real medical screening answers (null if not answered)
        $feelingWell = isset($user['feeling_well_today']) && $user['feeling_well_today'] !== null
            ? (bool)$user['feeling_well_today']
            : null;
        $recentIllness = isset($user['recent_illness']) && $user['recent_illness'] !== null
            ? (bool)$user['recent_illness']
            : null;
        $recentMedication = isset($user['recent_medication']) && $user['recent_medication'] !== null
            ? (bool)$user['recent_medication']
            : null;
        $medicationDetails = $user['medication_details'] ?? null;
        $tattooRecent = isset($user['tattoo_in_last_6_months']) && $user['tattoo_in_last_6_months'] !== null
            ? (bool)$user['tattoo_in_last_6_months']
            : null;
        $recentSurgery = isset($user['recent_surgery']) && $user['recent_surgery'] !== null
            ? (bool)$user['recent_surgery']
            : null;
        $isPregnant = isset($user['is_pregnant']) && $user['is_pregnant'] !== null
            ? (bool)$user['is_pregnant']
            : null;
        $chronicIllness = isset($user['chronic_illness']) && $user['chronic_illness'] !== null
            ? (bool)$user['chronic_illness']
            : null;

        $allRequiredAnswered = ($age !== null && $weightKg !== null && $feelingWell !== null && $recentMedication !== null);

        $hasReviewFlags = false;
        if ($allRequiredAnswered) {
            if ($age < 18 || $age > 65 || $weightKg < 45.0) {
                $hasReviewFlags = true;
            }
            if ($feelingWell === false || $recentIllness === true || $recentMedication === true ||
                $tattooRecent === true || $recentSurgery === true || $isPregnant === true || $chronicIllness === true) {
                $hasReviewFlags = true;
            }
            if ($daysSinceLastDonation !== null && $daysSinceLastDonation < 90) {
                $hasReviewFlags = true;
            }
        }

        if (!$allRequiredAnswered) {
            $assessmentStatus = 'INCOMPLETE';
            $assessmentMessage = 'Please complete your health information.';
        } elseif ($hasReviewFlags) {
            $assessmentStatus = 'NEEDS_REVIEW';
            $assessmentMessage = 'Your information requires review by medical personnel.';
        } else {
            $assessmentStatus = 'COMPLETED';
            $assessmentMessage = 'Self-assessment completed. Awaiting professional eligibility assessment.';
        }

        return [
            'age' => $age,
            'dateOfBirth' => $dob,
            'weightKg' => $weightKg,
            'lastDonationDate' => $lastDonationDate,
            'daysSinceLastDonation' => $daysSinceLastDonation,
            'feelingWellToday' => $feelingWell,
            'recentIllness' => $recentIllness,
            'recentMedication' => $recentMedication,
            'medicationDetails' => $medicationDetails,
            'tattooInLast6Months' => $tattooRecent,
            'recentSurgery' => $recentSurgery,
            'isPregnant' => $isPregnant,
            'chronicIllness' => $chronicIllness,
            'eligibilityAssessedAt' => $user['eligibility_assessed_at'] ?? null,
            'assessmentStatus' => $assessmentStatus,
            'assessmentMessage' => $assessmentMessage,
            'disclaimer' => 'This is a preliminary self-assessment only and does not constitute medical clearance. Final eligibility must be determined by qualified medical personnel.'
        ];
    }

    /**
     * POST /me/eligibility-check (Screen 28: Eligibility checker)
     */
    public function checkEligibility(): void {
        $auth = AuthMiddleware::authenticate();
        $userId = (int)$auth['id'];
        $body = Validator::getJsonBody();

        $updateData = [
            'eligibility_assessed_at' => date('Y-m-d H:i:s')
        ];

        if (!empty($body['date_of_birth'])) {
            $updateData['date_of_birth'] = $body['date_of_birth'];
            try {
                $dobDt = new DateTime($body['date_of_birth']);
                $updateData['age'] = (int)$dobDt->diff(new DateTime('today'))->y;
            } catch (Exception $e) {}
        } elseif (isset($body['age']) && is_numeric($body['age']) && (int)$body['age'] > 0) {
            $updateData['age'] = (int)$body['age'];
        }

        if (isset($body['weight_kg']) && is_numeric($body['weight_kg']) && (float)$body['weight_kg'] > 0) {
            $updateData['weight_kg'] = (float)$body['weight_kg'];
        }
        if (array_key_exists('feeling_well_today', $body)) {
            $updateData['feeling_well_today'] = $body['feeling_well_today'] ? 1 : 0;
        }
        if (array_key_exists('recent_illness', $body)) {
            $updateData['recent_illness'] = $body['recent_illness'] ? 1 : 0;
        }
        if (array_key_exists('recent_medication', $body)) {
            $updateData['recent_medication'] = $body['recent_medication'] ? 1 : 0;
        }
        if (isset($body['medication_details'])) {
            $updateData['medication_details'] = trim((string)$body['medication_details']);
        }
        if (array_key_exists('tattoo_in_last_6_months', $body)) {
            $updateData['tattoo_in_last_6_months'] = $body['tattoo_in_last_6_months'] ? 1 : 0;
        }
        if (array_key_exists('recent_surgery', $body)) {
            $updateData['recent_surgery'] = $body['recent_surgery'] ? 1 : 0;
        }
        if (array_key_exists('is_pregnant', $body)) {
            $updateData['is_pregnant'] = $body['is_pregnant'] ? 1 : 0;
        }
        if (array_key_exists('chronic_illness', $body)) {
            $updateData['chronic_illness'] = $body['chronic_illness'] ? 1 : 0;
        }

        $this->userModel->update($userId, $updateData);
        $updatedUser = $this->userModel->findById($userId);
        $payload = $this->buildEligibilityPayload($updatedUser, $userId);

        $statusEnum = match ($payload['assessmentStatus']) {
            'NEEDS_REVIEW' => 'NEEDS_MEDICAL_REVIEW',
            'COMPLETED' => 'ASSESSMENT_COMPLETED',
            default => 'NOT_ASSESSED'
        };
        $this->userModel->update($userId, ['eligibility_status' => $statusEnum]);

        Response::success('Self-assessment saved', $payload);
    }

    /**
     * GET /me/eligibility
     */
    public function getEligibility(): void {
        $auth = AuthMiddleware::authenticate();
        $userId = (int)$auth['id'];
        $user = $this->userModel->findById($userId);
        $payload = $this->buildEligibilityPayload($user, $userId);

        Response::success('Eligibility status', $payload);
    }

    /**
     * PUT /me/settings (Screen 32: Settings)
     */
    public function updateSettings(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();

        if (isset($body['show_phone'])) {
            $this->userModel->update((int)$auth['id'], ['show_phone' => $body['show_phone'] ? 1 : 0]);
        }
        if (!empty($body['alert_settings'])) {
            $this->settingModel->saveSettings((int)$auth['id'], $body['alert_settings']);
        }

        Response::success('Settings updated');
    }

    /**
     * DELETE /me (Screen 32: Account deletion)
     */
    public function deleteAccount(): void {
        $auth = AuthMiddleware::authenticate();
        $this->userModel->deleteAccount((int)$auth['id']);
        Response::success('Account permanently deleted');
    }
}

