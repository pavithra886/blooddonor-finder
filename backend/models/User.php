<?php
/**
 * User Model
 * Blood Donor Finder
 */

require_once __DIR__ . '/../config/database.php';

class User {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public function findById(int $id): ?array {
        $stmt = $this->db->prepare('
            SELECT u.*, a.name as area_name_resolved, a.pincode
            FROM users u
            LEFT JOIN areas a ON a.id = u.area_id
            WHERE u.id = :id
            LIMIT 1
        ');
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();
        if ($row && !empty($row['date_of_birth'])) {
            try {
                $row['age'] = (new DateTime($row['date_of_birth']))->diff(new DateTime('today'))->y;
            } catch (\Throwable $t) {
            }
        }
        return $row ?: null;
    }

    public function findByPhone(string $phone): ?array {
        $clean = preg_replace('/[^0-9]/', '', $phone);
        $last10 = substr($clean, -10);

        $stmt = $this->db->prepare('
            SELECT * FROM users 
            WHERE phone = :phone OR phone LIKE :likePhone 
            ORDER BY id DESC
            LIMIT 1
        ');
        $stmt->execute([
            'phone' => $phone,
            'likePhone' => "%{$last10}"
        ]);
        $row = $stmt->fetch();
        return $row ?: null;
    }

    public function findByEmail(string $email): ?array {
        $stmt = $this->db->prepare('SELECT * FROM users WHERE email = :email LIMIT 1');
        $stmt->execute(['email' => strtolower(trim($email))]);
        $row = $stmt->fetch();
        return $row ?: null;
    }

    public function findByFirebaseUid(string $uid): ?array {
        $stmt = $this->db->prepare('SELECT * FROM users WHERE firebase_uid = :uid LIMIT 1');
        $stmt->execute(['uid' => $uid]);
        $row = $stmt->fetch();
        return $row ?: null;
    }

    public function create(array $data): int {
        $dob = !empty($data['date_of_birth']) ? trim((string)$data['date_of_birth']) : null;
        $age = isset($data['age']) && (int)$data['age'] > 0 ? (int)$data['age'] : null;
        if ($dob !== null) {
            try {
                $age = (new DateTime($dob))->diff(new DateTime('today'))->y;
            } catch (\Throwable $t) {
            }
        }

        $stmt = $this->db->prepare('
            INSERT INTO `users` (
                firebase_uid, full_name, email, phone, password_hash, blood_group,
                age, date_of_birth, gender, area_id, area_name, `current_role`, `is_available`,
                lat, lng, last_donation_date, avatar_url, show_phone
            ) VALUES (
                :firebase_uid, :full_name, :email, :phone, :password_hash, :blood_group,
                :age, :date_of_birth, :gender, :area_id, :area_name, :current_role, :is_available,
                :lat, :lng, :last_donation_date, :avatar_url, :show_phone
            )
        ');
        $stmt->execute([
            'firebase_uid' => $data['firebase_uid'] ?? null,
            'full_name' => $data['full_name'],
            'email' => !empty($data['email']) ? trim($data['email']) : null,
            'phone' => !empty($data['phone']) ? trim($data['phone']) : null,
            'password_hash' => !empty($data['password']) ? password_hash($data['password'], PASSWORD_BCRYPT) : null,
            'blood_group' => !empty($data['blood_group']) ? strtoupper(trim((string)$data['blood_group'])) : 'O+',
            'age' => $age,
            'date_of_birth' => $dob,
            'gender' => $data['gender'] ?? 'Other',
            'area_id' => $data['area_id'] ?? null,
            'area_name' => $data['area_name'] ?? 'Chennai, Tamil Nadu',
            'current_role' => $data['current_role'] ?? 'Recipient',
            'is_available' => isset($data['is_available']) ? (int)$data['is_available'] : 1,
            'lat' => (isset($data['lat']) && is_numeric($data['lat']) && (float)$data['lat'] != 0.0) ? (float)$data['lat'] : null,
            'lng' => (isset($data['lng']) && is_numeric($data['lng']) && (float)$data['lng'] != 0.0) ? (float)$data['lng'] : null,
            'last_donation_date' => $data['last_donation_date'] ?? null,
            'avatar_url' => $data['avatar_url'] ?? null,
            'show_phone' => isset($data['show_phone']) ? (int)$data['show_phone'] : 1
        ]);
        return (int)$this->db->lastInsertId();
    }

    public function update(int $id, array $data): bool {
        if (!empty($data['blood_group'])) {
            $data['blood_group'] = strtoupper(trim((string)$data['blood_group']));
        }
        if (!empty($data['date_of_birth'])) {
            try {
                $data['age'] = (new DateTime(trim((string)$data['date_of_birth'])))->diff(new DateTime('today'))->y;
            } catch (\Throwable $t) {
            }
        }
        $allowed = [
            'full_name', 'email', 'phone', 'blood_group', 'age', 'date_of_birth', 'weight_kg', 'gender',
            'area_id', 'area_name', 'current_role', 'is_available', 'lat', 'lng',
            'location_accuracy', 'location_updated_at', 'last_donation_date',
            'feeling_well_today', 'recent_illness', 'recent_medication', 'medication_details',
            'tattoo_in_last_6_months', 'recent_surgery', 'is_pregnant', 'chronic_illness',
            'eligibility_assessed_at', 'eligibility_status',
            'fcm_token', 'notification_permission', 'location_permission',
            'background_location_permission', 'avatar_url', 'show_phone'
        ];

        $fields = [];
        $params = ['id' => $id];

        foreach ($allowed as $col) {
            if (array_key_exists($col, $data)) {
                $fields[] = "`{$col}` = :{$col}";
                $params[$col] = $data[$col];
            }
        }

        if (empty($fields)) {
            return false;
        }

        $sql = 'UPDATE users SET ' . implode(', ', $fields) . ' WHERE id = :id';
        $stmt = $this->db->prepare($sql);
        return $stmt->execute($params);
    }

    public function createTokenPair(int $userId): array {
        $token = bin2hex(random_bytes(32));
        $refreshToken = bin2hex(random_bytes(32));
        $expiresAt = date('Y-m-d H:i:s', time() + (30 * 24 * 3600)); // 30 days

        $stmt = $this->db->prepare('
            INSERT INTO api_tokens (user_id, token, refresh_token, expires_at)
            VALUES (:uid, :token, :refresh, :exp)
        ');
        $stmt->execute([
            'uid' => $userId,
            'token' => $token,
            'refresh' => $refreshToken,
            'exp' => $expiresAt
        ]);

        return [
            'token' => $token,
            'refresh_token' => $refreshToken,
            'expires_at' => $expiresAt
        ];
    }

    public function refreshToken(string $refreshToken): ?array {
        $stmt = $this->db->prepare('
            SELECT * FROM api_tokens 
            WHERE refresh_token = :refresh AND expires_at > NOW() 
            LIMIT 1
        ');
        $stmt->execute(['refresh' => $refreshToken]);
        $row = $stmt->fetch();
        if (!$row) {
            return null;
        }

        // Revoke old token and create new pair
        $this->revokeToken($row['token']);
        return $this->createTokenPair((int)$row['user_id']);
    }

    public function revokeToken(string $token): bool {
        $stmt = $this->db->prepare('DELETE FROM api_tokens WHERE token = :token');
        return $stmt->execute(['token' => $token]);
    }

    public function deleteAccount(int $id): bool {
        $stmt = $this->db->prepare('DELETE FROM users WHERE id = :id');
        return $stmt->execute(['id' => $id]);
    }
}
