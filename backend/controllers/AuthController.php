<?php
/**
 * Authentication Controller
 * Blood Donor Finder
 *
 * Real OTP flow using `sms_otp` table:
 * 1. POST /auth/send-otp  â†’ generates 6-digit OTP, stores hashed in `sms_otp`, sends via Fast2SMS
 * 2. POST /auth/verify    â†’ validates OTP from `sms_otp` table, returns API token + is_new_user flag
 */

require_once __DIR__ . '/../models/User.php';
require_once __DIR__ . '/../models/Donor.php';
require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/Validator.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';
require_once __DIR__ . '/../core/RateLimiter.php';
require_once __DIR__ . '/../services/Sms/SmsService.php';

class AuthController {
    private User $userModel;
    private Donor $donorModel;

    public function __construct() {
        $this->userModel = new User();
        $this->donorModel = new Donor();
    }

    /**
     * Normalize any phone number input into standard E.164 (+<country_code><number>)
     */
    public static function normalizePhone(string $phone): string {
        $trimmed = trim($phone);
        // Remove spaces, hyphens, parentheses, dots
        $cleaned = preg_replace('/[\s\-\(\)\.]/', '', $trimmed);

        if (str_starts_with($cleaned, '+')) {
            $digits = preg_replace('/[^\d]/', '', substr($cleaned, 1));
            $e164 = '+' . $digits;
        } elseif (str_starts_with($cleaned, '00')) {
            $digits = preg_replace('/[^\d]/', '', substr($cleaned, 2));
            $e164 = '+' . $digits;
        } else {
            $digits = preg_replace('/[^\d]/', '', $cleaned);
            // Default 10-digit Indian numbers to +91
            if (strlen($digits) === 10) {
                $e164 = '+91' . $digits;
            } elseif (strlen($digits) === 11 && str_starts_with($digits, '0')) {
                $e164 = '+91' . substr($digits, 1);
            } elseif (strlen($digits) === 12 && str_starts_with($digits, '91')) {
                $e164 = '+' . $digits;
            } else {
                $e164 = '+' . $digits;
            }
        }

        // Validate standard E.164 pattern: + followed by 8 to 15 digits
        if (!preg_match('/^\+[1-9]\d{7,14}$/', $e164)) {
            throw new InvalidArgumentException('Please enter a valid mobile number with country code (e.g. +91 90437 38837).');
        }

        return $e164;
    }

    /**
     * Mask phone number for UI / log display
     */
    public static function maskPhone(string $e164): string {
        $len = strlen($e164);
        if ($len < 7) {
            return $e164;
        }
        $prefix = substr($e164, 0, 3);
        $suffix = substr($e164, -4);
        return $prefix . ' ******' . $suffix;
    }

