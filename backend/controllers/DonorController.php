<?php
/**
 * Donor Controller
 * Blood Donor Finder
 */

require_once __DIR__ . '/../models/User.php';
require_once __DIR__ . '/../models/DonorSetting.php';
require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/Validator.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';
require_once __DIR__ . '/../core/Geo.php';

class DonorController {
    private PDO $db;
    private DonorSetting $settingModel;

    public function __construct() {
        $this->db = Database::getConnection();
        $this->settingModel = new DonorSetting();
    }

    /**
     * GET /donors/find?blood_group=O%2B
     */
    public function find(): void {
        $this->search();
    }

    /**
     * GET /donors/search?blood_group=&radius_km=&include_compatible=&sort=best|nearest
     * (Screens 10 & 11)
     */
    public function search(): void {
        $auth = AuthMiddleware::authenticate();
        $currentUserId = (int)($auth['id'] ?? 0);
        if ($currentUserId <= 0) {
            Response::unauthorized('Authenticated user required.');
        }

        $bloodGroup = strtoupper(trim($_GET['blood_group'] ?? 'B+'));
        $validGroups = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];
        if (!in_array($bloodGroup, $validGroups, true)) {
            Response::error('Invalid blood group. Expected one of: ' . implode(', ', $validGroups), 422);
        }

        $radiusKm = isset($_GET['radius_km']) ? max(1.0, min(500.0, floatval($_GET['radius_km']))) : 25.0;
        $includeCompat = isset($_GET['include_compatible']) ? filter_var($_GET['include_compatible'], FILTER_VALIDATE_BOOLEAN) : true;
        $sort = strtolower(trim($_GET['sort'] ?? 'best')); // 'best' or 'nearest'

        // Center search around specified coordinates (Hospital/Recipient GPS) or authenticated user's saved GPS.
        // Never invent a hardcoded default city coordinate if neither is available.
        $qLat = (isset($_GET['lat']) && is_numeric($_GET['lat']) && (float)$_GET['lat'] != 0.0) ? (float)$_GET['lat'] : null;
        $qLng = (isset($_GET['lng']) && is_numeric($_GET['lng']) && (float)$_GET['lng'] != 0.0) ? (float)$_GET['lng'] : null;
        $uLat = (!empty($auth['lat']) && (float)$auth['lat'] != 0.0) ? (float)$auth['lat'] : null;
        $uLng = (!empty($auth['lng']) && (float)$auth['lng'] != 0.0) ? (float)$auth['lng'] : null;

        $centerLat = ($qLat !== null && $qLng !== null) ? $qLat : (($uLat !== null && $uLng !== null) ? $uLat : null);
        $centerLng = ($qLat !== null && $qLng !== null) ? $qLng : (($uLat !== null && $uLng !== null) ? $uLng : null);
        $hasCenter = ($centerLat !== null && $centerLng !== null);

        $isNearest = ($sort === 'nearest');
        if ($isNearest && !$hasCenter) {
            Response::success('Recipient GPS coordinates required for nearest donor ranking', [
                'count' => 0,
                'blood_group' => $bloodGroup,
                'donors' => []
            ]);
        }

        $effLatExpr = "COALESCE(NULLIF(d.latitude, 0), NULLIF(u.lat, 0))";
        $effLngExpr = "COALESCE(NULLIF(d.longitude, 0), NULLIF(u.lng, 0))";
        $haversine = $hasCenter
            ? Geo::getHaversineSql($centerLat, $centerLng, $effLatExpr, $effLngExpr)
            : "NULL";

        $compatJoin = $includeCompat
            ? "INNER JOIN blood_compatibility c ON c.recipient_group = :bg AND c.donor_group = d.blood_group AND c.is_compatible = 1"
            : "WHERE d.blood_group = :bg";

        $exactExpr = "(d.blood_group = :exact_bg)";
        $scoreExpr = $includeCompat
            ? "CASE WHEN d.blood_group = :score_bg THEN 100 ELSE COALESCE(c.compatibility_score, 85) END"
            : "100";

