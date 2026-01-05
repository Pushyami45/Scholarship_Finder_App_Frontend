<?php
/**
 * Get scholarship details by ID
 * Enhanced version with all fields
 */
require("db.php");

$scholarship_id = isset($_GET['scholarship_id']) ? intval($_GET['scholarship_id']) : 0;

if (!$scholarship_id) {
    echo json_encode(["status" => "error", "message" => "Scholarship ID required"]);
    exit;
}

// Increment view count
$conn->query("UPDATE scholarships SET view_count = COALESCE(view_count, 0) + 1 WHERE scholarship_id = $scholarship_id");

$sql = "SELECT * FROM scholarships WHERE scholarship_id = $scholarship_id";
$result = $conn->query($sql);

if (!$result || $result->num_rows == 0) {
    echo json_encode(["status" => "error", "message" => "Scholarship not found"]);
    exit;
}

$row = $result->fetch_assoc();

$scholarship = [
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
    "contact_info" => $row['contact_info'] ?? '',
    "apply_url" => $row['apply_url'] ?? $row['application_link'] ?? 'https://scholarships.gov.in/',
    "official_website" => $row['official_website'] ?? '',
    "source" => $row['source'] ?? 'NSP',
    "is_active" => (bool)($row['is_active'] ?? true),
    "last_updated" => $row['last_updated'] ?? null,
    "is_saved" => false,
    "already_applied" => false
];

echo json_encode([
    "status" => "success",
    "data" => [$scholarship]
]);

$conn->close();