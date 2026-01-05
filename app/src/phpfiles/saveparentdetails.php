<?php
require("db.php");

$student_id = $_POST['student_id'] ?? '';
$parent_job_type = $_POST['parent_job_type'] ?? '';
$occupation = $_POST['occupation'] ?? '';

if (!$student_id || !$parent_job_type || !$occupation) {
    echo json_encode(["status"=>"error","message"=>"All fields required"]);
    exit;
}

// Check if details exist
$check_query = "SELECT id FROM parent_details WHERE student_id = $student_id";
$check = $conn->query($check_query);

// Self-healing: If unknown column error, drop and recreate table
if (!$check && stripos($conn->error, "Unknown column") !== false) {
    $conn->query("DROP TABLE IF EXISTS parent_details");
    
    $conn->query("CREATE TABLE IF NOT EXISTS parent_details (
        id INT AUTO_INCREMENT PRIMARY KEY,
        student_id INT NOT NULL,
        parent_job_type VARCHAR(50),
        occupation VARCHAR(100),
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        UNIQUE KEY unique_student (student_id)
    )");
    
    // Retry check
    $check = $conn->query($check_query);
}

if ($check->num_rows > 0) {
    $stmt = $conn->prepare("UPDATE parent_details SET parent_job_type=?, occupation=? WHERE student_id=?");
    $stmt->bind_param("ssi", $parent_job_type, $occupation, $student_id);
} else {
    $stmt = $conn->prepare("INSERT INTO parent_details (student_id, parent_job_type, occupation) VALUES (?, ?, ?)");
    $stmt->bind_param("iss", $student_id, $parent_job_type, $occupation);
}

if($stmt->execute()){
    $conn->query("UPDATE students SET parent_completed = 1 WHERE student_id = $student_id");
    echo json_encode(["status"=>"success","message"=>"Parent details saved successfully"]);
} else {
    echo json_encode(["status"=>"error","message"=>"Failed to save details: " . $stmt->error]);
}

$stmt->close();
$conn->close();
?>