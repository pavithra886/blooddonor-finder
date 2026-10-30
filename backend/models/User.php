<?php
/**
 * User Model
 */

require_once __DIR__ . '/../config/database.php';

class User {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public function findById(int $id): ?array {
        $stmt = $this->db->prepare('SELECT id, full_name, phone, email, blood_group, age, gender, area, current_role, avatar_url, created_at FROM users WHERE id = :id LIMIT 1');
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();
        return $row ?: null;
    }

    public function findByPhone(string $phone): ?array {
        // Strip out non-numeric characters for flexible comparison or match exact
        $clean = preg_replace('/[^0-9]/', '', $phone);
        $last10 = substr($clean, -10);

        $stmt = $this->db->prepare('SELECT * FROM users WHERE phone = :phone OR phone LIKE :likePhone LIMIT 1');
        $stmt->execute([
            'phone' => $phone,
            'likePhone' => "%{$last10}"
        ]);
        $row = $stmt->fetch();
        return $row ?: null;
    }

    public function create(array $data): int {
        $stmt = $this->db->prepare('
            INSERT INTO users (full_name, phone, password_hash, email, blood_group, age, gender, area, current_role, avatar_url)
            VALUES (:full_name, :phone, :password_hash, :email, :blood_group, :age, :gender, :area, :current_role, :avatar_url)
        ');
        $stmt->execute([
            'full_name' => $data['full_name'],
            'phone' => $data['phone'],
            'password_hash' => !empty($data['password']) ? password_hash($data['password'], PASSWORD_BCRYPT) : null,
            'email' => $data['email'] ?? null,
            'blood_group' => $data['blood_group'],
            'age' => $data['age'] ?? 25,
            'gender' => $data['gender'] ?? 'Other',
            'area' => $data['area'] ?? 'Indiranagar, Bengaluru',
            'current_role' => $data['current_role'] ?? 'Recipient',
            'avatar_url' => $data['avatar_url'] ?? null
        ]);
        return (int)$this->db->lastInsertId();
    }

    public function update(int $id, array $data): bool {
        $fields = [];
        $params = ['id' => $id];

        foreach (['full_name', 'blood_group', 'age', 'gender', 'area', 'current_role', 'avatar_url', 'email'] as $col) {
            if (isset($data[$col])) {
                $fields[] = "{$col} = :{$col}";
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

    public function createToken(int $userId): string {
        $token = bin2hex(random_bytes(32));
        $stmt = $this->db->prepare('
            INSERT INTO api_tokens (user_id, token, expires_at)
            VALUES (:user_id, :token, DATE_ADD(NOW(), INTERVAL 90 DAY))
        ');
        $stmt->execute([
            'user_id' => $userId,
            'token' => $token
        ]);
        return $token;
    }

    public function revokeToken(string $token): bool {
        $stmt = $this->db->prepare('DELETE FROM api_tokens WHERE token = :token');
        return $stmt->execute(['token' => $token]);
    }
}

