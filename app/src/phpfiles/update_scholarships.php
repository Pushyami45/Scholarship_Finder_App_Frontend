<?php
/**
 * Cron script to update scholarship data
 * Run this daily via cron: 0 2 * * * php /path/to/update_scholarships.php
 */
require("db.php");

$log = [];
$now = date('Y-m-d H:i:s');

$log[] = "[$now] Starting scholarship update...";

// 1. Mark expired scholarships as inactive
$expiredResult = $conn->query("UPDATE scholarships SET is_active = FALSE WHERE deadline < CURDATE() AND is_active = TRUE");
$expiredCount = $conn->affected_rows;
$log[] = "Marked $expiredCount expired scholarships as inactive";

// 2. Update last_updated timestamp for record keeping
$conn->query("UPDATE scholarships SET last_updated = NOW() WHERE is_active = TRUE");

// 3. Log summary
$activeCount = $conn->query("SELECT COUNT(*) as c FROM scholarships WHERE is_active = TRUE")->fetch_assoc()['c'];
$totalCount = $conn->query("SELECT COUNT(*) as c FROM scholarships")->fetch_assoc()['c'];

$log[] = "Active scholarships: $activeCount / $totalCount total";
$log[] = "[$now] Update complete";

// Output for cron log
foreach ($log as $line) {
    echo $line . "\n";
}

// Optional: Save to log file
file_put_contents('scholarship_update.log', implode("\n", $log) . "\n\n", FILE_APPEND);

$conn->close();

// Return JSON if called via API
if (isset($_GET['api'])) {
    header('Content-Type: application/json');
    echo json_encode([
        "status" => "success",
        "expired_count" => $expiredCount,
        "active_count" => $activeCount,
        "total_count" => $totalCount,
        "timestamp" => $now
    ]);
}
