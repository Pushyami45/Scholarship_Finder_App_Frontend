<?php
/**
 * Get all scholarships with pagination
 * Enhanced version with full field support
 */
require("db.php");

$page = isset($_GET['page']) ? max(1, intval($_GET['page'])) : 1;
$limit = isset($_GET['limit']) ? min(100, max(1, intval($_GET['limit']))) : 20;
$offset = ($page - 1) * $limit;

// Count total active scholarships
$countResult = $conn->query("SELECT COUNT(*) as total FROM scholarships WHERE is_active = 1 AND deadline >= CURDATE()");
$totalCount = $countResult ? $countResult->fetch_assoc()['total'] : 0;

// Get scholarships
$sql = "SELECT scholarship_id, name, provider, amount, deadline, description, 
               category, income_range, parent_job_type, education_level,
               eligibility_criteria, benefits, documents_required, application_process,
               apply_url as apply_url, source, last_updated
        FROM scholarships 
        WHERE is_active = 1 AND deadline >= CURDATE()
        ORDER BY deadline ASC
        LIMIT $limit OFFSET $offset";

$result = $conn->query($sql);

$scholarships = [];

if ($result) {
    while ($row = $result->fetch_assoc()) {
        $scholarships[] = [
            "scholarship_id" => intval($row['scholarship_id']),
            "name" => $row['name'],
            "provider" => $row['provider'] ?? 'Unknown',
            "amount" => $row['amount'] ?? 'Varies',
            "deadline" => $row['deadline'],
            "description" => $row['description'] ?? '',
            "category" => $row['category'] ?? 'General',
            "income_range" => $row['income_range'] ?? 'Any',
            "parent_job_type" => $row['parent_job_type'] ?? 'Any',
            "education_level" => $row['education_level'] ?? 'Any',
            "eligibility_criteria" => $row['eligibility_criteria'] ?? '',
            "benefits" => $row['benefits'] ?? '',
            "documents_required" => $row['documents_required'] ?? '',
            "application_process" => $row['application_process'] ?? '',
            "apply_url" => $row['apply_url'] ?? 'https://scholarships.gov.in/',
            "source" => $row['source'] ?? 'NSP',
            "last_updated" => $row['last_updated'] ?? null,
            "is_saved" => false
        ];
    }
}

echo json_encode([
    "status" => "success",
    "count" => count($scholarships),
    "total" => intval($totalCount),
    "page" => $page,
    "total_pages" => ceil($totalCount / $limit),
    "data" => $scholarships
]);

$conn->close();