<?php
require("db.php");

$student_id = $_POST['student_id'] ?? '';
$category = $_POST['category'] ?? '';

if (!$student_id || !$category) {
    echo json_encode(["status"=>"error","message"=>"All fields required"]);
    exit;
}

// Check if details exist
$check_query = "SELECT id FROM category_details WHERE student_id = $student_id";
$check = $conn->query($check_query);

// Self-healing: If unknown column error, drop and recreate table
if (!$check && stripos($conn->error, "Unknown column") !== false) {
    $conn->query("DROP TABLE IF EXISTS category_details");
    
    $conn->query("CREATE TABLE IF NOT EXISTS category_details (
        id INT AUTO_INCREMENT PRIMARY KEY,
        student_id INT NOT NULL,
        category VARCHAR(50),
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        UNIQUE KEY unique_student (student_id)
    )");
    
    // Retry check
    $check = $conn->query($check_query);
}

if ($check->num_rows > 0) {
    $stmt = $conn->prepare("UPDATE category_details SET category=? WHERE student_id=?");
    $stmt->bind_param("si", $category, $student_id);
} else {
    $stmt = $conn->prepare("INSERT INTO category_details (student_id, category) VALUES (?, ?)");
    $stmt->bind_param("is", $student_id, $category);
}

if($stmt->execute()){
    // Check if all profile sections are complete
    $conn->query("UPDATE students SET category_completed = 1 WHERE student_id = $student_id");
    
    // Update profile_completed if all sections are done
    $conn->query("UPDATE students SET profile_completed = 1 WHERE student_id = $student_id 
        AND basic_completed = 1 AND academic_completed = 1 AND parent_completed = 1 
        AND income_completed = 1 AND category_completed = 1");
    
    echo json_encode(["status"=>"success","message"=>"Category details saved successfully"]);
} else {
    echo json_encode(["status"=>"error","message"=>"Failed to save details: " . $stmt->error]);
}

$stmt->close();
$conn->close();
?>