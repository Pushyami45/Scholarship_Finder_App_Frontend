<?php
require("db.php");

$student_id = isset($_POST['student_id']) ? intval($_POST['student_id']) : 
              (isset($_GET['student_id']) ? intval($_GET['student_id']) : 0);

if (!$student_id) {
    echo json_encode(["status"=>"error","message"=>"Student ID required"]);
    exit;
}

// Get student basic info
$student_query = "SELECT s.name, s.email, s.mobile, s.basic_completed, s.academic_completed, 
    s.parent_completed, s.income_completed, s.category_completed, s.profile_completed
    FROM students s WHERE s.student_id = $student_id";

$student_result = $conn->query($student_query);

if (!$student_result || $student_result->num_rows == 0) {
    echo json_encode(["status"=>"error","message"=>"Student not found"]);
    exit;
}

$student = $student_result->fetch_assoc();

// Get profile details if available
$profile = null;
$profile_result = $conn->query("SELECT * FROM students_profile WHERE student_id = $student_id");
if ($profile_result && $profile_result->num_rows > 0) {
    $profile = $profile_result->fetch_assoc();
}

// Get academic details if available
$academic = null;
$academic_result = $conn->query("SELECT * FROM academic WHERE student_id = $student_id");
if ($academic_result && $academic_result->num_rows > 0) {
    $academic = $academic_result->fetch_assoc();
}

// Get parent details if available
$parent = null;
$parent_result = $conn->query("SELECT * FROM parent_details WHERE student_id = $student_id");
if ($parent_result && $parent_result->num_rows > 0) {
    $parent = $parent_result->fetch_assoc();
}

// Get income details if available
$income = null;
$income_result = $conn->query("SELECT * FROM income_details WHERE student_id = $student_id");
if ($income_result && $income_result->num_rows > 0) {
    $income = $income_result->fetch_assoc();
}

// Get category details if available
$category = null;
$category_result = $conn->query("SELECT * FROM category_details WHERE student_id = $student_id");
if ($category_result && $category_result->num_rows > 0) {
    $category = $category_result->fetch_assoc();
}

// Calculate profile completion percentage
$completion = 0;
if ($student['basic_completed']) $completion += 20;
if ($student['academic_completed']) $completion += 20;
if ($student['parent_completed']) $completion += 20;
if ($student['income_completed']) $completion += 20;
if ($student['category_completed']) $completion += 20;

echo json_encode([
    "status" => "success",
    "data" => [
        "student_id" => $student_id,
        "name" => $student['name'],
        "email" => $student['email'],
        "mobile" => $student['mobile'],
        "profile_completed" => $student['profile_completed'] == 1,
        "completion_percentage" => $completion,
        "sections" => [
            "basic" => [
                "completed" => $student['basic_completed'] == 1,
                "data" => $profile
            ],
            "academic" => [
                "completed" => $student['academic_completed'] == 1,
                "data" => $academic
            ],
            "parent" => [
                "completed" => $student['parent_completed'] == 1,
                "data" => $parent
            ],
            "income" => [
                "completed" => $student['income_completed'] == 1,
                "data" => $income
            ],
            "category" => [
                "completed" => $student['category_completed'] == 1,
                "data" => $category
            ]
        ]
    ]
]);

$conn->close();
?>
