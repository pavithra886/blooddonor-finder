<?php
/**
 * Twilio SMS Gateway Provider (Global / International E.164)
 */

require_once __DIR__ . '/SmsProviderInterface.php';

class TwilioProvider implements SmsProviderInterface {
    private string $accountSid;
    private string $authToken;
    private string $fromNumber;

    public function __construct() {
        $this->accountSid = getenv('TWILIO_ACCOUNT_SID') ?: '';
        $this->authToken  = getenv('TWILIO_AUTH_TOKEN') ?: '';
        $this->fromNumber = getenv('TWILIO_FROM_NUMBER') ?: '';
    }

    public function sendOtp(string $e164Phone, string $otp): array {
        if (empty($this->accountSid) || empty($this->authToken) || empty($this->fromNumber)) {
            return [
                'success'  => false,
                'error'    => 'Twilio credentials not configured on server (TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN, TWILIO_FROM_NUMBER).',
                'provider' => 'twilio'
            ];
        }

        $message = "Your verification code is {$otp}. Valid for 5 minutes. Don't share it with anyone.";
        $url = "https://api.twilio.com/2010-04-01/Accounts/{$this->accountSid}/Messages.json";

        $postData = http_build_query([
            'To'   => $e164Phone,
            'From' => $this->fromNumber,
            'Body' => $message
        ]);

        $ch = curl_init($url);
        curl_setopt_array($ch, [
            CURLOPT_POST           => true,
            CURLOPT_POSTFIELDS     => $postData,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_USERPWD        => "{$this->accountSid}:{$this->authToken}",
            CURLOPT_TIMEOUT        => 15,
            CURLOPT_SSL_VERIFYPEER => false
        ]);

        $response = curl_exec($ch);
        $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
        $curlError = curl_error($ch);
        curl_close($ch);

        if ($curlError) {
            return [
                'success'  => false,
                'error'    => "Twilio network error: {$curlError}",
                'provider' => 'twilio'
            ];
        }

        $data = json_decode($response, true);
        if ($httpCode >= 200 && $httpCode < 300 && !empty($data['sid'])) {
            return [
                'success'  => true,
                'error'    => null,
                'provider' => 'twilio'
            ];
        }

        $errMsg = $data['message'] ?? 'Unknown Twilio error';
        return [
            'success'  => false,
            'error'    => "Twilio error ($httpCode): {$errMsg}",
            'provider' => 'twilio'
        ];
    }
}

