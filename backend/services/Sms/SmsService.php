<?php
/**
 * SMS Service Coordinator & Factory
 */

require_once __DIR__ . '/SmsProviderInterface.php';
require_once __DIR__ . '/Fast2SmsProvider.php';
require_once __DIR__ . '/TwilioProvider.php';
require_once __DIR__ . '/DevSmsProvider.php';

class SmsService {
    private SmsProviderInterface $provider;

    public function __construct(?SmsProviderInterface $provider = null) {
        if ($provider !== null) {
            $this->provider = $provider;
            return;
        }

        $isDevMode = filter_var(getenv('SMS_DEV_MODE') ?: 'false', FILTER_VALIDATE_BOOLEAN);
        $configuredProvider = strtolower(getenv('SMS_PROVIDER') ?: 'fast2sms');

        if ($isDevMode || $configuredProvider === 'dev') {
            $this->provider = new DevSmsProvider();
        } elseif ($configuredProvider === 'twilio') {
            $this->provider = new TwilioProvider();
        } else {
            // Default to Fast2SMS
            $fast2smsKey = getenv('FAST2SMS_API_KEY') ?: '';
            if (empty($fast2smsKey) || $fast2smsKey === 'your_fast2sms_api_key_here') {
                // If in development and key is not set, fall back to Dev provider safely
                if (getenv('APP_ENV') === 'development') {
                    $this->provider = new DevSmsProvider();
                } else {
                    $this->provider = new Fast2SmsProvider();
                }
            } else {
                $this->provider = new Fast2SmsProvider($fast2smsKey);
            }
        }
    }

    /**
     * Send OTP via configured provider.
     */
    public function sendOtp(string $e164Phone, string $otp): array {
        return $this->provider->sendOtp($e164Phone, $otp);
    }
}

