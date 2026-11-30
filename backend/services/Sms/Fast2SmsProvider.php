<?php
/**
 * Fast2SMS Gateway Provider (India)
 * Supports Quick SMS route without mandatory DLT registration.
 */

require_once __DIR__ . '/SmsProviderInterface.php';

class Fast2SmsProvider implements SmsProviderInterface {
    private string $apiKey;

    public function __construct(?string $apiKey = null) {
        $this->apiKey = $apiKey ?: (getenv('FAST2SMS_API_KEY') ?: '');
    }

    public function sendOtp(string $e164Phone, string $otp): array {
        if (empty($this->apiKey) || $this->apiKey === 'your_fast2sms_api_key_here') {
            return [
                'success'  => false,
                'error'    => 'Fast2SMS API key not configured on server.',
                'provider' => 'fast2sms'
            ];
        }

        // Fast2SMS expects the 10-digit Indian mobile number
        $number10 = substr(preg_replace('/\D/', '', $e164Phone), -10);
        if (strlen($number10) !== 10) {
            return [
                'success'  => false,
                'error'    => "Fast2SMS requires a valid 10-digit Indian mobile number, got {$e164Phone}",
                'provider' => 'fast2sms'
            ];
        }

        // Try route: "otp" first (Fast2SMS official instant OTP delivery route)
        $otpPayload = json_encode([
            'route'            => 'otp',
            'variables_values' => $otp,
            'numbers'          => $number10,
        ], JSON_UNESCAPED_SLASHES);

        $res = $this->executeCurl($otpPayload);
        if ($res['success']) {
            return $res;
        }

        // Fallback to route: "q" (Quick custom SMS route)
        $qPayload = json_encode([
            'route'    => 'q',
            'message'  => "Your verification code is {$otp}. Valid for 5 minutes. Don't share it with anyone.",
            'language' => 'english',
            'flash'    => 0,
            'numbers'  => $number10,
        ], JSON_UNESCAPED_SLASHES);

        return $this->executeCurl($qPayload);
    }

    private function executeCurl(string $postData): array {
        $ch = curl_init('https://www.fast2sms.com/dev/bulkV2');
        curl_setopt_array($ch, [
            CURLOPT_POST           => true,
            CURLOPT_POSTFIELDS     => $postData,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_HTTPHEADER     => [
                "authorization: {$this->apiKey}",
                'Content-Type: application/json',
                'Accept: application/json'
            ],
            CURLOPT_TIMEOUT        => 15,
            CURLOPT_SSL_VERIFYPEER => false // For local XAMPP environments
        ]);

        $response = curl_exec($ch);
        $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
        $curlError = curl_error($ch);
        curl_close($ch);

        if ($curlError) {
            return [
                'success'  => false,
                'error'    => "SMS network error: {$curlError}",
                'provider' => 'fast2sms'
            ];
        }

        $data = json_decode($response, true);
        if ($httpCode >= 200 && $httpCode < 300 && !empty($data['return']) && $data['return'] === true) {
            return [
                'success'  => true,
                'error'    => null,
                'provider' => 'fast2sms'
            ];
        }

        $errMsg = 'Failed to deliver SMS via Fast2SMS.';
        if (!empty($data['message'])) {
            $errMsg = is_array($data['message']) ? implode(', ', $data['message']) : (string)$data['message'];
        }

        return [
            'success'  => false,
            'error'    => "Fast2SMS error ($httpCode): {$errMsg}",
            'provider' => 'fast2sms'
        ];
    }
}

