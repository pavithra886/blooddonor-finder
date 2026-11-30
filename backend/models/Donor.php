<?php
/**
 * Donor Model
 * Synchronizes opted-in donor profiles in `donors` with `users(id)` inside a transaction.
 */

require_once __DIR__ . '/../config/database.php';

class Donor {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    /**
     * Synchronize a user's donor record from `users` into `donors`.
     * Only users with `current_role === 'Donor'` are marked `available` (when `is_available == 1`).
     * Users who switch to `Recipient` are marked `unavailable` in `donors` if a record exists.
     */
    public function syncFromUserId(int $userId): bool {
        $ownTx = !$this->db->inTransaction();
        if ($ownTx) {
            $this->db->beginTransaction();
        }
        try {
            $stmt = $this->db->prepare('SELECT * FROM users WHERE id = :id LIMIT 1');
            $stmt->execute(['id' => $userId]);
            $u = $stmt->fetch();
            if (!$u) {
                if ($ownTx) $this->db->rollBack();
                return false;
            }

            $isDonorRole = (($u['current_role'] ?? '') === 'Donor');
            $isAvailable = $isDonorRole && ((int)($u['is_available'] ?? 0) === 1);
            $status = $isAvailable ? 'available' : 'unavailable';

            if (!$isDonorRole) {
                $upd = $this->db->prepare("UPDATE donors SET availability_status = 'unavailable' WHERE user_id = :uid");
                $ok = $upd->execute(['uid' => $userId]);
                if ($ownTx) $this->db->commit();
                return $ok;
            }

            $dob = !empty($u['date_of_birth']) ? $u['date_of_birth'] : null;
            $age = isset($u['age']) && (int)$u['age'] > 0 ? (int)$u['age'] : null;
            if ($dob !== null) {
                try {
                    $age = (new DateTime($dob))->diff(new DateTime('today'))->y;
                } catch (\Throwable $t) {
                }
            }

            $areaName = trim((string)($u['area_name'] ?? 'Chennai, Tamil Nadu'));
            $parts = array_map('trim', explode(',', $areaName));
            $area = $parts[0] ?? $areaName;
            $city = count($parts) > 1 ? end($parts) : 'Chennai';

            $sql = '
                INSERT INTO donors (
                    user_id, full_name, phone_number, email, blood_group,
                    age, date_of_birth, gender, city, area, latitude, longitude,
                    availability_status, last_donation_date
                ) VALUES (
                    :user_id, :full_name, :phone_number, :email, :blood_group,
                    :age, :date_of_birth, :gender, :city, :area, :latitude, :longitude,
                    :availability_status, :last_donation_date
                )
                ON DUPLICATE KEY UPDATE
                    full_name = VALUES(full_name),
                    phone_number = COALESCE(NULLIF(VALUES(phone_number), \'\'), donors.phone_number),
                    email = COALESCE(NULLIF(VALUES(email), \'\'), donors.email),
                    blood_group = VALUES(blood_group),
                    age = COALESCE(VALUES(age), donors.age),
                    date_of_birth = COALESCE(VALUES(date_of_birth), donors.date_of_birth),
                    gender = VALUES(gender),
                    city = VALUES(city),
                    area = VALUES(area),
                    latitude = COALESCE(VALUES(latitude), donors.latitude),
                    longitude = COALESCE(VALUES(longitude), donors.longitude),
                    availability_status = VALUES(availability_status),
                    last_donation_date = COALESCE(VALUES(last_donation_date), donors.last_donation_date)
            ';

            $ins = $this->db->prepare($sql);
            $ok = $ins->execute([
                'user_id' => $userId,
                'full_name' => $u['full_name'],
                'phone_number' => !empty($u['phone']) ? trim((string)$u['phone']) : null,
                'email' => $u['email'] ?? null,
                'blood_group' => strtoupper(trim((string)($u['blood_group'] ?? 'O+'))),
                'age' => $age,
                'date_of_birth' => $dob,
                'gender' => $u['gender'] ?? 'Other',
                'city' => $city,
                'area' => $area,
                'latitude' => (isset($u['lat']) && (float)$u['lat'] != 0.0) ? (float)$u['lat'] : null,
                'longitude' => (isset($u['lng']) && (float)$u['lng'] != 0.0) ? (float)$u['lng'] : null,
                'availability_status' => $status,
                'last_donation_date' => $u['last_donation_date'] ?? null
            ]);

            if ($ownTx) $this->db->commit();
            return $ok;
        } catch (\Throwable $t) {
            if ($ownTx && $this->db->inTransaction()) {
                $this->db->rollBack();
            }
            return false;
        }
    }
}
