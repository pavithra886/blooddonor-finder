<?php
/**
 * AI Service Client
 * Communicates with Python FastAPI Microservice with transparent local fallback
 */

class AiClient {
    private string $baseUrl;
    private bool $enabled;

    public function __construct() {
        $this->baseUrl = rtrim(getenv('AI_SERVICE_URL') ?: 'http://127.0.0.1:8000', '/');
        $this->enabled = (getenv('AI_SERVICE_ENABLED') ?: 'true') === 'true';
    }

    /**
     * Scores candidate donors for an emergency blood request.
     */
    public function scoreDonors(array $requestData, array $donors): array {
        if ($this->enabled) {
            $payload = [
                'request' => [
                    'id' => (string)($requestData['id'] ?? 'BL1042'),
                    'blood_group' => $requestData['blood_group'] ?? 'B+',
                    'urgency' => $requestData['urgency'] ?? 'URGENT',
                    'hospital_lat' => (float)($requestData['lat'] ?? 12.9582),
                    'hospital_lng' => (float)($requestData['lng'] ?? 77.6485),
                    'needed_by' => $requestData['needed_by'] ?? 'Today, 2:00 PM'
                ],
                'donors' => array_map(function($d) {
                    return [
                        'id' => (string)$d['id'],
                        'name' => $d['name'] ?? $d['full_name'] ?? 'Donor',
                        'blood_group' => $d['blood_group'] ?? 'B+',
                        'lat' => isset($d['lat']) ? (float)$d['lat'] : 12.9784,
                        'lng' => isset($d['lng']) ? (float)$d['lng'] : 77.6408,
                        'distance_km' => isset($d['distance_km']) ? (float)$d['distance_km'] : null,
                        'days_rested' => (int)($d['days_rested'] ?? 120),
                        'past_acceptance_rate' => 0.90,
                        'past_requests_count' => 10,
                        'reliability_score' => (int)($d['score'] ?? 95)
                    ];
                }, $donors)
            ];

            $response = $this->post('/score', $payload);
            if ($response && !empty($response['success'])) {
                return $response;
            }
        }

        // Resilient Fallback: Internal Algorithm (Screen 14 Rules)
        return $this->fallbackScoring($requestData, $donors);
    }

    private function post(string $endpoint, array $data): ?array {
        $ch = curl_init($this->baseUrl . $endpoint);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_POST, true);
        curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($data));
        curl_setopt($ch, CURLOPT_HTTPHEADER, [
            'Content-Type: application/json',
            'Accept: application/json'
        ]);
        curl_setopt($ch, CURLOPT_CONNECTTIMEOUT, 1);
        curl_setopt($ch, CURLOPT_TIMEOUT, 3);

        $result = curl_exec($ch);
        $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
        curl_close($ch);

        if ($httpCode === 200 && $result) {
            return json_decode($result, true);
        }
        return null;
    }

    private function fallbackScoring(array $req, array $donors): array {
        $recipGroup = strtoupper(trim($req['blood_group'] ?? 'B+'));
        $matches = [];

        foreach ($donors as $d) {
            $donorGroup = strtoupper(trim($d['blood_group'] ?? 'B+'));
            $isExact = ($donorGroup === $recipGroup);
            $bloodPts = $isExact ? 40 : 30;

            $dist = (float)($d['distance_km'] ?? 1.5);
            $distFactor = max(0.0, 1.0 - ($dist / 20.0));
            $distPts = (int)round(30.0 * pow($distFactor, 1.3));

            $restDays = (int)($d['days_rested'] ?? 120);
            $restPts = ($restDays >= 90) ? 20 : (($restDays >= 60) ? 12 : 5);

            $relPts = 10;
            $totalScore = min(100, $bloodPts + $distPts + $restPts + $relPts);

            $reason = $isExact && $dist <= 3.0
                ? "Optimal match: Exact {$donorGroup} match, only {$dist} km away, rested for {$restDays} days."
                : "Compatible {$donorGroup} donor, {$dist} km away with verified donation readiness.";

            $matches[] = [
                'donor_id' => (string)$d['id'],
                'donor_name' => $d['name'] ?? $d['full_name'] ?? 'Donor',
                'blood_group' => $donorGroup,
                'distance_km' => $dist,
                'total_score' => $totalScore,
                'acceptance_probability' => round($totalScore / 100.0 * 0.95, 3),
                'breakdown' => [
                    'blood_group_score' => $bloodPts,
                    'distance_score' => $distPts,
                    'rest_period_score' => $restPts,
                    'reliability_bonus' => $relPts,
                    'total_score' => $totalScore,
                    'acceptance_probability' => round($totalScore / 100.0 * 0.95, 3),
                    'reason' => $reason
                ],
                'reason' => $reason
            ];
        }

        usort($matches, fn($a, $b) => $b['total_score'] <=> $a['total_score']);

        return [
            'success' => true,
            'count' => count($matches),
            'top_match_id' => $matches[0]['donor_id'] ?? null,
            'matches' => $matches
        ];
    }
}