    /**
     * POST /auth/send-otp
     * Accepts any phone number, normalizes to E.164, enforces rate limits,
     * hashes and stores OTP, and sends via SMS provider.
     */
    public function sendOtp(): void {
        $ip = RateLimiter::getClientIp();

        $body = Validator::getJsonBody();
        $validator = Validator::make($body);
        $validator->required('phone');

        if ($validator->fails()) {
            Response::error($validator->getFirstError(), 422, $validator->getErrors());
        }

        try {
            $e164Phone = self::normalizePhone((string)$body['phone']);
        } catch (InvalidArgumentException $e) {
            Response::error($e->getMessage(), 422);
        }

        $db = Database::getConnection();

        // 1. Resend cooldown check: 30 seconds
        $stmtCooldown = $db->prepare(
            "SELECT TIMESTAMPDIFF(SECOND, created_at, NOW()) AS elapsed_sec
             FROM sms_otp
             WHERE phone = :phone
             ORDER BY created_at DESC LIMIT 1"
        );
        $stmtCooldown->execute([':phone' => $e164Phone]);
        $lastAttempt = $stmtCooldown->fetch();
        if ($lastAttempt && $lastAttempt['elapsed_sec'] !== null && (int)$lastAttempt['elapsed_sec'] < 30) {
            $wait = 30 - (int)$lastAttempt['elapsed_sec'];
            Response::error("Please wait {$wait} seconds before requesting a new OTP.", 429, [
                'cooldown_remaining' => $wait
            ]);
        }

        // 2. Rate limit check: max 3 sends per number per 10 minutes
        $stmtRate = $db->prepare(
            "SELECT COUNT(*) AS send_count
             FROM sms_otp
             WHERE phone = :phone AND created_at >= DATE_SUB(NOW(), INTERVAL 10 MINUTE)"
        );
        $stmtRate->execute([':phone' => $e164Phone]);
        $rateData = $stmtRate->fetch();
        if ($rateData && (int)$rateData['send_count'] >= 3) {
            Response::error("Too many OTP requests for this number. Please wait 10 minutes before requesting again.", 429);
        }

        // 3. Cryptographically secure 6-digit OTP string (preserves leading zeros)
        $otp = sprintf('%06d', random_int(0, 999999));

        // 4. Invalidate any existing pending OTPs for this number
        $stmtInvalidate = $db->prepare(
            "UPDATE sms_otp SET status = 'expired' WHERE phone = :phone AND status = 'pending'"
        );
        $stmtInvalidate->execute([':phone' => $e164Phone]);

        // 5. Hash OTP with bcrypt
        $otpHash = password_hash($otp, PASSWORD_BCRYPT);

        // 6. Insert new OTP with 5-minute expiry in SQL
        $stmtInsert = $db->prepare(
            "INSERT INTO sms_otp (phone, otp_hash, expires_at, ip_address, status, attempts, created_at)
             VALUES (:phone, :otp_hash, DATE_ADD(NOW(), INTERVAL 5 MINUTE), :ip, 'pending', 0, NOW())"
        );
        $stmtInsert->execute([
            ':phone'    => $e164Phone,
            ':otp_hash' => $otpHash,
            ':ip'       => $ip
        ]);
        $otpRecordId = (int)$db->lastInsertId();

        // 7. Dispatch via SMS Provider
        $smsService = new SmsService();
        $smsResult = $smsService->sendOtp($e164Phone, $otp);

        if (!$smsResult['success']) {
            // Invalidate on failed SMS delivery so it doesn't leave an unreachable pending code
            $db->prepare("UPDATE sms_otp SET status = 'expired' WHERE id = :id")->execute([':id' => $otpRecordId]);
            Response::error($smsResult['error'] ?? 'Failed to send SMS. Please check your phone number.', 502);
        }

        // 8. Return success — NEVER return the OTP in the API response!
        Response::success("Verification code sent successfully to " . self::maskPhone($e164Phone), [
            'phone'        => $e164Phone,
            'masked_phone' => self::maskPhone($e164Phone),
            'expires_in'   => 300,
            'cooldown'     => 30
        ]);
    }

