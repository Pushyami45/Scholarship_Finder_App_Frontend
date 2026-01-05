<?php
require("db.php");

$student_id = isset($_POST['student_id']) ? intval($_POST['student_id']) : 0;
$scholarship_id = isset($_POST['scholarship_id']) ? intval($_POST['scholarship_id']) : 0;

if (!$student_id || !$scholarship_id) {
    echo json_encode(["status"=>"error","message"=>"Student ID and Scholarship ID required"]);
    exit;
}

$stmt = $conn->prepare("INSERT INTO saved_scholarships (student_id, scholarship_id) VALUES (?, ?)");
$stmt->bind_param("ii", $student_id, $scholarship_id);

if($stmt->execute()){
    echo json_encode(["status"=>"success","message"=>"Scholarship saved successfully"]);
} else {
    if($conn->errno == 1062) {
        echo json_encode(["status"=>"error","message"=>"Already saved"]);
    } else {
        echo json_encode(["status"=>"error","message"=>"Failed to save: " . $stmt->error]);
    }
}

$stmt->close();
$conn->close();
?>