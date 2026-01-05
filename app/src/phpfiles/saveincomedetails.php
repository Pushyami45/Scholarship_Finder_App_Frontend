<?php
require("db.php");

$student_id = $_POST['student_id'] ?? '';
$income_range = $_POST['income_range'] ?? '';

if (!$student_id || !$income_range) {
    echo json_encode(["status"=>"error","message"=>"All fields required"]);
    exit;
}

// Check if details exist
$check_query = "SELECT id FROM income_details WHERE student_id = $student_id";
$check = $conn->query($check_query);

// Self-healing: If unknown column error, drop and recreate table
if (!$check && stripos($conn->error, "Unknown column") !== false) {
    $conn->query("DROP TABLE IF EXISTS income_details");
    
    $conn->query("CREATE TABLE IF NOT EXISTS income_details (
        id INT AUTO_INCREMENT PRIMARY KEY,
        student_id INT NOT NULL,
        income_range VARCHAR(50),
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        UNIQUE KEY unique_student (student_id)
    )");
    
    // Retry check
    $check = $conn->query($check_query);
}

if ($check->num_rows > 0) {
    $stmt = $conn->prepare("UPDATE income_details SET income_range=? WHERE student_id=?");
    $stmt->bind_param("si", $income_range, $student_id);
} else {
    $stmt = $conn->prepare("INSERT INTO income_details (student_id, income_range) VALUES (?, ?)");
    $stmt->bind_param("is", $student_id, $income_range);
}

if($stmt->execute()){
    $conn->query("UPDATE students SET income_completed = 1 WHERE student_id = $student_id");
    echo json_encode(["status"=>"success","message"=>"Income details saved successfully"]);
} else {
    echo json_encode(["status"=>"error","message"=>"Failed to save details: " . $stmt->error]);
}

$stmt->close();
$conn->close();
?>