<?php
/**
 * Hospital Facility & Blood Bank Model
 */

require_once __DIR__ . '/../config/database.php';

class HospitalFacilityModel {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public function getAll(?string $search = null): array {
        if (!empty($search)) {
            $stmt = $this->db->prepare('
                SELECT * FROM hospital_facilities 
                WHERE name LIKE :q OR facility_type LIKE :q OR address LIKE :q
                ORDER BY distance_km ASC
            ');
            $stmt->execute(['q' => "%{$search}%"]);
        } else {
            $stmt = $this->db->query('SELECT * FROM hospital_facilities ORDER BY distance_km ASC');
        }

        $rows = $stmt->fetchAll();
        return array_map(function($r) {
            return [
                'id' => $r['facility_code'],
                'name' => $r['name'],
                'distanceKm' => (float)$r['distance_km'],
                'type' => $r['facility_type'],
                'openHours' => $r['open_hours'],
                'phone' => $r['phone']
            ];
        }, $rows);
    }
}

