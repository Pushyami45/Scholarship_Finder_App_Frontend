<?php
header('Content-Type: application/json');
require("db.php");

$student_id = $_POST['student_id'] ?? '';
$full_name = $_POST['full_name'] ?? '';
$age = $_POST['age'] ?? '';
$dob = $_POST['dob'] ?? $age; // Use age as dob if dob not provided
$gender = $_POST['gender'] ?? '';
$state = $_POST['state'] ?? '';
$district = $_POST['district'] ?? '';
$address = $_POST['address'] ?? '';

if (!$student_id || (!$dob && !$age) || !$gender || !$state) {
    echo json_encode(["status"=>"error","message"=>"Required fields missing"]);
    exit;
}

// Create table if not exists
$conn->query("CREATE TABLE IF NOT EXISTS students_profile (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    full_name VARCHAR(100),
    age VARCHAR(10),
    dob VARCHAR(50),
    gender VARCHAR(20),
    state VARCHAR(100),
    district VARCHAR(100),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_student (student_id)
)");

// Check if profile exists
$check_query = "SELECT id FROM students_profile WHERE student_id = $student_id";
$check = $conn->query($check_query);

// Self-healing: If unknown column error, drop and recreate table
if (!$check && stripos($conn->error, "Unknown column") !== false) {
    $conn->query("DROP TABLE IF EXISTS students_profile");
    
    $conn->query("CREATE TABLE IF NOT EXISTS students_profile (
        id INT AUTO_INCREMENT PRIMARY KEY,
        student_id INT NOT NULL,
        full_name VARCHAR(100),
        age VARCHAR(10),
        dob VARCHAR(50),
        gender VARCHAR(20),
        state VARCHAR(100),
        district VARCHAR(100),
        address TEXT,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        UNIQUE KEY unique_student (student_id)
    )");
    
    // Retry check
    $check = $conn->query($check_query);
}

if ($check && $check->num_rows > 0) {
    // Update existing profile
    $stmt = $conn->prepare("UPDATE students_profile SET full_name=?, age=?, dob=?, gender=?, state=?, district=?, address=? WHERE student_id=?");
    if ($stmt) {
        $stmt->bind_param("sssssssi", $full_name, $age, $dob, $gender, $state, $district, $address, $student_id);
    }
} else {
    // Insert new profile
    $stmt = $conn->prepare("INSERT INTO students_profile (student_id, full_name, age, dob, gender, state, district, address) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
    if ($stmt) {
        $stmt->bind_param("isssssss", $student_id, $full_name, $age, $dob, $gender, $state, $district, $address);
    }
}

if (!$stmt) {
    echo json_encode(["status"=>"error","message"=>"Database error: " . $conn->error]);
    exit;
}

if($stmt->execute()){
    $conn->query("UPDATE students SET basic_completed = 1 WHERE student_id = $student_id");
    echo json_encode(["status"=>"success","message"=>"Basic profile saved successfully"]);
} else {
    echo json_encode(["status"=>"error","message"=>"Failed to save profile: " . $stmt->error]);
}

$stmt->close();
$conn->close();
?>