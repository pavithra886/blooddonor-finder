<?php
/**
 * Match Service
 * Coordinates AI scoring, donor compatibility, and match records
 */

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../core/Geo.php';
require_once __DIR__ . '/AiClient.php';

class MatchService {
    private PDO $db;
    private AiClient $aiClient;

    public function __construct() {
        $this->db = Database::getConnection();
        $this->aiClient = new AiClient();
    }

    /**
     * Executes AI donor matching for a specific request.
     */
    public function matchDonorsForRequest(int $requestId, ?float $radiusKm = null): array {
        $stmtReq = $this->db->prepare('SELECT * FROM blood_requests WHERE id = :id LIMIT 1');
        $stmtReq->execute(['id' => $requestId]);
        $req = $stmtReq->fetch();
        if (!$req) {
            return [];
        }

        $searchRadius = $radiusKm ?: (float)$req['alert_radius_km'];
        $hospitalLat = (float)$req['lat'];
        $hospitalLng = (float)$req['lng'];
        $recipGroup = strtoupper(trim($req['blood_group']));

        $box = Geo::boundingBox($hospitalLat, $hospitalLng, $searchRadius);
        $effLat = "COALESCE(NULLIF(d.latitude, 0), NULLIF(u.lat, 0))";
        $effLng = "COALESCE(NULLIF(d.longitude, 0), NULLIF(u.lng, 0))";
        $haversine = Geo::getHaversineSql($hospitalLat, $hospitalLng, $effLat, $effLng);

        // Fetch candidate donors from dedicated donors table
        $sql = "
            SELECT 
                d.user_id as id, d.full_name as name,
                COALESCE(NULLIF(d.phone_number, ''), NULLIF(u.phone, '')) as phone,
                d.blood_group, {$effLat} as lat, {$effLng} as lng,
                COALESCE(NULLIF(CONCAT_WS(', ', NULLIF(d.area, ''), NULLIF(d.city, '')), ''), u.area_name) as area_name,
                DATEDIFF(NOW(), COALESCE(d.last_donation_date, '2025-01-01')) as days_rested,
                {$haversine} as distance_km
            FROM donors d
            INNER JOIN users u ON u.id = d.user_id
            INNER JOIN blood_compatibility c 
                ON c.recipient_group = :recip_group 
                AND c.donor_group = d.blood_group 
                AND c.is_compatible = 1
            WHERE d.availability_status = 'available'
              AND u.`current_role` = 'Donor'
              AND COALESCE(u.is_demo, 0) = 0
              AND u.is_available = 1
              AND d.user_id != :recip_id
              AND {$effLat} BETWEEN :min_lat AND :max_lat
              AND {$effLng} BETWEEN :min_lng AND :max_lng
            HAVING distance_km <= :radius_km
            ORDER BY distance_km ASC
            LIMIT 50
        ";

        $stmtDonors = $this->db->prepare($sql);
        $stmtDonors->execute([
            'recip_group' => $recipGroup,
            'recip_id' => $req['recipient_id'],
            'min_lat' => $box['min_lat'],
            'max_lat' => $box['max_lat'],
            'min_lng' => $box['min_lng'],
            'max_lng' => $box['max_lng'],
            'radius_km' => $searchRadius
        ]);

        $candidateDonors = $stmtDonors->fetchAll();
        if (empty($candidateDonors)) {
            return [];
        }

        // Call AI Client for ranking & probability
        $aiResult = $this->aiClient->scoreDonors($req, $candidateDonors);

        // Save matches to request_donor_matches
        if (!empty($aiResult['matches'])) {
            foreach ($aiResult['matches'] as $m) {
                $donorId = (int)$m['donor_id'];
                $breakdown = $m['breakdown'] ?? [];

                $stmtUpsert = $this->db->prepare('
                    INSERT INTO request_donor_matches (
                        request_id, donor_id, score, blood_score, distance_score, rest_score, 
                        reliability_score, distance_km, reason, status, created_at
                    ) VALUES (
                        :rid, :did, :score, :b_score, :d_score, :r_score,
                        :rel_score, :dist, :reason, "PENDING", NOW()
                    )
                    ON DUPLICATE KEY UPDATE
                        score = VALUES(score),
                        blood_score = VALUES(blood_score),
                        distance_score = VALUES(distance_score),
                        rest_score = VALUES(rest_score),
                        reliability_score = VALUES(reliability_score),
                        distance_km = VALUES(distance_km),
                        reason = VALUES(reason)
                ');
                $stmtUpsert->execute([
                    'rid' => $requestId,
                    'did' => $donorId,
                    'score' => (int)$m['total_score'],
                    'b_score' => (int)($breakdown['blood_group_score'] ?? 40),
                    'd_score' => (int)($breakdown['distance_score'] ?? 30),
                    'r_score' => (int)($breakdown['rest_period_score'] ?? 20),
                    'rel_score' => (int)($breakdown['reliability_bonus'] ?? 10),
                    'dist' => (float)$m['distance_km'],
                    'reason' => $m['reason'] ?? 'AI Matched Donor'
                ]);
            }
        }

        return $aiResult;
    }

    /**
     * Gets detailed breakdown for a specific donor on a request.
     */
    public function getBreakdown(int $requestId, int $donorId): ?array {
        $stmt = $this->db->prepare('
            SELECT m.*, u.full_name as donor_name, u.blood_group as donor_blood_group,
                   r.blood_group as recipient_blood_group, r.hospital_name
            FROM request_donor_matches m
            INNER JOIN users u ON u.id = m.donor_id
            INNER JOIN blood_requests r ON r.id = m.request_id
            WHERE m.request_id = :rid AND m.donor_id = :did
            LIMIT 1
        ');
        $stmt->execute(['rid' => $requestId, 'did' => $donorId]);
        $row = $stmt->fetch();
        if (!$row) {
            return null;
        }

        return [
            'request_id' => (int)$row['request_id'],
            'donor_id' => (int)$row['donor_id'],
            'donor_name' => $row['donor_name'],
            'donor_blood_group' => $row['donor_blood_group'],
            'total_score' => (int)$row['score'],
            'distance_km' => (float)$row['distance_km'],
            'breakdown' => [
                'blood_group_score' => (int)$row['blood_score'],
                'distance_score' => (int)$row['distance_score'],
                'rest_period_score' => (int)$row['rest_score'],
                'reliability_bonus' => (int)$row['reliability_score'],
                'total_score' => (int)$row['score'],
                'reason' => $row['reason']
            ],
            'reason' => $row['reason']
        ];
    }
}

