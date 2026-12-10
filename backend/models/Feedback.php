<?php
/**
 * Donor Feedback & NLP Sentiment Model
 * Blood Donor Finder
 */

require_once __DIR__ . '/../config/database.php';

class Feedback {
    private PDO $db;

    public function __construct() {
        $this->db = Database::getConnection();
    }

    /**
     * Analyze comment sentiment via FastAPI /sentiment with deterministic PHP fallback.
     *
     * @return array{sentiment: string, confidence: float}
     */
    public function analyzeSentiment(string $comment, int $rating): array {
        $aiBase = rtrim((string)(getenv('AI_SERVICE_URL') ?: 'http://127.0.0.1:8000'), '/');
        if ($aiBase !== '' && function_exists('curl_init')) {
            $ch = curl_init("{$aiBase}/sentiment");
            curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
            curl_setopt($ch, CURLOPT_POST, true);
            curl_setopt($ch, CURLOPT_TIMEOUT, 3);
            curl_setopt($ch, CURLOPT_CONNECTTIMEOUT, 2);
            curl_setopt($ch, CURLOPT_HTTPHEADER, ['Content-Type: application/json', 'Accept: application/json']);
            curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode(['comment' => $comment, 'rating' => $rating]));
            $raw = @curl_exec($ch);
            $code = (int)curl_getinfo($ch, CURLINFO_HTTP_CODE);
            curl_close($ch);
            if ($code === 200 && $raw) {
                $decoded = json_decode($raw, true);
                if (!empty($decoded['sentiment']) && in_array($decoded['sentiment'], ['POSITIVE', 'NEGATIVE', 'NEUTRAL'], true)) {
                    return [
                        'sentiment' => $decoded['sentiment'],
                        'confidence' => (float)($decoded['confidence'] ?? 0.75)
                    ];
                }
            }
        }

        // Deterministic PHP NLP fallback
        $pos = ['thank', 'thanks', 'thankful', 'grateful', 'kind', 'helpful', 'fast', 'quick', 'prompt', 'polite', 'respectful', 'caring', 'professional', 'saved', 'lifesaver', 'amazing', 'great', 'excellent', 'wonderful', 'good', 'best', 'responsive', 'cooperative', 'supportive', 'friendly', 'punctual', 'gentle', 'smooth', 'hero', 'timely', 'reliable'];
        $neg = ['rude', 'late', 'delayed', 'unresponsive', 'refused', 'cancelled', 'canceled', 'bad', 'worst', 'terrible', 'horrible', 'awful', 'poor', 'unhelpful', 'arrogant', 'dishonest', 'fake', 'scam', 'money', 'demanded', 'harassed', 'aggressive', 'disappointed', 'ignored', 'slow', 'misleading', 'problem', 'angry', 'unprofessional', 'never'];
        $negations = ['not', 'no', 'never', 'hardly', 'barely', "didn't", "wasn't", "isn't"];

