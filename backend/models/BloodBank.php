<?php
/**
 * Blood Bank Model
 * Blood Donor Finder
 */

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../core/Geo.php';

class BloodBank {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public function search(?float $userLat = null, ?float $userLng = null, ?string $query = null, ?string $category = null): array {
        $lat = $userLat ?: 13.0827;
        $lng = $userLng ?: 80.2707;

        $haversine = Geo::getHaversineSql($lat, $lng, 'b.lat', 'b.lng');

        $sql = "
            SELECT b.*, {$haversine} as distance_km
            FROM blood_banks b
            WHERE 1=1
        ";

        $params = [];
        if (!empty($query)) {
            $cleanQ = trim($query);
            $searchTerms = [$cleanQ];
            if (stripos($cleanQ, 'savitha') !== false) {
                $searchTerms[] = str_ireplace('savitha', 'saveetha', $cleanQ);
            } elseif (stripos($cleanQ, 'saveetha') !== false) {
                $searchTerms[] = str_ireplace('saveetha', 'savitha', $cleanQ);
            }

            $conditions = [];
            $i = 0;
            foreach ($searchTerms as $term) {
                $p1 = "q{$i}_1";
                $p2 = "q{$i}_2";
                $p3 = "q{$i}_3";
                $conditions[] = "(b.name LIKE :{$p1} OR b.address LIKE :{$p2} OR b.facility_type LIKE :{$p3})";
                $params[$p1] = "%{$term}%";
                $params[$p2] = "%{$term}%";
                $params[$p3] = "%{$term}%";
                $i++;
            }
            $sql .= " AND (" . implode(" OR ", $conditions) . ")";
        }

        if (!empty($category) && strcasecmp($category, 'all') !== 0) {
            $cat = strtolower(trim($category));
            if (str_contains($cat, 'blood bank')) {
                $sql .= " AND (b.facility_type = 'Blood Bank' OR b.category = 'Blood Bank')";
            } elseif (str_contains($cat, 'govt') || str_contains($cat, 'government')) {
                $sql .= " AND (b.category = 'Government' OR b.name LIKE '%Govt%')";
            } elseif (str_contains($cat, 'multi')) {
                $sql .= " AND (b.category = 'Multi-speciality' OR b.category LIKE '%multi%')";
            } elseif (str_contains($cat, 'private')) {
                $sql .= " AND (b.category = 'Private' OR b.category = 'Multi-speciality')";
            } elseif (str_contains($cat, 'hospital')) {
                $sql .= " AND (b.facility_type != 'Blood Bank' OR b.name LIKE '%Hospital%')";
            }
        }

        $sql .= " ORDER BY distance_km ASC LIMIT 50";

        $stmt = $this->db->prepare($sql);
        $stmt->execute($params);
        $rows = $stmt->fetchAll();

        return array_map(function($r) {
            return [
                'id' => (string)$r['id'],
                'name' => $r['name'],
                'distanceKm' => round((float)$r['distance_km'], 1),
                'type' => $r['facility_type'],
                'category' => $r['category'] ?? 'General',
                'openHours' => $r['open_hours'],
                'phone' => $r['phone'],
                'address' => $r['address'],
                'lat' => (float)$r['lat'],
                'lng' => (float)$r['lng'],
                'availableUnits' => json_decode($r['available_units'] ?? '{}', true)
            ];
        }, $rows);
    }
}