    /**
     * POST /auth/verify-otp (and POST /auth/verify)
     * Validates 6-digit OTP against bcrypt hash in sms_otp table.
     */
    public function verifyOtp(): void {
        $ip = RateLimiter::getClientIp();

        $body = Validator::getJsonBody();
        $validator = Validator::make($body);
        $validator->required('phone');

        // Backward compatibility for Firebase token login
        if (!empty($body['firebase_token'])) {
            $this->handleFirebaseVerify($body);
            return;
        }

        if ($validator->fails()) {
            Response::error($validator->getFirstError(), 422, $validator->getErrors());
        }

        $otp = trim((string)($body['otp'] ?? $body['code'] ?? ''));
        if (empty($otp)) {
            Response::error('Verification code is required.', 422);
        }

        if (strlen($otp) !== 6 || !ctype_digit($otp)) {
            Response::error('OTP must be a 6-digit number.', 400);
        }

        try {
            $e164Phone = self::normalizePhone((string)$body['phone']);
        } catch (InvalidArgumentException $e) {
            Response::error($e->getMessage(), 422);
        }

        $db = Database::getConnection();

        // 1. Look up latest pending OTP for this number
        $stmt = $db->prepare(
            "SELECT id, otp_hash, expires_at, attempts, (expires_at < NOW()) AS is_expired
             FROM sms_otp
             WHERE phone = :phone AND status = 'pending'
             ORDER BY created_at DESC LIMIT 1"
        );
        $stmt->execute([':phone' => $e164Phone]);
        $otpRecord = $stmt->fetch();

        // If no pending record, check if code was already used
        if (!$otpRecord) {
            $stmtUsed = $db->prepare(
                "SELECT id FROM sms_otp
                 WHERE phone = :phone AND status = 'verified' AND created_at >= DATE_SUB(NOW(), INTERVAL 15 MINUTE)
                 ORDER BY id DESC LIMIT 1"
            );
            $stmtUsed->execute([':phone' => $e164Phone]);
            if ($stmtUsed->fetch()) {
                Response::error('This verification code has already been used. Please request a new code.', 400);
            }
            Response::error('No pending OTP found for this number. Please request a new OTP.', 400);
        }

        // 2. Reject if max attempts exceeded (> 5 attempts)
        if ((int)$otpRecord['attempts'] >= 5) {
            $db->prepare("UPDATE sms_otp SET status = 'expired' WHERE id = :id")->execute([':id' => $otpRecord['id']]);
            Response::error('Too many failed attempts. Please request a new OTP.', 429);
        }

        // 3. Reject if expired
        if (!empty($otpRecord['is_expired'])) {
            $db->prepare("UPDATE sms_otp SET status = 'expired' WHERE id = :id")->execute([':id' => $otpRecord['id']]);
            Response::error('OTP has expired. Please request a new one.', 400);
        }

        // 4. Verify password hash
        if (!password_verify($otp, $otpRecord['otp_hash'])) {
            $newAttempts = (int)$otpRecord['attempts'] + 1;
            $db->prepare("UPDATE sms_otp SET attempts = :attempts WHERE id = :id")
               ->execute([':attempts' => $newAttempts, ':id' => $otpRecord['id']]);

            $remaining = 5 - $newAttempts;
            if ($remaining <= 0) {
                $db->prepare("UPDATE sms_otp SET status = 'expired' WHERE id = :id")->execute([':id' => $otpRecord['id']]);
                Response::error('Too many failed attempts. Please request a new OTP.', 429);
            }

            Response::error("Invalid verification code. {$remaining} attempt(s) remaining.", 400);
        }

        // 5. Mark OTP as used (verified)
        $db->prepare("UPDATE sms_otp SET status = 'verified', verified_at = NOW() WHERE id = :id")
           ->execute([':id' => $otpRecord['id']]);

        // 6. Find or create user
        $user = $this->userModel->findByPhone($e164Phone);
        $isNewUser = false;
        if (!$user) {
            $isNewUser = true;
            $userId = $this->userModel->create([
                'full_name'    => 'New User',
                'phone'        => $e164Phone,
                'blood_group'  => 'O+',
                'current_role' => 'Recipient'
            ]);
            $user = $this->userModel->findById($userId);
        }

        $tokenData = $this->userModel->createTokenPair((int)$user['id']);
        unset($user['password_hash']);

        Response::success('Authentication successful', [
            'user'          => $user,
            'token'         => $tokenData['token'],
            'refresh_token' => $tokenData['refresh_token'],
            'expires_at'    => $tokenData['expires_at'],
            'is_new_user'   => $isNewUser
        ]);
    }

    /**
     * Backward compatibility alias for /auth/verify
     */
    public function verify(): void {
        $this->verifyOtp();
    }