        $tokens = preg_split('/[^a-z0-9\'-]+/', strtolower($comment), -1, PREG_SPLIT_NO_EMPTY);
        $score = 0.0;
        foreach ($tokens as $i => $tok) {
            $negated = ($i > 0 && in_array($tokens[$i - 1], $negations, true));
            if (in_array($tok, $pos, true)) {
                $score += ($negated ? -1.0 : 1.0);
            } elseif (in_array($tok, $neg, true)) {
                $score += ($negated ? 0.5 : -1.2);
            }
        }
        if (abs($score) < 0.4) {
            if ($rating >= 4) $score += 0.8;
            elseif ($rating <= 2) $score -= 0.8;
        }
        if ($score >= 0.5) return ['sentiment' => 'POSITIVE', 'confidence' => 0.8];
        if ($score <= -0.5) return ['sentiment' => 'NEGATIVE', 'confidence' => 0.8];
        return ['sentiment' => 'NEUTRAL', 'confidence' => 0.7];
    }

    /**
     * Submit feedback for a verified completed donation.
     */
    public function submitForDonation(int $recipientId, string $idOrCode, int $rating, string $comment): array {
        if ($rating < 1 || $rating > 5) {
            return ['ok' => false, 'code' => 422, 'message' => 'Rating must be between 1 and 5 stars.'];
        }

        // Resolve by donation numeric id, donation_code, request_id, or request_code
        $stmt = $this->db->prepare('
            SELECT dn.*, br.request_code
            FROM donations dn
            LEFT JOIN blood_requests br ON br.id = dn.request_id
            WHERE (dn.donation_code = :c1 OR br.request_code = :c2 OR dn.id = :num1 OR dn.request_id = :num2)
            LIMIT 1
        ');
        $num = is_numeric($idOrCode) ? (int)$idOrCode : 0;
        $stmt->execute(['c1' => $idOrCode, 'c2' => $idOrCode, 'num1' => $num, 'num2' => $num]);
        $donation = $stmt->fetch();

        if (!$donation) {
            return ['ok' => false, 'code' => 404, 'message' => 'Verified donation record not found.'];
        }
        if (strtoupper((string)$donation['verification_status']) !== 'VERIFIED' || strtoupper((string)$donation['completion_status']) !== 'COMPLETED') {
            return ['ok' => false, 'code' => 422, 'message' => 'Feedback can only be submitted after the donation is completed and verified.'];
        }
        if ((int)$donation['recipient_id'] !== $recipientId) {
            return ['ok' => false, 'code' => 403, 'message' => 'Only the recipient of this donation can submit feedback.'];
        }

        $dup = $this->db->prepare('SELECT id FROM donor_feedback WHERE donation_id = :did LIMIT 1');
        $dup->execute(['did' => (int)$donation['id']]);
        if ($dup->fetch()) {
            return ['ok' => false, 'code' => 409, 'message' => 'Feedback has already been submitted for this donation.'];
        }

        $nlp = $this->analyzeSentiment($comment, $rating);

        $ins = $this->db->prepare('
            INSERT INTO donor_feedback (
                donation_id, request_id, donor_id, recipient_id,
                rating, comment, sentiment, sentiment_confidence, created_at
            ) VALUES (
                :did, :rid, :donor_id, :recip_id,
                :rating, :comment, :sentiment, :conf, NOW()
            )
        ');
        $ins->execute([
            'did' => (int)$donation['id'],
            'rid' => $donation['request_id'] ? (int)$donation['request_id'] : null,
            'donor_id' => (int)$donation['donor_id'],
            'recip_id' => $recipientId,
            'rating' => $rating,
            'comment' => trim($comment),
            'sentiment' => $nlp['sentiment'],
            'conf' => $nlp['confidence']
        ]);

        return [
            'ok' => true,
            'feedback' => [
                'id' => (int)$this->db->lastInsertId(),
                'donationId' => (int)$donation['id'],
                'donationCode' => $donation['donation_code'],
                'donorId' => (int)$donation['donor_id'],
                'rating' => $rating,
                'comment' => trim($comment),
                'sentiment' => $nlp['sentiment'],
                'confidence' => $nlp['confidence']
            ],
            'donorStats' => $this->getStatsForDonor((int)$donation['donor_id'])
        ];
    }

    /**
     * Get genuine feedback percentages, average rating, and recent comments for a donor.
     * Neutral feedback is excluded from Positive/Negative percentage calculations.
     */
    public function getStatsForDonor(int $donorId): array {
        $stmt = $this->db->prepare('
            SELECT df.*, u.full_name as recipient_name, dn.donation_date, dn.donation_code, br.request_code
            FROM donor_feedback df
            INNER JOIN users u ON u.id = df.recipient_id
            INNER JOIN donations dn ON dn.id = df.donation_id
            LEFT JOIN blood_requests br ON br.id = df.request_id
            WHERE df.donor_id = :did
            ORDER BY df.created_at DESC, df.id DESC
        ');
        $stmt->execute(['did' => $donorId]);
        $rows = $stmt->fetchAll();

        $pos = 0;
        $neg = 0;
        $neu = 0;
        $ratingSum = 0;

        $comments = [];
        foreach ($rows as $r) {
            $sent = strtoupper((string)$r['sentiment']);
            if ($sent === 'POSITIVE') $pos++;
            elseif ($sent === 'NEGATIVE') $neg++;
            else $neu++;
            $ratingSum += (int)$r['rating'];

            $comments[] = [
                'id' => (int)$r['id'],
                'donationCode' => $r['donation_code'],
                'requestCode' => $r['request_code'] ?? null,
                'recipientName' => $r['recipient_name'],
                'rating' => (int)$r['rating'],
                'comment' => $r['comment'] ?? '',
                'sentiment' => $sent,
                'donationDate' => !empty($r['donation_date']) ? date('d M Y', strtotime($r['donation_date'])) : null,
                'createdAt' => date('d M Y', strtotime($r['created_at']))
            ];
        }

        $totalFeedback = count($rows);
        $totalClassified = $pos + $neg; // Neutral excluded per specification
        $posPct = $totalClassified > 0 ? round(($pos / $totalClassified) * 100, 1) : 0.0;
        $negPct = $totalClassified > 0 ? round(($neg / $totalClassified) * 100, 1) : 0.0;
        $avgRating = $totalFeedback > 0 ? round($ratingSum / $totalFeedback, 2) : 0.0;

        return [
            'donorId' => $donorId,
            'positiveCount' => $pos,
            'negativeCount' => $neg,
            'neutralCount' => $neu,
            'totalClassifiedCount' => $totalClassified,
            'totalFeedbackCount' => $totalFeedback,
            'positivePercentage' => $posPct,
            'negativePercentage' => $negPct,
            'averageRating' => $avgRating,
            'recentComments' => $comments
        ];
    }
}