        $coordFilter = $isNearest
            ? " AND {$effLatExpr} IS NOT NULL AND {$effLngExpr} IS NOT NULL"
            : "";
        $havingClause = $hasCenter
            ? ($isNearest
                ? "HAVING distanceKm IS NOT NULL AND distanceKm <= :radius_km"
                : "HAVING (distanceKm IS NULL OR distanceKm <= :radius_km)")
            : "";

        $sql = "
            SELECT
                d.donor_id,
                u.id as user_id,
                COALESCE(NULLIF(u.full_name, ''), d.full_name) as name,
                COALESCE(NULLIF(u.blood_group, ''), d.blood_group) as bloodGroup,
                CASE
                    WHEN COALESCE(u.date_of_birth, d.date_of_birth) IS NOT NULL
                    THEN TIMESTAMPDIFF(YEAR, COALESCE(u.date_of_birth, d.date_of_birth), CURDATE())
                    ELSE COALESCE(NULLIF(u.age, 0), NULLIF(d.age, 0), 0)
                END as age,
                COALESCE(NULLIF(u.area_name, ''), NULLIF(CONCAT_WS(', ', NULLIF(d.area, ''), NULLIF(d.city, '')), '')) as location,
                d.area,
                d.city,
                COALESCE(NULLIF(u.phone, ''), NULLIF(d.phone_number, '')) as phone_number,
                u.show_phone,
                {$effLatExpr} as lat,
                {$effLngExpr} as lng,
                d.last_donation_date,
                d.availability_status,
                u.location_accuracy,
                u.location_updated_at,
                TIMESTAMPDIFF(SECOND, u.location_updated_at, NOW()) as location_age_seconds,
                DATEDIFF(NOW(), COALESCE(d.last_donation_date, '2025-01-01')) as days_rested,
                " . ($hasCenter ? "CASE WHEN {$effLatExpr} IS NOT NULL AND {$effLngExpr} IS NOT NULL THEN {$haversine} ELSE NULL END" : "NULL") . " as distanceKm,
                {$exactExpr} as is_exact_match,
                {$scoreExpr} as score
            FROM donors d
            INNER JOIN users u ON u.id = d.user_id
            {$compatJoin}
            " . ($includeCompat ? "WHERE" : "AND") . "
              d.availability_status = 'available'
              AND u.is_available = 1
              AND u.`current_role` = 'Donor'
              AND COALESCE(u.is_demo, 0) = 0
              AND COALESCE(u.email, '') NOT LIKE '%@example.com'
              AND d.blood_group IN ('A+','A-','B+','B-','AB+','AB-','O+','O-')
              AND d.user_id != :cur_uid
              {$coordFilter}
            GROUP BY u.id
            {$havingClause}
        ";

        if ($sort === 'nearest') {
            $sql .= " ORDER BY (distanceKm IS NULL) ASC, distanceKm ASC, is_exact_match DESC";
        } else {
            $sql .= " ORDER BY is_exact_match DESC, score DESC, (distanceKm IS NULL) ASC, distanceKm ASC";
        }

        $sql .= " LIMIT 50";

        $params = [
            'bg' => $bloodGroup,
            'exact_bg' => $bloodGroup,
            'cur_uid' => $currentUserId
        ];
        if ($hasCenter) {
            $params['radius_km'] = $radiusKm;
        }
        if ($includeCompat) {
            $params['score_bg'] = $bloodGroup;
        }

        $stmt = $this->db->prepare($sql);
        $stmt->execute($params);

        $rows = $stmt->fetchAll();

        $seenUserIds = [];
        $uniqueRows = [];
        foreach ($rows as $row) {
            $uid = (int)($row['user_id'] ?? 0);
            if ($uid > 0 && isset($seenUserIds[$uid])) {
                continue;
            }
            $seenUserIds[$uid] = true;
            $uniqueRows[] = $row;
        }

