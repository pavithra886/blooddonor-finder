<?php
/**
 * Blood Request Model
 * Blood Donor Finder
 */

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../core/Geo.php';

class BloodRequestModel {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    public function create(int $recipientId, array $data): array {
        $code = 'BL' . mt_rand(1000, 9999);

        // Geocoding fallback for hospital if coordinates not supplied
        $lat = isset($data['lat']) ? (float)$data['lat'] : 13.0805;
        $lng = isset($data['lng']) ? (float)$data['lng'] : 80.2801;

        $patientName = $data['patient_name'] ?? $data['contact_name'] ?? 'Patient';
        $requestType = strtoupper($data['request_type'] ?? ($data['is_emergency'] ?? true ? 'EMERGENCY' : 'NORMAL'));

        $stmt = $this->db->prepare('
            INSERT INTO blood_requests (
                request_code, recipient_id, blood_group, units_needed, units_fulfilled,
                hospital_id, hospital_name, hospital_address, lat, lng,
                needed_by, urgency, status, alert_radius_km, contact_phone, contact_name, patient_name, request_type, note, created_at
            ) VALUES (
                :code, :recip_id, :blood_group, :units, 0,
                :hosp_id, :hosp_name, :hosp_addr, :lat, :lng,
                :needed_by, :urgency, "PENDING", :radius, :phone, :contact_name, :patient_name, :request_type, :note, NOW()
            )
        ');

        $stmt->execute([
            'code' => $code,
            'recip_id' => $recipientId,
            'blood_group' => strtoupper(trim($data['blood_group'])),
            'units' => (int)($data['units'] ?? $data['units_needed'] ?? 1),
            'hosp_id' => $data['hospital_id'] ?? null,
            'hosp_name' => $data['location_name'] ?? $data['hospital_name'] ?? 'Recipient GPS Location',
            'hosp_addr' => $data['location_address'] ?? $data['hospital_address'] ?? 'Current GPS Location, Chennai',
            'lat' => $lat,
            'lng' => $lng,
            'needed_by' => $data['needed_by'] ?? $data['needed_by_time'] ?? 'Today, 2:00 PM',
            'urgency' => strtoupper($data['urgency'] ?? ($requestType === 'NORMAL' ? 'ROUTINE' : 'URGENT')),
            'radius' => (float)($data['alert_radius_km'] ?? 5.0),
            'phone' => $data['contact_phone'] ?? '+91 98401 23456',
            'contact_name' => $data['contact_name'] ?? null,
            'patient_name' => $patientName,
            'request_type' => $requestType,
            'note' => $data['note'] ?? null
        ]);

        $requestId = (int)$this->db->lastInsertId();

        // Create initial timeline stage
        $stmtTimeline = $this->db->prepare('
            INSERT INTO request_timeline (request_id, stage, title, description, actor_id, created_at)
            VALUES (:rid, "CREATED", "Request Created", :desc, :actor_id, NOW())
        ');
        $stmtTimeline->execute([
            'rid' => $requestId,
            'desc' => "{$data['units']} units of {$data['blood_group']} requested at {$data['hospital_name']}.",
            'actor_id' => $recipientId
        ]);

        return $this->findById($requestId);
    }

    public function findById(int $id): ?array {
        $stmt = $this->db->prepare('
            SELECT r.*, u.full_name as recipient_name, u.phone as recipient_phone,
                   d.full_name as accepted_donor_name, d.phone as accepted_donor_phone,
                   (SELECT COUNT(*) FROM request_donor_matches m WHERE m.request_id = r.id AND m.notified = 1) as notified_count
            FROM blood_requests r
            INNER JOIN users u ON u.id = r.recipient_id
            LEFT JOIN users d ON d.id = r.accepted_donor_id
            WHERE r.id = :id
            LIMIT 1
        ');
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();
        return $row ? $this->formatRow($row) : null;
    }

    public function findByCode(string $code): ?array {
        $stmt = $this->db->prepare('SELECT id FROM blood_requests WHERE request_code = :code LIMIT 1');
        $stmt->execute(['code' => $code]);
        $row = $stmt->fetch();
        return $row ? $this->findById((int)$row['id']) : null;
    }

    public function listRequests(?string $status = null, int $page = 1, int $limit = 20, ?string $type = null, ?int $recipientId = null, string $role = 'Recipient'): array {
        $offset = ($page - 1) * $limit;
        $sql = "
            SELECT r.*, u.full_name as recipient_name, u.phone as recipient_phone,
                   d.full_name as accepted_donor_name, d.phone as accepted_donor_phone,
                   (SELECT COUNT(*) FROM request_donor_matches m WHERE m.request_id = r.id AND m.notified = 1) as notified_count
            FROM blood_requests r
            INNER JOIN users u ON u.id = r.recipient_id
            LEFT JOIN users d ON d.id = COALESCE(r.selected_donor_id, r.accepted_donor_id)
            WHERE COALESCE(u.is_demo, 0) = 0
        ";

        $params = [];
        if ($recipientId !== null && $recipientId > 0) {
            if (strcasecmp($role, 'Donor') === 0) {
                $sql .= " AND (
                    EXISTS (SELECT 1 FROM request_donor_matches m WHERE m.request_id = r.id AND m.donor_id = :user_id_match)
                    OR r.selected_donor_id = :user_id_sel
                    OR r.accepted_donor_id = :user_id_acc
                )";
                $params['user_id_match'] = $recipientId;
                $params['user_id_sel'] = $recipientId;
                $params['user_id_acc'] = $recipientId;
            } else {
                $sql .= " AND r.recipient_id = :recipient_id
                          AND (
                              EXISTS (
                                  SELECT 1 FROM request_donor_matches m
                                  INNER JOIN donors dn ON dn.user_id = m.donor_id
                                  WHERE m.request_id = r.id
                              )
                              OR EXISTS (
                                  SELECT 1 FROM donors dn
                                  WHERE dn.user_id = r.selected_donor_id
                                     OR dn.user_id = r.accepted_donor_id
                              )
                          )";
                $params['recipient_id'] = $recipientId;
            }
        }

        if (!empty($status) && strtoupper($status) !== 'ALL') {
            $upper = strtoupper($status);
            if ($upper === 'PENDING') {
                $sql .= " AND r.status IN ('PENDING', 'MATCHED') AND r.accepted_donor_id IS NULL AND (r.selected_donor_id IS NULL OR r.selected_donor_id = 0)";
            } elseif ($upper === 'ACCEPTED') {
                $sql .= " AND r.status IN ('ACCEPTED', 'DONOR_SELECTED', 'TRAVELLING', 'REACHED_HOSPITAL', 'SCREENING') AND (r.accepted_donor_id IS NOT NULL OR (r.selected_donor_id IS NOT NULL AND r.selected_donor_id > 0)) AND r.status != 'FULFILLED'";
            } elseif ($upper === 'FULFILLED') {
                $sql .= " AND (r.status = 'FULFILLED' OR (r.units_fulfilled > 0 AND r.units_fulfilled >= r.units_needed))";
            } else {
                $sql .= " AND r.status = :status";
                $params['status'] = $upper;
            }
        }
        if (!empty($type) && strtoupper($type) !== 'ALL') {
            $sql .= " AND r.request_type = :type";
            $params['type'] = strtoupper($type);
        }

        $sql .= " ORDER BY r.created_at DESC LIMIT :limit OFFSET :offset";

        $stmt = $this->db->prepare($sql);
        foreach ($params as $k => $v) {
            $stmt->bindValue($k, $v);
        }
        $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
        $stmt->bindValue(':offset', $offset, PDO::PARAM_INT);
        $stmt->execute();

        return array_map([$this, 'formatRow'], $stmt->fetchAll());
    }

    public function getRequestStats(int $userId, string $role = 'Recipient'): array {
        // 1. Total registered available donors in dedicated donors table
        $stmtDonors = $this->db->query("
            SELECT COUNT(*) FROM donors d
            INNER JOIN users u ON u.id = d.user_id
            WHERE d.availability_status = 'available'
              AND u.`current_role` = 'Donor'
              AND u.is_available = 1
              AND COALESCE(u.is_demo, 0) = 0
        ");
        $totalDonors = (int)($stmtDonors ? $stmtDonors->fetchColumn() : 0);

        $isDonor = (strcasecmp($role, 'Donor') === 0);
        if ($isDonor) {
            $scopeWhere = "
                INNER JOIN users u ON u.id = r.recipient_id
                WHERE COALESCE(u.is_demo, 0) = 0
                  AND r.status != 'CANCELLED'
                  AND r.status != 'EXPIRED'
                  AND (
                      EXISTS (SELECT 1 FROM request_donor_matches m WHERE m.request_id = r.id AND m.donor_id = :uid_m)
                      OR r.selected_donor_id = :uid_s
                      OR r.accepted_donor_id = :uid_a
                  )
            ";
            $scopeParams = ['uid_m' => $userId, 'uid_s' => $userId, 'uid_a' => $userId];
        } else {
            $scopeWhere = "
                INNER JOIN users u ON u.id = r.recipient_id
                WHERE COALESCE(u.is_demo, 0) = 0
                  AND r.recipient_id = :uid
                  AND r.status != 'CANCELLED'
                  AND r.status != 'EXPIRED'
                  AND (
                      EXISTS (
                          SELECT 1 FROM request_donor_matches m
                          INNER JOIN donors dn ON dn.user_id = m.donor_id
                          WHERE m.request_id = r.id
                      )
                      OR EXISTS (
                          SELECT 1 FROM donors dn
                          WHERE dn.user_id = r.selected_donor_id
                             OR dn.user_id = r.accepted_donor_id
                      )
                  )
            ";
            $scopeParams = ['uid' => $userId];
        }

        // 2. Pending
        $stmtPending = $this->db->prepare("
            SELECT COUNT(*) FROM blood_requests r
            {$scopeWhere}
              AND r.status IN ('PENDING', 'MATCHED')
              AND r.accepted_donor_id IS NULL
              AND (r.selected_donor_id IS NULL OR r.selected_donor_id = 0)
        ");
        $stmtPending->execute($scopeParams);
        $pending = (int)$stmtPending->fetchColumn();

        // 3. Accepted
        $stmtAccepted = $this->db->prepare("
            SELECT COUNT(*) FROM blood_requests r
            {$scopeWhere}
              AND r.status IN ('ACCEPTED', 'DONOR_SELECTED', 'TRAVELLING', 'REACHED_HOSPITAL', 'SCREENING')
              AND (r.accepted_donor_id IS NOT NULL OR (r.selected_donor_id IS NOT NULL AND r.selected_donor_id > 0))
              AND r.status != 'FULFILLED'
        ");
        $stmtAccepted->execute($scopeParams);
        $accepted = (int)$stmtAccepted->fetchColumn();

        // 4. Fulfilled
        $stmtFulfilled = $this->db->prepare("
            SELECT COUNT(*) FROM blood_requests r
            {$scopeWhere}
              AND (r.status = 'FULFILLED' OR (r.units_fulfilled > 0 AND r.units_fulfilled >= r.units_needed))
        ");
        $stmtFulfilled->execute($scopeParams);
        $fulfilled = (int)$stmtFulfilled->fetchColumn();

        $hasDonorActivity = ($totalDonors > 0 && ($accepted > 0 || $fulfilled > 0));

        return [
            'pending' => $pending,
            'accepted' => $accepted,
            'fulfilled' => $fulfilled,
            'has_donor_activity' => $hasDonorActivity,
            'registered_donors_count' => $totalDonors
        ];
    }

    public function findActiveRequestForUser(int $userId): ?array {
        $stmt = $this->db->prepare("
            SELECT r.*, u.full_name as recipient_name, u.phone as recipient_phone,
                   d.full_name as accepted_donor_name, d.phone as accepted_donor_phone,
                   (SELECT COUNT(*) FROM request_donor_matches m WHERE m.request_id = r.id AND m.notified = 1) as notified_count
            FROM blood_requests r
            INNER JOIN users u ON u.id = r.recipient_id
            LEFT JOIN users d ON d.id = COALESCE(r.selected_donor_id, r.accepted_donor_id)
            WHERE (r.recipient_id = :uid1 OR r.accepted_donor_id = :uid2 OR r.selected_donor_id = :uid3)
              AND r.status IN ('PENDING', 'MATCHED', 'DONOR_SELECTED', 'TRAVELLING', 'REACHED_HOSPITAL', 'SCREENING', 'ACCEPTED')
            ORDER BY r.created_at DESC
            LIMIT 1
        ");
        $stmt->execute(['uid1' => $userId, 'uid2' => $userId, 'uid3' => $userId]);
        $row = $stmt->fetch();
        return $row ? $this->formatRow($row) : null;
    }

    public function respondToRequest(int $requestId, int $donorId, string $action): bool {
        if ($action === 'accept') {
            $stmt = $this->db->prepare('
                UPDATE blood_requests 
                SET status = "ACCEPTED", accepted_donor_id = :did, accepted_at = NOW(), updated_at = NOW()
                WHERE id = :id AND status = "PENDING"
            ');
            $ok = $stmt->execute(['did' => $donorId, 'id' => $requestId]);

            // Update match status
            $this->db->prepare('
                UPDATE request_donor_matches 
                SET status = "ACCEPTED" 
                WHERE request_id = :rid AND donor_id = :did
            ')->execute(['rid' => $requestId, 'did' => $donorId]);

            // Add timeline entry
            $this->db->prepare('
                INSERT INTO request_timeline (request_id, stage, title, description, actor_id, created_at)
                VALUES (:rid, "ACCEPTED", "Donor Accepted", "A verified donor accepted this request.", :actor_id, NOW())
            ')->execute(['rid' => $requestId, 'actor_id' => $donorId]);

            return $ok;
        } else {
            // Decline
            $this->db->prepare('
                UPDATE request_donor_matches 
                SET status = "DECLINED" 
                WHERE request_id = :rid AND donor_id = :did
            ')->execute(['rid' => $requestId, 'did' => $donorId]);
            return true;
        }
    }

    public function cancelRequest(int $requestId, int $userId): string {
        $stmtCheck = $this->db->prepare('SELECT id, recipient_id, status, request_code, selected_donor_id, accepted_donor_id FROM blood_requests WHERE id = :id LIMIT 1');
        $stmtCheck->execute(['id' => $requestId]);
        $row = $stmtCheck->fetch();
        if (!$row) {
            return 'not_found';
        }
        if ((int)$row['recipient_id'] !== $userId) {
            return 'forbidden';
        }
        $curStatus = strtoupper((string)$row['status']);
        if ($curStatus === 'CANCELLED') {
            return 'already_cancelled';
        }
        if ($curStatus === 'FULFILLED') {
            return 'fulfilled';
        }

        $this->db->beginTransaction();
        try {
            $stmt = $this->db->prepare('
                UPDATE blood_requests
                SET status = "CANCELLED", updated_at = NOW()
                WHERE id = :id AND recipient_id = :uid AND status NOT IN ("CANCELLED", "FULFILLED")
            ');
            $stmt->execute(['id' => $requestId, 'uid' => $userId]);
            if ($stmt->rowCount() === 0) {
                $this->db->rollBack();
                return 'error';
            }

            $this->db->prepare('
                UPDATE request_donor_matches
                SET status = "EXPIRED"
                WHERE request_id = :rid AND status = "PENDING"
            ')->execute(['rid' => $requestId]);

            try {
                $this->db->prepare('
                    UPDATE donor_tracking_sessions
                    SET status = "STOPPED", stopped_at = NOW(), updated_at = NOW()
                    WHERE request_id = :rid AND status IN ("REQUESTED", "ACCEPTED", "ACTIVE")
                ')->execute(['rid' => $requestId]);
            } catch (\Throwable $ignored) {
                // Fallback if legacy table has equest_id column
                try {
                    $this->db->prepare('
                        UPDATE donor_tracking_sessions
                        SET status = "STOPPED", stopped_at = NOW(), updated_at = NOW()
                        WHERE equest_id = :rid AND status IN ("REQUESTED", "ACCEPTED", "ACTIVE")
                    ')->execute(['rid' => $requestId]);
                } catch (\Throwable $ignored2) {
                }
            }

            // Notify any accepted/selected donor without deleting their match history
            $notifyDonorId = (int)($row['accepted_donor_id'] ?: $row['selected_donor_id'] ?: 0);
            if ($notifyDonorId > 0) {
                $this->db->prepare('
                    INSERT INTO notifications (notification_code, user_id, title, message, icon_type, request_id, is_read, created_at)
                    VALUES (:code, :uid, "Blood Request Cancelled", :msg, "shield", :rid, 0, NOW())
                ')->execute([
                    'code' => 'can_' . $requestId . '_' . $notifyDonorId . '_' . time(),
                    'uid' => $notifyDonorId,
                    'msg' => "Request #{$row['request_code']} was cancelled by the recipient.",
                    'rid' => $requestId
                ]);
            }

            $this->db->prepare('
                INSERT INTO request_timeline (request_id, stage, title, description, actor_id, created_at)
                VALUES (:rid, "CANCELLED", "Request Cancelled", "The request was cancelled by the requester.", :actor_id, NOW())
            ')->execute(['rid' => $requestId, 'actor_id' => $userId]);

            $this->db->commit();
            return 'cancelled';
        } catch (\Throwable $t) {
            if ($this->db->inTransaction()) {
                $this->db->rollBack();
            }
            return 'error';
        }
    }

    public function fulfillRequest(int $requestId, int $userId): bool {
        // Fetch request to verify ownership and accepted donor before recording verified donation
        $reqStmt = $this->db->prepare('
            SELECT id, recipient_id, accepted_donor_id, selected_donor_id, hospital_name, blood_group, units_needed, status
            FROM blood_requests
            WHERE id = :id AND recipient_id = :uid
            LIMIT 1
        ');
        $reqStmt->execute(['id' => $requestId, 'uid' => $userId]);
        $req = $reqStmt->fetch();
        if (!$req) {
            return false;
        }

        $donorId = (int)($req['accepted_donor_id'] ?: $req['selected_donor_id'] ?: 0);

        $stmt = $this->db->prepare('
            UPDATE blood_requests 
            SET status = "FULFILLED", units_fulfilled = units_needed, updated_at = NOW() 
            WHERE id = :id AND recipient_id = :uid
        ');
        $stmt->execute(['id' => $requestId, 'uid' => $userId]);

        $this->db->prepare('
            INSERT INTO request_timeline (request_id, stage, title, description, actor_id, created_at)
            VALUES (:rid, "FULFILLED", "Donation Fulfilled", "Blood units received and verified.", :actor_id, NOW())
        ')->execute(['rid' => $requestId, 'actor_id' => $userId]);

        // Only create a verified donation record & update last_donation_date when an actual registered donor completed the request
        if ($donorId > 0) {
            require_once __DIR__ . '/Donation.php';
            $donationModel = new Donation();
            $donationModel->createFromFulfilledRequest(
                $requestId,
                $donorId,
                $userId,
                $req['hospital_name'] ?: 'Verified Hospital',
                $req['blood_group'] ?: 'O+',
                (int)($req['units_needed'] ?: 1),
                $userId
            );
        }

        return true;
    }

    public function getTimeline(int $requestId): array {
        $stmt = $this->db->prepare('
            SELECT t.*, u.full_name as actor_name
            FROM request_timeline t
            LEFT JOIN users u ON u.id = t.actor_id
            WHERE t.request_id = :rid
            ORDER BY t.created_at ASC
        ');
        $stmt->execute(['rid' => $requestId]);
        return $stmt->fetchAll();
    }

    public function getAcceptedDonor(int $requestId): ?array {
        $stmt = $this->db->prepare('
            SELECT u.id, u.full_name, u.phone, u.blood_group, u.age, u.area_name,
                   r.accepted_at, m.distance_km, m.score
            FROM blood_requests r
            INNER JOIN users u ON u.id = r.accepted_donor_id
            LEFT JOIN request_donor_matches m ON m.request_id = r.id AND m.donor_id = u.id
            WHERE r.id = :rid AND r.accepted_donor_id IS NOT NULL
            LIMIT 1
        ');
        $stmt->execute(['rid' => $requestId]);
        $row = $stmt->fetch();
        if (!$row) {
            return null;
        }

        return [
            'id' => (string)$row['id'],
            'name' => $row['full_name'],
            'initials' => strtoupper(substr($row['full_name'], 0, 1) . substr(strstr($row['full_name'], ' ') ?: ' ', 1, 1)),
            'phone' => $row['phone'],
            'bloodGroup' => $row['blood_group'],
            'age' => (int)$row['age'],
            'distanceKm' => (float)($row['distance_km'] ?? 1.2),
            'etaMinutes' => max(5, intval((float)($row['distance_km'] ?? 1.2) * 5)),
            'score' => (int)($row['score'] ?? 98)
        ];
    }

    public function selectDonor(int $requestId, int $recipientId, int $donorId): bool {
        // Validate recipient ownership
        $stmt = $this->db->prepare('SELECT id, hospital_name FROM blood_requests WHERE id = :id AND recipient_id = :uid LIMIT 1');
        $stmt->execute(['id' => $requestId, 'uid' => $recipientId]);
        $req = $stmt->fetch();
        if (!$req) {
            return false;
        }

        // Update request
        $stmtUp = $this->db->prepare('
            UPDATE blood_requests 
            SET status = "DONOR_SELECTED", selected_donor_id = :did1, accepted_donor_id = :did2, updated_at = NOW()
            WHERE id = :id
        ');
        $stmtUp->execute(['did1' => $donorId, 'did2' => $donorId, 'id' => $requestId]);

        // Update match status
        $this->db->prepare('
            UPDATE request_donor_matches 
            SET status = "SELECTED", transit_status = "ACCEPTED"
            WHERE request_id = :rid AND donor_id = :did
        ')->execute(['rid' => $requestId, 'did' => $donorId]);

        // Timeline entry
        $stmtD = $this->db->prepare('SELECT full_name FROM users WHERE id = :id LIMIT 1');
        $stmtD->execute(['id' => $donorId]);
        $donor = $stmtD->fetch();
        $donorName = $donor ? $donor['full_name'] : 'Donor';

        $this->db->prepare('
            INSERT INTO request_timeline (request_id, stage, title, description, actor_id, created_at)
            VALUES (:rid, "DONOR_SELECTED", "Donor Selected", :desc, :actor_id, NOW())
        ')->execute([
            'rid' => $requestId,
            'desc' => "{$donorName} was selected as the designated donor. Hospital: {$req['hospital_name']}.",
            'actor_id' => $recipientId
        ]);

        // Send notification to donor
        $notifCode = 'n' . mt_rand(1000, 9999);
        $this->db->prepare('
            INSERT INTO notifications (notification_code, user_id, title, message, icon_type, action_route, request_id, is_read, created_at)
            VALUES (:code, :uid, "You Have Been Selected!", :msg, "check", "/requests/timeline", :rid, 0, NOW())
        ')->execute([
            'code' => $notifCode,
            'uid' => $donorId,
            'msg' => "The recipient has selected you for blood donation at {$req['hospital_name']}. Please start heading to the hospital.",
            'rid' => $requestId
        ]);

        return true;
    }

    public function updateTransitStatus(int $requestId, int $donorId, string $status): bool {
        $allowed = ['ACCEPTED', 'PREPARING', 'TRAVELLING', 'REACHED_HOSPITAL', 'SCREENING', 'COMPLETED'];
        $status = strtoupper(trim($status));
        if (!in_array($status, $allowed, true)) {
            return false;
        }

        $reqStatusMap = [
            'ACCEPTED' => 'DONOR_SELECTED',
            'PREPARING' => 'DONOR_SELECTED',
            'TRAVELLING' => 'TRAVELLING',
            'REACHED_HOSPITAL' => 'REACHED_HOSPITAL',
            'SCREENING' => 'SCREENING',
            'COMPLETED' => 'FULFILLED'
        ];
        $newReqStatus = $reqStatusMap[$status] ?? 'DONOR_SELECTED';

        $this->db->prepare('
            UPDATE request_donor_matches 
            SET transit_status = :ts 
            WHERE request_id = :rid AND donor_id = :did
        ')->execute(['ts' => $status, 'rid' => $requestId, 'did' => $donorId]);

        $this->db->prepare('
            UPDATE blood_requests 
            SET status = :st, updated_at = NOW() 
            WHERE id = :rid AND (selected_donor_id = :did1 OR accepted_donor_id = :did2)
        ')->execute(['st' => $newReqStatus, 'rid' => $requestId, 'did1' => $donorId, 'did2' => $donorId]);

        $stageTitles = [
            'PREPARING' => 'Donor Preparing',
            'TRAVELLING' => 'Donor On The Way',
            'REACHED_HOSPITAL' => 'Donor Reached Hospital',
            'SCREENING' => 'Health Screening in Progress',
            'COMPLETED' => 'Donation Completed'
        ];
        $stageTitle = $stageTitles[$status] ?? 'Transit Update';

        $this->db->prepare('
            INSERT INTO request_timeline (request_id, stage, title, description, actor_id, created_at)
            VALUES (:rid, :stage, :title, :desc, :actor_id, NOW())
        ')->execute([
            'rid' => $requestId,
            'stage' => $status,
            'title' => $stageTitle,
            'desc' => "Donor status updated: {$stageTitle}.",
            'actor_id' => $donorId
        ]);

        return true;
    }

    public function getMatchesForRequest(int $requestId): array {
        $stmt = $this->db->prepare('
            SELECT m.*,
                   COALESCE(NULLIF(u.full_name, ""), d.full_name) as full_name,
                   CASE WHEN u.show_phone = 1 THEN COALESCE(NULLIF(u.phone, ""), NULLIF(d.phone_number, ""), "") ELSE "" END as phone,
                   COALESCE(NULLIF(u.blood_group, ""), d.blood_group) as blood_group,
                   COALESCE(NULLIF(d.latitude, 0), NULLIF(u.lat, 0)) as lat,
                   COALESCE(NULLIF(d.longitude, 0), NULLIF(u.lng, 0)) as lng,
                   COALESCE(NULLIF(u.area_name, ""), NULLIF(CONCAT_WS(", ", NULLIF(d.area, ""), NULLIF(d.city, "")), "")) as area_name,
                   u.is_demo,
                   m.transit_status
            FROM request_donor_matches m
            INNER JOIN donors d ON d.user_id = m.donor_id
            INNER JOIN users u ON u.id = m.donor_id
            WHERE m.request_id = :rid
              AND u.`current_role` = "Donor"
              AND COALESCE(u.is_demo, 0) = 0
            GROUP BY u.id
            ORDER BY m.score DESC, m.distance_km ASC
        ');
        $stmt->execute(['rid' => $requestId]);
        $rows = $stmt->fetchAll();

        return array_map(function($r) {
            return [
                'donorId' => (int)$r['donor_id'],
                'fullName' => $r['full_name'],
                'bloodGroup' => $r['blood_group'],
                'phone' => $r['phone'],
                'areaName' => $r['area_name'],
                'lat' => (float)$r['lat'],
                'lng' => (float)$r['lng'],
                'distanceKm' => (float)$r['distance_km'],
                'score' => (int)$r['score'],
                'status' => $r['status'],
                'transitStatus' => $r['transit_status'] ?? 'ACCEPTED',
                'isDemo' => (bool)$r['is_demo'],
                'reason' => $r['reason'] ?? ''
            ];
        }, $rows);
    }

    private function formatRow(array $row): array {
        return [
            'id' => $row['request_code'],
            'numericId' => (int)$row['id'],
            'recipientName' => $row['recipient_name'],
            'bloodGroup' => $row['blood_group'],
            'units' => (int)$row['units_needed'],
            'hospitalName' => $row['hospital_name'],
            'hospitalAddress' => $row['hospital_address'] ?? '',
            'lat' => (float)($row['lat'] ?? 13.0805),
            'lng' => (float)($row['lng'] ?? 80.2801),
            'neededByTime' => $row['needed_by'],
            'urgency' => $row['urgency'],
            'requestType' => $row['request_type'] ?? ($row['urgency'] === 'ROUTINE' ? 'NORMAL' : 'EMERGENCY'),
            'patientName' => $row['patient_name'] ?? $row['recipient_name'] ?? 'Patient',
            'status' => $row['status'],
            'alertRadiusKm' => (int)$row['alert_radius_km'],
            'notifiedCount' => (int)($row['notified_count'] ?? 0),
            'createdAt' => date('H:i', strtotime($row['created_at'])),
            'contactPhone' => $row['contact_phone'],
            'selectedDonorId' => isset($row['selected_donor_id']) ? (int)$row['selected_donor_id'] : null,
            'acceptedDonorName' => $row['accepted_donor_name'] ?? null,
            'acceptedDonorPhone' => $row['accepted_donor_phone'] ?? null
        ];
    }
}
