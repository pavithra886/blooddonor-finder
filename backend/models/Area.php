<?php
/**
 * Area Autocomplete Model
 * Blood Donor Finder
 */

require_once __DIR__ . '/../config/database.php';

class Area {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public function search(string $query, int $limit = 15): array {
        $stmt = $this->db->prepare('
            SELECT id, name, city, state, pincode, lat, lng
            FROM areas
            WHERE name LIKE :q OR pincode LIKE :q OR city LIKE :q
            ORDER BY name ASC
            LIMIT :limit
        ');
        $stmt->bindValue(':q', "%{$query}%");
        $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
        $stmt->execute();

        return $stmt->fetchAll();
    }

    public function findById(int $id): ?array {
        $stmt = $this->db->prepare('SELECT * FROM areas WHERE id = :id LIMIT 1');
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();
        return $row ?: null;
    }
}