        $formatted = array_map(function($r) {
            $parts = preg_split('/\s+/', trim((string)$r['name']));
            $initials = strtoupper(substr($parts[0] ?? 'D', 0, 1) . (isset($parts[1]) ? substr($parts[1], 0, 1) : ''));
            $days = max(0, (int)$r['days_rested']);
            $isExact = ((int)$r['is_exact_match']) === 1;
            $showPhone = ((int)($r['show_phone'] ?? 0)) === 1;
            $phone = ($showPhone && !empty($r['phone_number'])) ? $r['phone_number'] : '';
            $dist = $r['distanceKm'] !== null ? round((float)$r['distanceKm'], 2) : 0.0;

            return [
                'id' => 'd' . $r['user_id'],
                'donor_id' => (int)$r['donor_id'],
                'user_id' => (int)$r['user_id'],
                'numericId' => (int)$r['user_id'],
                'name' => $r['name'],
                'donor_name' => $r['name'],
                'initials' => $initials,
                'age' => (int)$r['age'],
                'location' => $r['location'] ?: 'Location unavailable',
                'area' => $r['area'] ?? '',
                'city' => $r['city'] ?? '',
                'distanceKm' => $dist,
                'distance_km' => $r['distanceKm'] !== null ? $dist : null,
                'hasDistance' => $r['distanceKm'] !== null,
                'locationUpdatedAt' => $r['location_updated_at'] ?? null,
                'location_updated_at' => $r['location_updated_at'] ?? null,
                'last_location_update' => $r['location_updated_at'] ?? null,
                'accuracy' => $r['location_accuracy'] !== null ? (float)$r['location_accuracy'] : null,
                'isLocationStale' => ($r['location_age_seconds'] === null || (int)$r['location_age_seconds'] > 3600),
                'isLive' => ($r['location_age_seconds'] !== null && (int)$r['location_age_seconds'] <= 300),
                'bloodGroup' => $r['bloodGroup'],
                'blood_group' => $r['bloodGroup'],
                'isExactMatch' => $isExact,
                'matchType' => $isExact ? 'Exact Match' : 'Compatible Match',
                'score' => (int)$r['score'],
                'lastDonation' => !empty($r['last_donation_date']) ? date('d M Y', strtotime($r['last_donation_date'])) : 'No completed donation recorded',
                'phone' => $phone,
                'phone_number' => $phone,
                'canContact' => ($showPhone && !empty($phone)),
                'bio' => 'Registered available blood donor.',
                'isAvailable' => true,
                'availability' => $r['availability_status'],
                'availability_status' => $r['availability_status'],
                'daysRested' => $days,
                'lat' => $r['lat'] !== null ? (float)$r['lat'] : null,
                'lng' => $r['lng'] !== null ? (float)$r['lng'] : null,
                'latitude' => $r['lat'] !== null ? (float)$r['lat'] : null,
                'longitude' => $r['lng'] !== null ? (float)$r['lng'] : null
            ];
        }, $uniqueRows);

