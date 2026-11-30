<?php
/**
 * Cron Job: Radius Escalation Service
 * Runs periodically (e.g. every 5 minutes via cron/task scheduler)
 * Automatically widens search radius for pending emergency requests:
 * 1 km -> 3 km -> 5 km -> 10 km if not yet accepted.
 */

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../services/GeofenceService.php';

$db = Database::getConnection();
$geofenceService = new GeofenceService();

echo "[" . date('Y-m-d H:i:s') . "] Starting Radius Escalation Cron...\n";

// Find pending requests older than 5 minutes that have not reached max radius (10 km)
$stmt = $db->query("
    SELECT id, request_code, recipient_id, blood_group, alert_radius_km, hospital_name, created_at,
           TIMESTAMPDIFF(MINUTE, created_at, NOW()) as age_minutes
    FROM blood_requests
    WHERE status = 'PENDING'
      AND alert_radius_km < 10.0
");

$requests = $stmt->fetchAll();

foreach ($requests as $req) {
    $currentRadius = (float)$req['alert_radius_km'];
    $ageMinutes = (int)$req['age_minutes'];
    $newRadius = $currentRadius;

    if ($currentRadius <= 1.5 && $ageMinutes >= 5) {
        $newRadius = 3.0;
    } elseif ($currentRadius <= 3.5 && $ageMinutes >= 10) {
        $newRadius = 5.0;
    } elseif ($currentRadius <= 5.5 && $ageMinutes >= 15) {
        $newRadius = 10.0;
    }

    if ($newRadius > $currentRadius) {
        echo "  - Escalating Request #{$req['request_code']} ({$req['hospital_name']}) from {$currentRadius} km to {$newRadius} km (age: {$ageMinutes}m)\n";
        $result = $geofenceService->notifyDonorsInRange((int)$req['id'], $newRadius);
        echo "    Notified {$result['donors_notified']} new donors.\n";
    }
}

echo "[" . date('Y-m-d H:i:s') . "] Radius Escalation Cron Completed.\n";

