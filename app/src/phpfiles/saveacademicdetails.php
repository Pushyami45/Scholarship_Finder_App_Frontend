<?php
require("db.php");

$student_id = $_POST['student_id'] ?? '';
$education_level = $_POST['education_level'] ?? '';
$college = $_POST['college'] ?? '';
$course = $_POST['course'] ?? '';
$year = $_POST['year'] ?? '';
$percentage = $_POST['percentage'] ?? '';

if (!$student_id || !$education_level || !$college || !$course || !$year) {
    echo json_encode(["status"=>"error","message"=>"All fields required"]);
    exit;
}

// Check if details exist
$check_query = "SELECT id FROM academic WHERE student_id = $student_id";
$check = $conn->query($check_query);

// Self-healing: If unknown column error, drop and recreate table
if (!$check && stripos($conn->error, "Unknown column") !== false) {
    $conn->query("DROP TABLE IF EXISTS academic");
    
    $conn->query("CREATE TABLE IF NOT EXISTS academic (
        id INT AUTO_INCREMENT PRIMARY KEY,
        student_id INT NOT NULL,
        education_level VARCHAR(50),
        college VARCHAR(200),
        course VARCHAR(100),
        year VARCHAR(20),
        percentage VARCHAR(10),
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        UNIQUE KEY unique_student (student_id)
    )");
    
    // Retry check
    $check = $conn->query($check_query);
}

if ($check->num_rows > 0) {
    $stmt = $conn->prepare("UPDATE academic SET education_level=?, college=?, course=?, year=?, percentage=? WHERE student_id=?");
    $stmt->bind_param("sssssi", $education_level, $college, $course, $year, $percentage, $student_id);
} else {
    $stmt = $conn->prepare("INSERT INTO academic (student_id, education_level, college, course, year, percentage) VALUES (?, ?, ?, ?, ?, ?)");
    $stmt->bind_param("isssss", $student_id, $education_level, $college, $course, $year, $percentage);
}

if($stmt->execute()){
    $conn->query("UPDATE students SET academic_completed = 1 WHERE student_id = $student_id");
    echo json_encode(["status"=>"success","message"=>"Academic details saved successfully"]);
} else {
    echo json_encode(["status"=>"error","message"=>"Failed to save details: " . $stmt->error]);
}

$stmt->close();
$conn->close();
?>