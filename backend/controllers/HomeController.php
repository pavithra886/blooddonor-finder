<?php
/**
 * Home Controller
 * Blood Donor Finder (Screen 09)
 */

require_once __DIR__ . '/../models/User.php';
require_once __DIR__ . '/../models/BloodRequest.php';
require_once __DIR__ . '/../models/BloodBank.php';
require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';
require_once __DIR__ . '/../core/Geo.php';

class HomeController {
    private PDO $db;
    private BloodRequestModel $requestModel;

    public function __construct() {
        $this->db = Database::getConnection();
        $this->requestModel = new BloodRequestModel();
    }

    /**
     * GET /home (Screen 09)
     */
    public function index(): void {
        $auth = AuthMiddleware::optional();
        $userId = $auth ? (int)$auth['id'] : 1;

        $userName = $auth['full_name'] ?? 'User';
        $userArea = $auth['area_name'] ?? 'Chennai, Tamil Nadu';
        $userBloodGroup = $auth['blood_group'] ?? 'O+';
        $hasUserCoords = ($auth && !empty($auth['lat']) && !empty($auth['lng']) && (float)$auth['lat'] != 0.0 && (float)$auth['lng'] != 0.0);
        $userLat = $hasUserCoords ? (float)$auth['lat'] : null;
        $userLng = $hasUserCoords ? (float)$auth['lng'] : null;

        // Fetch top nearby donor from dedicated donors table
        $effLat = "COALESCE(NULLIF(d.latitude, 0), NULLIF(u.lat, 0))";
        $effLng = "COALESCE(NULLIF(d.longitude, 0), NULLIF(u.lng, 0))";
        $haversine = $hasUserCoords
            ? Geo::getHaversineSql($userLat, $userLng, $effLat, $effLng)
            : "NULL";
        $stmtDonor = $this->db->prepare("
            SELECT d.user_id as id, d.full_name as name, d.blood_group as bloodGroup,
                   COALESCE(NULLIF(d.age, 0), NULLIF(u.age, 0), 0) as age,
                   COALESCE(NULLIF(CONCAT_WS(', ', NULLIF(d.area, ''), NULLIF(d.city, '')), ''), u.area_name) as location,
                   COALESCE(NULLIF(d.phone_number, ''), NULLIF(u.phone, '')) as phone,
                   u.show_phone, d.last_donation_date,
                   {$effLat} as lat, {$effLng} as lng,
                   " . ($hasUserCoords ? "CASE WHEN {$effLat} IS NOT NULL AND {$effLng} IS NOT NULL THEN {$haversine} ELSE NULL END" : "NULL") . " as distanceKm,
                   DATEDIFF(NOW(), COALESCE(d.last_donation_date, '2025-01-01')) as daysRested
            FROM donors d
            INNER JOIN users u ON u.id = d.user_id
            WHERE d.availability_status = 'available'
              AND u.`current_role` = 'Donor'
              AND COALESCE(u.is_demo, 0) = 0
              AND COALESCE(u.email, '') NOT LIKE '%@example.com'
              AND u.is_available = 1
              AND d.user_id != :uid
            ORDER BY (distanceKm IS NULL) ASC, distanceKm ASC
            LIMIT 1
        ");
        $stmtDonor->execute(['uid' => $userId]);
        $donorRow = $stmtDonor->fetch();

        if ($donorRow) {
            $parts = preg_split('/\s+/', trim((string)$donorRow['name']));
            $initials = strtoupper(substr($parts[0] ?? 'D', 0, 1) . (isset($parts[1]) ? substr($parts[1], 0, 1) : ''));
            $showPhone = !empty($donorRow['show_phone']);
            $phone = ($showPhone && !empty($donorRow['phone'])) ? $donorRow['phone'] : '';
            $topDonor = [
                'id' => 'd' . $donorRow['id'],
                'name' => $donorRow['name'],
                'initials' => $initials,
                'age' => (int)$donorRow['age'],
                'location' => $donorRow['location'] ?: 'Location unavailable',
                'distanceKm' => $donorRow['distanceKm'] !== null ? (float)$donorRow['distanceKm'] : 0.0,
                'hasDistance' => $donorRow['distanceKm'] !== null,
                'bloodGroup' => $donorRow['bloodGroup'],
                'score' => 98,
                'lastDonation' => !empty($donorRow['last_donation_date']) ? date('d M Y', strtotime($donorRow['last_donation_date'])) : 'No completed donation recorded',
                'phone' => $phone,
                'canContact' => ($showPhone && !empty($phone)),
                'bio' => 'Registered available blood donor.',
                'isAvailable' => true,
                'daysRested' => max(0, (int)$donorRow['daysRested']),
                'lat' => $donorRow['lat'] !== null ? (float)$donorRow['lat'] : null,
                'lng' => $donorRow['lng'] !== null ? (float)$donorRow['lng'] : null
            ];
        } else {
            $topDonor = null;
        }

        // Fetch active request
        $activeRequest = $this->requestModel->findActiveRequestForUser($userId);

        Response::success('Home feed data', [
            'userName' => $userName,
            'userArea' => $userArea,
            'userBloodGroup' => $userBloodGroup,
            'topDonor' => $topDonor,
            'activeRequest' => $activeRequest
        ]);
    }
}

