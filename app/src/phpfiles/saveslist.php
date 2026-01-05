<?php
/**
 * Get saved scholarships for a student
 * Enhanced version with full details
 */
require("db.php");

$student_id = isset($_GET['student_id']) ? intval($_GET['student_id']) : 0;

if (!$student_id) {
    echo json_encode(["status" => "error", "message" => "Student ID required"]);
    exit;
}

$sql = "SELECT s.scholarship_id, s.name, s.provider, s.amount, s.deadline, s.description,
               s.category, s.income_range, s.parent_job_type, s.education_level,
               s.eligibility_criteria, s.benefits, s.documents_required, s.application_process,
               s.apply_url, s.source, s.last_updated,
               ss.saved_at
        FROM saved_scholarships ss
        JOIN scholarships s ON ss.scholarship_id = s.scholarship_id
        WHERE ss.student_id = $student_id AND s.is_active = 1
        ORDER BY ss.saved_at DESC";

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
            "is_saved" => true,
            "saved_at" => $row['saved_at']
        ];
    }
}

echo json_encode([
    "status" => "success",
    "count" => count($scholarships),
    "data" => $scholarships
]);

$conn->close();