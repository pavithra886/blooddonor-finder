<?php
/**
 * Blood Compatibility Model
 * Blood Donor Finder
 */

require_once __DIR__ . '/../config/database.php';

class Compatibility {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public function getMatrixForGroup(string $group): array {
        $group = strtoupper(trim($group));

        // As recipient: who can give to this group?
        $stmtCanReceive = $this->db->prepare('
            SELECT donor_group, is_compatible, compatibility_score, notes
            FROM blood_compatibility
            WHERE recipient_group = :grp
            ORDER BY is_compatible DESC, compatibility_score DESC
        ');
        $stmtCanReceive->execute(['grp' => $group]);
        $canReceiveFrom = $stmtCanReceive->fetchAll();

        // As donor: who can receive from this group?
        $stmtCanGive = $this->db->prepare('
            SELECT recipient_group, is_compatible, compatibility_score, notes
            FROM blood_compatibility
            WHERE donor_group = :grp
            ORDER BY is_compatible DESC, compatibility_score DESC
        ');
        $stmtCanGive->execute(['grp' => $group]);
        $canGiveTo = $stmtCanGive->fetchAll();

        return [
            'selectedGroup' => $group,
            'canReceiveFrom' => array_values(array_filter($canReceiveFrom, fn($r) => $r['is_compatible'] == 1)),
            'cannotReceiveFrom' => array_values(array_filter($canReceiveFrom, fn($r) => $r['is_compatible'] == 0)),
            'canGiveTo' => array_values(array_filter($canGiveTo, fn($r) => $r['is_compatible'] == 1)),
            'cannotGiveTo' => array_values(array_filter($canGiveTo, fn($r) => $r['is_compatible'] == 0))
        ];
    }
}

