<?php
/**
 * Donation Model
 * Blood Donor Finder
 */

require_once __DIR__ . '/../config/database.php';

class Donation {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    /**
     * Fetch only genuinely completed and verified donations for a donor.
     */
    public function getForUser(int $userId): array {
        $stmt = $this->db->prepare('
            SELECT dn.*, u.full_name as recipient_name, br.request_code,
                   df.id as feedback_id, df.rating as feedback_rating,
                   df.sentiment as feedback_sentiment, df.comment as feedback_comment
            FROM donations dn
            LEFT JOIN users u ON u.id = dn.recipient_id
            LEFT JOIN blood_requests br ON br.id = dn.request_id
            LEFT JOIN donor_feedback df ON df.donation_id = dn.id
            WHERE dn.donor_id = :uid
              AND dn.completion_status = "COMPLETED"
              AND dn.verification_status = "VERIFIED"
            ORDER BY dn.donation_date DESC, dn.created_at DESC, dn.id DESC
        ');
        $stmt->execute(['uid' => $userId]);
        $rows = $stmt->fetchAll();

        return array_map(function($r) {
            return [
                'id' => $r['donation_code'],
                'numericId' => (int)$r['id'],
                'requestId' => $r['request_id'] ? (int)$r['request_id'] : null,
                'requestCode' => $r['request_code'] ?? null,
                'recipientName' => $r['recipient_name'] ?? null,
                'date' => date('d M Y', strtotime($r['donation_date'])),
                'isoDate' => $r['donation_date'],
                'facilityName' => $r['facility_name'],
                'type' => $r['donation_type'],
                'units' => (int)$r['units'],
                'sourceTag' => $r['source_tag'],
                'verified' => (bool)$r['verified'],
                'completionStatus' => $r['completion_status'] ?? 'COMPLETED',
                'verificationStatus' => $r['verification_status'] ?? 'VERIFIED',
                'verifiedAt' => $r['verified_at'] ?? null,
                'hasFeedback' => !empty($r['feedback_id']),
                'feedback' => !empty($r['feedback_id']) ? [
                    'rating' => (int)$r['feedback_rating'],
                    'sentiment' => $r['feedback_sentiment'],
                    'comment' => $r['feedback_comment'] ?? ''
                ] : null
            ];
        }, $rows);
    }

    /**
     * Format human-readable elapsed time from a real YYYY-MM-DD date.
     */
    public static function formatTimeSince(?string $isoDate): ?string {
        if (empty($isoDate)) {
            return null;
        }
        try {
            $d1 = new DateTime($isoDate);
            $d2 = new DateTime('today');
            if ($d1 > $d2) {
                return 'Today';
            }
            $diff = $d1->diff($d2);
            if ($diff->y > 0) {
                return $diff->y === 1 ? '1 year ago' : "{$diff->y} years ago";
            }
            if ($diff->m > 0) {
                return $diff->m === 1 ? '1 month ago' : "{$diff->m} months ago";
            }
            if ($diff->d === 0) {
                return 'Today';
            }
            return $diff->d === 1 ? '1 day ago' : "{$diff->d} days ago";
        } catch (Throwable $e) {
            return null;
        }
    }

    /**
     * Return full verified donation stats, verified history, and separate unverified self-reports.
     */
    public function getDetailedStatsForUser(int $userId): array {
        $history = $this->getForUser($userId);
        $total = count($history);
        $lastIso = $total > 0 ? $history[0]['isoDate'] : null;
        $firstIso = $total > 0 ? $history[$total - 1]['isoDate'] : null;

        $stmtUnv = $this->db->prepare('
            SELECT * FROM donations
            WHERE donor_id = :uid AND verification_status != "VERIFIED"
            ORDER BY donation_date DESC, id DESC
        ');
        $stmtUnv->execute(['uid' => $userId]);
        $unverified = array_map(function($r) {
            return [
                'id' => $r['donation_code'],
                'date' => date('d M Y', strtotime($r['donation_date'])),
                'isoDate' => $r['donation_date'],
                'facilityName' => $r['facility_name'],
                'type' => $r['donation_type'],
                'units' => (int)$r['units'],
                'sourceTag' => $r['source_tag'],
                'verified' => false,
                'verificationStatus' => $r['verification_status']
            ];
        }, $stmtUnv->fetchAll());

        return [
            'totalCount' => $total,
            'totalDonations' => $total,
            'lastDonation' => $lastIso ? date('d M Y', strtotime($lastIso)) : null,
            'lastDonationIso' => $lastIso,
            'firstDonation' => $firstIso ? date('d M Y', strtotime($firstIso)) : null,
            'timeSinceLastDonation' => self::formatTimeSince($lastIso),
            'donorStatus' => $total > 0 ? 'Verified Donor' : 'New Donor',
            'history' => $history,
            'unverifiedHistory' => $unverified
        ];
    }

    /**
     * Get the donor's latest verified completed donation date and days elapsed.
     */
    public function getLatestVerifiedForUser(int $userId): ?array {
        $stmt = $this->db->prepare('
            SELECT donation_code, donation_date, facility_name
            FROM donations
            WHERE donor_id = :uid
              AND completion_status = "COMPLETED"
              AND verification_status = "VERIFIED"
            ORDER BY donation_date DESC, id DESC
            LIMIT 1
        ');
        $stmt->execute(['uid' => $userId]);
        $row = $stmt->fetch();
        if (!$row || empty($row['donation_date'])) {
            return null;
        }

        $donationTs = strtotime($row['donation_date']);
        $daysAgo = max(0, (int)floor((time() - $donationTs) / (60 * 60 * 24)));

        return [
            'id' => $row['donation_code'],
            'isoDate' => $row['donation_date'],
            'formattedDate' => date('d M Y', $donationTs),
            'daysAgo' => $daysAgo,
            'facilityName' => $row['facility_name']
        ];
    }

    /**
     * Record a verified completed donation from a fulfilled blood request.
     * Prevents duplicate records for the same request_id and logs an audit trail.
     */
    public function createFromFulfilledRequest(
        int $requestId,
        int $donorId,
        int $recipientId,
        string $facilityName,
        string $bloodGroup,
        int $units,
        int $verifiedBy
    ): ?array {
        // Prevent duplicate donation records for the same completed request
        $dupStmt = $this->db->prepare('SELECT id, donation_code FROM donations WHERE request_id = :rid LIMIT 1');
        $dupStmt->execute(['rid' => $requestId]);
        $existing = $dupStmt->fetch();
        if ($existing) {
            return null;
        }

        $code = 'don_' . strtoupper(substr(md5($requestId . '_' . $donorId . '_' . time()), 0, 8));
        $today = date('Y-m-d');

        $stmt = $this->db->prepare('
            INSERT INTO donations (
                donation_code, donor_id, request_id, recipient_id, facility_name, blood_group, units,
                donation_type, donation_date, completion_status, verification_status,
                donor_confirmed_at, recipient_confirmed_at, verified_by, verified_at,
                source_tag, verified, created_at
            ) VALUES (
                :code, :donor_id, :request_id, :recipient_id, :facility, :bgroup, :units,
                "Whole blood", :ddate, "COMPLETED", "VERIFIED",
                NOW(), NOW(), :verified_by, NOW(),
                "Verified Donation", 1, NOW()
            )
        ');
        $stmt->execute([
            'code' => $code,
            'donor_id' => $donorId,
            'request_id' => $requestId,
            'recipient_id' => $recipientId,
            'facility' => $facilityName,
            'bgroup' => $bloodGroup,
            'units' => max(1, $units),
            'ddate' => $today,
            'verified_by' => $verifiedBy
        ]);

        $donationId = (int)$this->db->lastInsertId();

        // Update donor's last_donation_date ONLY after verified completion
        $this->db->prepare('UPDATE users SET last_donation_date = :ddate WHERE id = :uid')
                 ->execute(['ddate' => $today, 'uid' => $donorId]);
        $this->db->prepare('UPDATE donors SET last_donation_date = :ddate WHERE user_id = :uid')
                 ->execute(['ddate' => $today, 'uid' => $donorId]);

        // Write audit trail
        $this->db->prepare('
            INSERT INTO donation_audit_logs (donation_id, request_id, actor_id, action, previous_status, new_status, notes, created_at)
            VALUES (:did, :rid, :actor, "VERIFIED_COMPLETION", "ACCEPTED", "VERIFIED", "Donation completed and verified upon request fulfillment.", NOW())
        ')->execute([
            'did' => $donationId,
            'rid' => $requestId,
            'actor' => $verifiedBy
        ]);

        return [
            'id' => $code,
            'date' => date('d M Y', strtotime($today)),
            'facilityName' => $facilityName,
            'type' => 'Whole blood',
            'units' => max(1, $units),
            'sourceTag' => 'Verified Donation',
            'verified' => true
        ];
    }

    /**
     * Self-reported entries remain UNVERIFIED and do not overwrite verified last_donation_date.
     */
    public function create(int $userId, array $data): array {
        $code = 'rec' . mt_rand(100, 999);
        $date = $data['date'] ?? date('Y-m-d');
        $facility = $data['facilityName'] ?? 'Blood Bank';
        $type = $data['type'] ?? 'Whole blood';
        $units = (int)($data['units'] ?? 1);
        $bloodGroup = $data['blood_group'] ?? 'O+';
        $sourceTag = 'Unverified Self-Report';

        $stmt = $this->db->prepare('
            INSERT INTO donations (
                donation_code, donor_id, facility_name, blood_group, units,
                donation_type, donation_date, completion_status, verification_status,
                source_tag, verified, created_at
            ) VALUES (
                :code, :uid, :facility, :bgroup, :units,
                :type, :ddate, "COMPLETED", "UNVERIFIED",
                :source, 0, NOW()
            )
        ');
        $stmt->execute([
            'code' => $code,
            'uid' => $userId,
            'facility' => $facility,
            'bgroup' => $bloodGroup,
            'units' => $units,
            'type' => $type,
            'ddate' => $date,
            'source' => $sourceTag
        ]);

        return [
            'id' => $code,
            'date' => date('d M Y', strtotime($date)),
            'facilityName' => $facility,
            'type' => $type,
            'units' => $units,
            'sourceTag' => $sourceTag,
            'verified' => false
        ];
    }
}