        Response::success('Donors retrieved successfully', [
            'count' => count($formatted),
            'blood_group' => $bloodGroup,
            'donors' => $formatted
        ]);
    }

    /**
     * GET /donors/nearby (Screen 25: Map pins)
     */
    public function getNearbyPins(): void {
        $auth = AuthMiddleware::authenticate();
        $currentUserId = (int)($auth['id'] ?? 0);
        if ($currentUserId <= 0) {
            Response::unauthorized('Authenticated user required.');
        }

        $lat = floatval($_GET['lat'] ?? 13.0827);
        $lng = floatval($_GET['lng'] ?? 80.2707);
        $radius = floatval($_GET['radius'] ?? 10.0);

        $box = Geo::boundingBox($lat, $lng, $radius);
        $effLat = "COALESCE(NULLIF(d.latitude, 0), NULLIF(u.lat, 0))";
        $effLng = "COALESCE(NULLIF(d.longitude, 0), NULLIF(u.lng, 0))";
        $haversine = Geo::getHaversineSql($lat, $lng, $effLat, $effLng);

        $stmt = $this->db->prepare("
            SELECT d.user_id as id, d.full_name, d.blood_group, {$effLat} as lat, {$effLng} as lng, {$haversine} as distance_km
            FROM donors d
            INNER JOIN users u ON u.id = d.user_id
            WHERE d.availability_status = 'available'
              AND u.`current_role` = 'Donor'
              AND COALESCE(u.is_demo, 0) = 0
              AND COALESCE(u.email, '') NOT LIKE '%@example.com'
              AND u.is_available = 1
              AND d.user_id != :cur_uid
              AND {$effLat} BETWEEN :min_lat AND :max_lat
              AND {$effLng} BETWEEN :min_lng AND :max_lng
            HAVING distance_km <= :radius
            LIMIT 50
        ");

        $stmt->execute([
            'cur_uid' => $currentUserId,
            'min_lat' => $box['min_lat'],
            'max_lat' => $box['max_lat'],
            'min_lng' => $box['min_lng'],
            'max_lng' => $box['max_lng'],
            'radius' => $radius
        ]);

        Response::success('Nearby donor pins', $stmt->fetchAll());
    }

    /**
     * GET /donors/{id} (Screen 26: Full public donor profile)
     */
    public function getDonorProfile(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $idParam = preg_replace('/[^0-9]/', '', $params['id'] ?? '');
        if (empty($idParam)) {
            Response::notFound('Donor not found');
        }

        $stmt = $this->db->prepare('
            SELECT d.donor_id, d.user_id as id, d.full_name as name, d.blood_group as bloodGroup,
                   CASE
                       WHEN COALESCE(d.date_of_birth, u.date_of_birth) IS NOT NULL
                       THEN TIMESTAMPDIFF(YEAR, COALESCE(d.date_of_birth, u.date_of_birth), CURDATE())
                       ELSE COALESCE(NULLIF(d.age, 0), NULLIF(u.age, 0), 0)
                   END as age,
                   COALESCE(NULLIF(CONCAT_WS(", ", NULLIF(d.area, ""), NULLIF(d.city, "")), ""), u.area_name) as location,
                   COALESCE(NULLIF(d.phone_number, ""), NULLIF(u.phone, "")) as phone,
                   u.show_phone, d.last_donation_date, d.availability_status, u.is_available,
                   COALESCE(NULLIF(d.latitude, 0), NULLIF(u.lat, 0)) as lat,
                   COALESCE(NULLIF(d.longitude, 0), NULLIF(u.lng, 0)) as lng,
                   DATEDIFF(NOW(), COALESCE(d.last_donation_date, "2025-01-01")) as days_rested
            FROM donors d
            INNER JOIN users u ON u.id = d.user_id
            WHERE d.user_id = :id
              AND u.`current_role` = "Donor"
              AND COALESCE(u.is_demo, 0) = 0
            LIMIT 1
        ');
        $stmt->execute(['id' => (int)$idParam]);
        $r = $stmt->fetch();
        if (!$r) {
            Response::notFound('Donor not found');
        }

        $parts = preg_split('/\s+/', trim((string)$r['name']));
        $initials = strtoupper(substr($parts[0] ?? 'D', 0, 1) . (isset($parts[1]) ? substr($parts[1], 0, 1) : ''));

        $authLat = (!empty($auth['lat']) && (float)$auth['lat'] != 0.0) ? (float)$auth['lat'] : null;
        $authLng = (!empty($auth['lng']) && (float)$auth['lng'] != 0.0) ? (float)$auth['lng'] : null;
        $dLat = (!empty($r['lat']) && (float)$r['lat'] != 0.0) ? (float)$r['lat'] : null;
        $dLng = (!empty($r['lng']) && (float)$r['lng'] != 0.0) ? (float)$r['lng'] : null;
        $hasDistance = ($authLat !== null && $authLng !== null && $dLat !== null && $dLng !== null);
        $distanceKm = $hasDistance ? Geo::distance($authLat, $authLng, $dLat, $dLng) : 0.0;

        $showPhone = !empty($r['show_phone']);
        $phone = ($showPhone && !empty($r['phone'])) ? $r['phone'] : '';

        require_once __DIR__ . '/../models/Donation.php';
        require_once __DIR__ . '/../models/Feedback.php';
        $donationModel = new Donation();
        $feedbackModel = new Feedback();
        $donationStats = $donationModel->getDetailedStatsForUser((int)$r['id']);
        $feedbackStats = $feedbackModel->getStatsForDonor((int)$r['id']);

        Response::success('Donor profile', [
            'id' => 'd' . $r['id'],
            'donor_id' => (int)$r['donor_id'],
            'user_id' => (int)$r['id'],
            'numericId' => (int)$r['id'],
            'name' => $r['name'],
            'initials' => $initials,
            'age' => (int)$r['age'],
            'location' => $r['location'] ?: 'Location unavailable',
            'distanceKm' => $distanceKm,
            'hasDistance' => $hasDistance,
            'bloodGroup' => $r['bloodGroup'],
            'score' => 95,
            'lastDonation' => $donationStats['lastDonation'] ?: 'No previous donation recorded',
            'firstDonation' => $donationStats['firstDonation'],
            'timeSinceLastDonation' => $donationStats['timeSinceLastDonation'],
            'totalDonations' => $donationStats['totalDonations'],
            'donorStatus' => $donationStats['donorStatus'],
            'donationHistory' => $donationStats['history'],
            'feedbackStats' => $feedbackStats,
            'phone' => $phone,
            'canContact' => ($showPhone && !empty($phone)),
            'bio' => 'Registered blood donor.',
            'isAvailable' => ($r['availability_status'] === 'available' && (int)$r['is_available'] === 1),
            'daysRested' => max(0, (int)$r['days_rested']),
            'lat' => $dLat,
            'lng' => $dLng
        ]);
    }

    /**
     * GET /donors/{id}/contact (Screen 16: Contact Donor Sheet, respects show_phone)
     */
    public function getContactInfo(array $params): void {
        AuthMiddleware::authenticate();
        $idParam = preg_replace('/[^0-9]/', '', $params['id'] ?? '');
        $stmt = $this->db->prepare('
            SELECT d.user_id as id, d.full_name,
                   COALESCE(NULLIF(d.phone_number, ""), NULLIF(u.phone, "")) as phone,
                   u.show_phone, d.blood_group
            FROM donors d
            INNER JOIN users u ON u.id = d.user_id
            WHERE d.user_id = :id AND u.`current_role` = "Donor"
            LIMIT 1
        ');
        $stmt->execute(['id' => (int)$idParam]);
        $donor = $stmt->fetch();

        if (!$donor) {
            Response::notFound('Donor not found');
        }

        Response::success('Contact details', [
            'donorId' => 'd' . $donor['id'],
            'name' => $donor['full_name'],
            'bloodGroup' => $donor['blood_group'],
            'canCall' => (bool)$donor['show_phone'],
            'phone' => (bool)$donor['show_phone'] ? $donor['phone'] : null,
            'inAppMessageAllowed' => true
        ]);
    }

    /**
     * GET /me/alert-settings (Screen 19)
     */
    public function getAlertSettings(): void {
        $auth = AuthMiddleware::authenticate();
        $settings = $this->settingModel->findByUserId((int)$auth['id']);
        Response::success('Donor alert settings', $settings);
    }

    /**
     * PUT /me/alert-settings (Screen 19)
     */
    public function updateAlertSettings(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();

        $this->settingModel->saveSettings((int)$auth['id'], $body);
        $updated = $this->settingModel->findByUserId((int)$auth['id']);
        Response::success('Preferences saved successfully', $updated);
    }
}

