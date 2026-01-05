<?php
require("db.php");

$student_id = isset($_POST['student_id']) ? intval($_POST['student_id']) : 0;
$scholarship_id = isset($_POST['scholarship_id']) ? intval($_POST['scholarship_id']) : 0;

if (!$student_id || !$scholarship_id) {
    echo json_encode(["status"=>"error","message"=>"Student ID and Scholarship ID required"]);
    exit;
}

$stmt = $conn->prepare("DELETE FROM saved_scholarships WHERE student_id = ? AND scholarship_id = ?");
$stmt->bind_param("ii", $student_id, $scholarship_id);

if($stmt->execute()){
    if ($stmt->affected_rows > 0) {
        echo json_encode(["status"=>"success","message"=>"Scholarship removed from saved list"]);
    } else {
        echo json_encode(["status"=>"error","message"=>"Scholarship was not in saved list"]);
    }
} else {
    echo json_encode(["status"=>"error","message"=>"Failed to unsave: " . $stmt->error]);
}

$stmt->close();
$conn->close();
?>