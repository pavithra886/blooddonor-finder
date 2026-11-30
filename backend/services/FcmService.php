<?php
/**
 * Firebase Cloud Messaging (FCM) Service
 * Blood Donor Finder
 */

class FcmService {
    private ?string $serverKey;

    public function __construct() {
        $this->serverKey = getenv('FCM_SERVER_KEY') ?: null;
    }

    /**
     * Sends push notification to a device token.
     */
    public function sendToDevice(string $deviceToken, string $title, string $body, array $data = []): bool {
        if (empty($deviceToken) || empty($this->serverKey)) {
            // Log locally for debugging
            error_log("[FCM Mock] Push to token {$deviceToken}: '{$title}' - '{$body}'");
            return true;
        }

        $payload = [
            'to' => $deviceToken,
            'notification' => [
                'title' => $title,
                'body' => $body,
                'sound' => 'default',
                'priority' => 'high'
            ],
            'data' => $data
        ];

        $ch = curl_init('https://fcm.googleapis.com/fcm/send');
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_POST, true);
        curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($payload));
        curl_setopt($ch, CURLOPT_HTTPHEADER, [
            'Authorization: key=' . $this->serverKey,
            'Content-Type: application/json'
        ]);
        curl_setopt($ch, CURLOPT_TIMEOUT, 5);

        $result = curl_exec($ch);
        $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
        curl_close($ch);

        return ($httpCode === 200);
    }
}

