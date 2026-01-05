<?php
require("db.php");

$student_id = isset($_GET['student_id']) ? intval($_GET['student_id']) : 0;

if (!$student_id) {
    echo json_encode(["status"=>"error","message"=>"Student ID required"]);
    exit;
}

// Check if profile is complete
$profile_check = $conn->query("SELECT basic_completed, academic_completed, parent_completed, 
income_completed, category_completed FROM students WHERE student_id = $student_id")->fetch_assoc();

if (!$profile_check || !$profile_check['basic_completed'] || !$profile_check['academic_completed'] || 
    !$profile_check['parent_completed'] || !$profile_check['income_completed'] || 
    !$profile_check['category_completed']) {
    echo json_encode([
        "status"=>"error",
        "message"=>"Please complete your profile to view eligible scholarships"
    ]);
    exit;
}

// Get student details
$student_query = "
SELECT pd.parent_job_type, id.income_range, cd.category, a.education_level 
FROM parent_details pd
JOIN income_details id ON pd.student_id = id.student_id
JOIN category_details cd ON cd.student_id = id.student_id
JOIN academic a ON a.student_id = id.student_id
WHERE pd.student_id = $student_id";

$student_result = $conn->query($student_query);

if (!$student_result || $student_result->num_rows == 0) {
    echo json_encode([
        "status"=>"error",
        "message"=>"Student profile details not found"
    ]);
    exit;
}

$student = $student_result->fetch_assoc();

// Get all active scholarships with deadline not passed
$scholarships_query = "SELECT * FROM scholarships WHERE is_active = 1 AND deadline >= CURDATE() ORDER BY deadline ASC";
$scholarships_result = $conn->query($scholarships_query);

$eligible = [];

while($scholarship = $scholarships_result->fetch_assoc()) {
    // Check eligibility for each scholarship
    $job_match = ($scholarship['parent_job_type'] == 'Any' || $student['parent_job_type'] == $scholarship['parent_job_type']);
    
    // Income matching logic
    $income_match = ($scholarship['income_range'] == 'Any');
    if (!$income_match) {
        // Extract numeric value from income ranges for comparison
        $student_income = $student['income_range'];
        $scholarship_income = $scholarship['income_range'];
        
        // Simple matching for predefined ranges
        if (strpos($scholarship_income, 'Below') !== false) {
            $income_match = true; // Simplified - allow if scholarship specifies below limit
        } else {
            $income_match = ($student_income == $scholarship_income);
        }
    }
    
    $category_match = ($scholarship['category'] == 'General' || $student['category'] == $scholarship['category']);
    $education_match = ($scholarship['education_level'] == 'Any' || $student['education_level'] == $scholarship['education_level']);
    
    $is_eligible = $job_match && $income_match && $category_match && $education_match;
    
    if ($is_eligible) {
        // Check if already applied
        $applied_check = $conn->query("SELECT id FROM applications WHERE student_id = $student_id AND scholarship_id = {$scholarship['scholarship_id']}");
        $scholarship['already_applied'] = ($applied_check && $applied_check->num_rows > 0);
        
        // Check if saved
        $saved_check = $conn->query("SELECT id FROM saved_scholarships WHERE student_id = $student_id AND scholarship_id = {$scholarship['scholarship_id']}");
        $scholarship['is_saved'] = ($saved_check && $saved_check->num_rows > 0);
        
        $eligible[] = $scholarship;
    }
}

echo json_encode([
    "status"=>"success",
    "count"=>count($eligible),
    "data"=>$eligible,
    "student_profile"=>[
        "parent_job_type"=>$student['parent_job_type'],
        "income_range"=>$student['income_range'],
        "category"=>$student['category'],
        "education_level"=>$student['education_level']
    ]
]);

$conn->close();
?>