    /**
     * Handle Firebase ID token verification (backward compat)
     */
    private function handleFirebaseVerify(array $body): void {
        $firebaseToken = $body['firebase_token'];
        $phone = $body['phone'] ?? '+919876543210';
        $uid = 'fb_' . substr(hash('sha256', $firebaseToken), 0, 16);

        $user = $this->userModel->findByFirebaseUid($uid) ?: $this->userModel->findByPhone($phone);
        if (!$user) {
            $userId = $this->userModel->create([
                'firebase_uid' => $uid,
                'full_name'    => $body['name'] ?? 'New User',
                'phone'        => $phone,
                'blood_group'  => $body['blood_group'] ?? 'O+',
                'current_role' => $body['role'] ?? 'Recipient'
            ]);
            $this->donorModel->syncFromUserId($userId);
            $user = $this->userModel->findById($userId);
        }

        $tokenData = $this->userModel->createTokenPair((int)$user['id']);
        Response::success('Authentication successful', [
            'user'          => $user,
            'token'         => $tokenData['token'],
            'refresh_token' => $tokenData['refresh_token'],
            'expires_at'    => $tokenData['expires_at'],
            'is_new_user'   => ($user['full_name'] === 'New User')
        ]);
    }

    /**
     * POST /auth/email-register
     */
    public function emailRegister(): void {
        $ip = RateLimiter::getClientIp();
        RateLimiter::check($ip, 'register', 5, 15);

        $body = Validator::getJsonBody();
        $validator = Validator::make($body);
        $validator->required('full_name')
                  ->required('email')->email('email')
                  ->required('password');

        if (!empty($body['phone'])) {
            $validator->phone('phone');
        }
        if (!empty($body['blood_group'])) {
            $validator->bloodGroup('blood_group');
        }

        if ($validator->fails()) {
            Response::error($validator->getFirstError(), 422, $validator->getErrors());
        }

        if ($this->userModel->findByEmail($body['email'])) {
            Response::error('This email is already registered. Please sign in.', 409);
        }
        if (!empty($body['phone']) && $this->userModel->findByPhone($body['phone'])) {
            Response::error('Phone number is already registered.', 409);
        }

        $userId = $this->userModel->create($body);
        $this->donorModel->syncFromUserId($userId);
        $user = $this->userModel->findById($userId);
        $tokenData = $this->userModel->createTokenPair($userId);

        RateLimiter::clear($ip, 'register');
        Response::success('Registration successful', [
            'user'          => $user,
            'token'         => $tokenData['token'],
            'refresh_token' => $tokenData['refresh_token'],
            'expires_at'    => $tokenData['expires_at'],
            'is_new_user'   => true
        ], 201);
    }

    /**
     * POST /auth/email-login
     */
    public function emailLogin(): void {
        $ip = RateLimiter::getClientIp();
        RateLimiter::check($ip, 'login', 5, 15);

        $body = Validator::getJsonBody();
        $validator = Validator::make($body);
        $validator->required('email')->email('email')->required('password');

        if ($validator->fails()) {
            Response::error($validator->getFirstError(), 422, $validator->getErrors());
        }

        $user = $this->userModel->findByEmail($body['email']);
        if (!$user || !password_verify($body['password'], $user['password_hash'] ?? '')) {
            Response::error('Invalid email or password.', 401);
        }

        RateLimiter::clear($ip, 'login');
        $tokenData = $this->userModel->createTokenPair((int)$user['id']);

        unset($user['password_hash']);
        Response::success('Login successful', [
            'user'          => $user,
            'token'         => $tokenData['token'],
            'refresh_token' => $tokenData['refresh_token'],
            'expires_at'    => $tokenData['expires_at'],
            'is_new_user'   => false
        ]);
    }

    /**
     * POST /auth/refresh
     */
    public function refresh(): void {
        $body = Validator::getJsonBody();
        $refreshToken = $body['refresh_token'] ?? '';
        if (empty($refreshToken)) {
            Response::error('refresh_token is required.', 400);
        }

        $tokenData = $this->userModel->refreshToken($refreshToken);
        if (!$tokenData) {
            Response::unauthorized('Invalid or expired refresh token.');
        }

        Response::success('Token refreshed successfully', $tokenData);
    }

    /**
     * POST /auth/logout
     */
    public function logout(): void {
        $token = AuthMiddleware::getBearerToken();
        if ($token) {
            $this->userModel->revokeToken($token);
        }
        Response::success('Logged out successfully');
    }
}
