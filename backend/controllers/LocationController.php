<?php
/**
 * Location & Geofencing Controller
 * Blood Donor Finder
 */

require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/Validator.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';
require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../core/Geo.php';

class LocationController {

    /**
     * POST /location/update
     */
    public function update(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();

        $lat = floatval($body['latitude'] ?? $body['lat'] ?? 0.0);
        $lng = floatval($body['longitude'] ?? $body['lng'] ?? 0.0);
        $acc = isset($body['accuracy']) ? floatval($body['accuracy']) : null;
        $avail = isset($body['is_available']) ? (int)$body['is_available'] : 1;

        if (($lat == 0.0 && $lng == 0.0) || $lat < -90.0 || $lat > 90.0 || $lng < -180.0 || $lng > 180.0) {
            Response::error('Invalid GPS coordinates', 422);
        }
        if ($acc !== null && $acc > 5000.0) {
            Response::error('GPS accuracy is too low (> 5000 m)', 422);
        }

        $db = Database::getConnection();
        $stmt = $db->prepare('
            UPDATE users SET 
                lat = :lat,
                lng = :lng,
                location_accuracy = :acc,
                is_available = :avail,
                is_online = 1,
                location_updated_at = NOW()
            WHERE id = :uid AND is_location_sharing_enabled = 1
        ');
        $stmt->execute([
            'lat' => $lat,
            'lng' => $lng,
            'acc' => $acc,
            'avail' => $avail,
            'uid' => (int)$auth['id']
        ]);

        if ($stmt->rowCount() > 0) {
            $stmtLog = $db->prepare('
                INSERT INTO location_logs (user_id, lat, lng, accuracy, recorded_at)
                VALUES (:uid, :lat, :lng, :acc, NOW())
            ');
            $stmtLog->execute([
                'uid' => (int)$auth['id'],
                'lat' => $lat,
                'lng' => $lng,
                'acc' => $acc
            ]);
            require_once __DIR__ . '/../models/Donor.php';
            (new Donor())->syncFromUserId((int)$auth['id']);
        }

        Response::success('Donor location updated successfully');
    }

    /**
     * POST /location/sharing
     */
    public function toggleSharing(): void {
        $auth = AuthMiddleware::authenticate();
        $body = Validator::getJsonBody();
        $enabled = isset($body['enabled']) ? (int)$body['enabled'] : 1;

        $db = Database::getConnection();
        $stmt = $db->prepare('UPDATE users SET is_location_sharing_enabled = :en WHERE id = :uid');
        $stmt->execute(['en' => $enabled, 'uid' => (int)$auth['id']]);

        Response::success('Location sharing preference updated', ['enabled' => (bool)$enabled]);
    }

    /**
     * GET /location/status
     */
    public function getStatus(): void {
        $auth = AuthMiddleware::authenticate();
        $db = Database::getConnection();
        $stmt = $db->prepare('
            SELECT id, full_name, is_location_sharing_enabled, is_online, is_available,
                   location_updated_at, lat, lng, area_name
            FROM users WHERE id = :uid
        ');
        $stmt->execute(['uid' => (int)$auth['id']]);
        $row = $stmt->fetch();

        if (!$row) Response::notFound('User not found');

        Response::success('Location sharing status', [
            'userId' => (int)$row['id'],
            'isLocationSharingEnabled' => (bool)($row['is_location_sharing_enabled'] ?? 1),
            'isOnline' => (bool)($row['is_online'] ?? 1),
            'isAvailable' => (bool)($row['is_available'] ?? 1),
            'lastUpdated' => $row['location_updated_at'],
            'areaName' => $row['area_name']
        ]);
    }

    /**
     * POST /location/stop
     */
    public function stopSharing(): void {
        $auth = AuthMiddleware::authenticate();
        $db = Database::getConnection();
        $stmt = $db->prepare('UPDATE users SET is_online = 0 WHERE id = :uid');
        $stmt->execute(['uid' => (int)$auth['id']]);

        Response::success('Location sharing stopped for current session');
    }

    /**
     * GET or POST /donors/nearby
     * Supports 2 KM, 5 KM, 10 KM, 20 KM, 50 KM radius search.
     * Returns privacy-fuzzed approximate locations.
     */
    public function searchNearby(): void {
        $lat = floatval($_GET['lat'] ?? $_POST['lat'] ?? 13.0827);
        $lng = floatval($_GET['lng'] ?? $_POST['lng'] ?? 80.2707);
        $bloodGroup = strtoupper(trim($_GET['blood_group'] ?? $_POST['blood_group'] ?? 'O+'));
        $radiusKm = floatval($_GET['radius_km'] ?? $_POST['radius_km'] ?? 5.0);

        // Forward to Python FastAPI geofencing engine or query database directly with Haversine
        $db = Database::getConnection();
        $box = Geo::boundingBox($lat, $lng, $radiusKm);
        $effLat = "COALESCE(NULLIF(d.latitude, 0), NULLIF(u.lat, 0))";
        $effLng = "COALESCE(NULLIF(d.longitude, 0), NULLIF(u.lng, 0))";
        $haversine = Geo::getHaversineSql($lat, $lng, $effLat, $effLng);

        $sql = "
            SELECT d.user_id as id, d.full_name, d.blood_group, {$effLat} as lat, {$effLng} as lng,
                   COALESCE(NULLIF(CONCAT_WS(', ', NULLIF(d.area, ''), NULLIF(d.city, '')), ''), u.area_name) as area_name,
                   u.is_available, u.is_online, u.is_demo, u.location_updated_at,
                   {$haversine} as distance_km
            FROM donors d
            INNER JOIN users u ON u.id = d.user_id
            INNER JOIN blood_compatibility c 
                ON c.recipient_group = :bg 
                AND c.donor_group = d.blood_group 
                AND c.is_compatible = 1
            WHERE d.availability_status = 'available'
              AND u.`current_role` = 'Donor'
              AND COALESCE(u.is_demo, 0) = 0
              AND u.is_location_sharing_enabled = 1
              AND u.is_available = 1
              AND {$effLat} BETWEEN :min_lat AND :max_lat
              AND {$effLng} BETWEEN :min_lng AND :max_lng
            HAVING distance_km <= :rad
            ORDER BY distance_km ASC
            LIMIT 50
        ";

        $stmt = $db->prepare($sql);
        $stmt->execute([
            'bg' => $bloodGroup,
            'min_lat' => $box['min_lat'],
            'max_lat' => $box['max_lat'],
            'min_lng' => $box['min_lng'],
            'max_lng' => $box['max_lng'],
            'rad' => $radiusKm
        ]);
        $rows = $stmt->fetchAll();

        $donors = array_map(function($r) use ($bloodGroup) {
            $rawLat = (float)$r['lat'];
            $rawLng = (float)$r['lng'];
            // Privacy fuzzing ~300 meters
            $fuzzLat = round($rawLat + (crc32($r['id'] . 'lat') % 100 - 50) * 0.00004, 4);
            $fuzzLng = round($rawLng + (crc32($r['id'] . 'lng') % 100 - 50) * 0.00004, 4);

            return [
                'donorId' => (int)$r['id'],
                'displayName' => $r['full_name'],
                'bloodGroup' => $r['blood_group'],
                'approximateLat' => $fuzzLat,
                'approximateLng' => $fuzzLng,
                'approximateDistanceKm' => round((float)$r['distance_km'], 2),
                'areaName' => $r['area_name'] ?? 'Chennai',
                'isAvailable' => (bool)$r['is_available'],
                'isOnline' => (bool)($r['is_online'] ?? 1),
                'isExactMatch' => ($r['blood_group'] === $bloodGroup),
                'isDemo' => (bool)$r['is_demo']
            ];
        }, $rows);

        Response::success('Nearby donors retrieved', [
            'count' => count($donors),
            'radiusKm' => $radiusKm,
            'donors' => $donors
        ]);
    }
}

