<?php
/**
 * Development SMS Provider
 * Logs the OTP strictly to server console / error_log only.
 * NEVER returns the OTP in the API response or UI.
 */

require_once __DIR__ . '/SmsProviderInterface.php';

class DevSmsProvider implements SmsProviderInterface {
    public function sendOtp(string $e164Phone, string $otp): array {
        // Log to Apache/PHP error log for developer testing without consuming SMS credits
        error_log("[DEV SMS LOG] To: {$e164Phone} | Code: {$otp} | Message: Your verification code is {$otp}. Valid for 5 minutes.");
        
        return [
            'success'  => true,
            'error'    => null,
            'provider' => 'dev_logger'
        ];
    }
}

