<?php
/**
 * Unified REST API for Scholarships
 * Supports: GET all, GET by ID, Search, Filter, Pagination
 */
require("db.php");

header('Content-Type: application/json');

$method = $_SERVER['REQUEST_METHOD'];
$action = $_GET['action'] ?? 'list';

try {
    switch ($action) {
        case 'list':
            getScholarships($conn);
            break;
        case 'details':
            getScholarshipById($conn);
            break;
        case 'eligible':
            getEligibleScholarships($conn);
            break;
        case 'search':
            searchScholarships($conn);
            break;
        case 'filter':
            filterScholarships($conn);
            break;
        case 'trending':
            getTrendingScholarships($conn);
            break;
        default:
            echo json_encode(["status" => "error", "message" => "Invalid action"]);
    }
} catch (Exception $e) {
    echo json_encode(["status" => "error", "message" => $e->getMessage()]);
}

$conn->close();

/**
 * Get all scholarships with pagination
 */
function getScholarships($conn) {
    $page = isset($_GET['page']) ? max(1, intval($_GET['page'])) : 1;
    $limit = isset($_GET['limit']) ? min(100, max(1, intval($_GET['limit']))) : 20;
    $offset = ($page - 1) * $limit;
    
    // Count total
    $countResult = $conn->query("SELECT COUNT(*) as total FROM scholarships WHERE is_active = 1 AND deadline >= CURDATE()");
    $totalCount = $countResult->fetch_assoc()['total'];
    
    // Get scholarships
    $sql = "SELECT scholarship_id, name, provider, amount, deadline, description, 
                   category, income_range, parent_job_type, education_level,
                   eligibility_criteria, documents_required, apply_url,
                   source, last_updated
            FROM scholarships 
            WHERE is_active = 1 AND deadline >= CURDATE()
            ORDER BY deadline ASC
            LIMIT $limit OFFSET $offset";
    
    $result = $conn->query($sql);
    $scholarships = [];
    
    while ($row = $result->fetch_assoc()) {
        $scholarships[] = formatScholarship($row);
    }
    
    echo json_encode([
        "status" => "success",
        "count" => count($scholarships),
        "total" => intval($totalCount),
        "page" => $page,
        "total_pages" => ceil($totalCount / $limit),
        "data" => $scholarships
    ]);
}

/**
 * Get scholarship by ID
 */
function getScholarshipById($conn) {
    $id = isset($_GET['scholarship_id']) ? intval($_GET['scholarship_id']) : 0;
    
    if (!$id) {
        echo json_encode(["status" => "error", "message" => "Scholarship ID required"]);
        return;
    }
    
    // Increment view count
    $conn->query("UPDATE scholarships SET view_count = view_count + 1 WHERE scholarship_id = $id");
    
    $sql = "SELECT * FROM scholarships WHERE scholarship_id = $id";
    $result = $conn->query($sql);
    
    if ($result->num_rows == 0) {
        echo json_encode(["status" => "error", "message" => "Scholarship not found"]);
        return;
    }
    
    $scholarship = formatScholarship($result->fetch_assoc());
    
    echo json_encode([
        "status" => "success",
        "data" => [$scholarship]
    ]);
}

/**
 * Get eligible scholarships for a student
 */
function getEligibleScholarships($conn) {
    $student_id = isset($_GET['student_id']) ? intval($_GET['student_id']) : 0;
    
    if (!$student_id) {
        echo json_encode(["status" => "error", "message" => "Student ID required"]);
        return;
    }
    
    // Check profile completion
    $profileCheck = $conn->query("SELECT basic_completed, academic_completed, parent_completed, 
                                         income_completed, category_completed 
                                  FROM students WHERE student_id = $student_id")->fetch_assoc();
    
    if (!$profileCheck || !$profileCheck['basic_completed'] || !$profileCheck['academic_completed'] || 
        !$profileCheck['parent_completed'] || !$profileCheck['income_completed'] || 
        !$profileCheck['category_completed']) {
        echo json_encode([
            "status" => "error",
            "message" => "Please complete your profile to view eligible scholarships"
        ]);
        return;
    }
    
    // Get student details
    $studentQuery = "
        SELECT sp.gender, pd.parent_job_type, id.income_range, cd.category, a.education_level, a.percentage
        FROM students s
        LEFT JOIN students_profile sp ON sp.student_id = s.student_id
        LEFT JOIN parent_details pd ON pd.student_id = s.student_id
        LEFT JOIN income_details id ON id.student_id = s.student_id
        LEFT JOIN category_details cd ON cd.student_id = s.student_id
        LEFT JOIN academic a ON a.student_id = s.student_id
        WHERE s.student_id = $student_id";
    
    $studentResult = $conn->query($studentQuery);
    
    if (!$studentResult || $studentResult->num_rows == 0) {
        echo json_encode(["status" => "error", "message" => "Student profile not found"]);
        return;
    }
    
    $student = $studentResult->fetch_assoc();
    $studentPercentage = floatval($student['percentage'] ?? 0);
    
    // Get all active scholarships
    $scholarshipsResult = $conn->query("SELECT * FROM scholarships WHERE is_active = 1 AND deadline >= CURDATE() ORDER BY deadline ASC");
    
    $eligible = [];
    
    while ($scholarship = $scholarshipsResult->fetch_assoc()) {
        // Check each eligibility criterion
        
        // 1. Parent Job Type
        $jobMatch = ($scholarship['parent_job_type'] == 'Any' || 
                     strtolower($student['parent_job_type']) == strtolower($scholarship['parent_job_type']));
        
        // 2. Income Range (check if student income is below scholarship limit)
        $incomeMatch = checkIncomeEligibility($student['income_range'], $scholarship['income_range']);
        
        // 3. Category
        $categoryMatch = ($scholarship['category'] == 'General' || 
                          strtolower($student['category']) == strtolower($scholarship['category']) ||
                          ($scholarship['category'] == 'General' && $student['category'] != ''));
        
        // 4. Education Level
        $educationMatch = ($scholarship['education_level'] == 'Any' || 
                           stripos($scholarship['education_level'], $student['education_level']) !== false ||
                           $student['education_level'] == $scholarship['education_level']);
        
        // 5. Minimum Percentage
        $minPercentage = floatval($scholarship['min_percentage'] ?? 0);
        $percentageMatch = ($studentPercentage >= $minPercentage);
        
        // 6. Gender
        $genderMatch = ($scholarship['gender'] == 'Any' || 
                        strtolower($student['gender']) == strtolower($scholarship['gender']));
        
        $isEligible = $jobMatch && $incomeMatch && $categoryMatch && $educationMatch && $percentageMatch && $genderMatch;
        
        if ($isEligible) {
            // Check if saved
            $savedCheck = $conn->query("SELECT id FROM saved_scholarships WHERE student_id = $student_id AND scholarship_id = {$scholarship['scholarship_id']}");
            $scholarship['is_saved'] = ($savedCheck && $savedCheck->num_rows > 0);
            
            // Check if applied
            $appliedCheck = $conn->query("SELECT id FROM applications WHERE student_id = $student_id AND scholarship_id = {$scholarship['scholarship_id']}");
            $scholarship['already_applied'] = ($appliedCheck && $appliedCheck->num_rows > 0);
            
            $eligible[] = formatScholarship($scholarship);
        }
    }
    
    echo json_encode([
        "status" => "success",
        "count" => count($eligible),
        "data" => $eligible,
        "student_profile" => [
            "gender" => $student['gender'],
            "parent_job_type" => $student['parent_job_type'],
            "income_range" => $student['income_range'],
            "category" => $student['category'],
            "education_level" => $student['education_level'],
            "percentage" => $student['percentage']
        ]
    ]);
}

/**
 * Search scholarships by keyword
 */
function searchScholarships($conn) {
    $query = $_POST['query'] ?? $_GET['query'] ?? '';
    
    if (strlen($query) < 2) {
        echo json_encode(["status" => "success", "count" => 0, "data" => []]);
        return;
    }
    
    $search = "%" . $conn->real_escape_string($query) . "%";
    
    $sql = "SELECT * FROM scholarships 
            WHERE is_active = 1 AND deadline >= CURDATE()
            AND (name LIKE '$search' OR provider LIKE '$search' OR description LIKE '$search' 
                 OR category LIKE '$search' OR eligibility_criteria LIKE '$search')
            ORDER BY deadline ASC
            LIMIT 50";
    
    $result = $conn->query($sql);
    $data = [];
    
    while ($row = $result->fetch_assoc()) {
        $data[] = formatScholarship($row);
    }
    
    echo json_encode([
        "status" => "success",
        "count" => count($data),
        "query" => $query,
        "data" => $data
    ]);
}

/**
 * Filter scholarships by criteria
 */
function filterScholarships($conn) {
    $category = $_GET['category'] ?? '';
    $income = $_GET['income'] ?? '';
    $education = $_GET['education'] ?? '';
    $job = $_GET['job'] ?? '';
    
    $conditions = ["is_active = 1", "deadline >= CURDATE()"];
    
    if ($category && $category != 'Any') {
        $cat = $conn->real_escape_string($category);
        $conditions[] = "(category = '$cat' OR category = 'General')";
    }
    
    if ($income && $income != 'Any') {
        $inc = $conn->real_escape_string($income);
        $conditions[] = "(income_range = 'Any' OR income_range LIKE '%$inc%')";
    }
    
    if ($education && $education != 'Any') {
        $edu = $conn->real_escape_string($education);
        $conditions[] = "(education_level = 'Any' OR education_level LIKE '%$edu%')";
    }
    
    if ($job && $job != 'Any') {
        $j = $conn->real_escape_string($job);
        $conditions[] = "(parent_job_type = 'Any' OR parent_job_type = '$j')";
    }
    
    $where = implode(" AND ", $conditions);
    $sql = "SELECT * FROM scholarships WHERE $where ORDER BY deadline ASC LIMIT 100";
    
    $result = $conn->query($sql);
    $data = [];
    
    while ($row = $result->fetch_assoc()) {
        $data[] = formatScholarship($row);
    }
    
    echo json_encode([
        "status" => "success",
        "count" => count($data),
        "filters" => [
            "category" => $category,
            "income" => $income,
            "education" => $education,
            "job" => $job
        ],
        "data" => $data
    ]);
}

/**
 * Get trending/popular scholarships
 */
function getTrendingScholarships($conn) {
    $limit = isset($_GET['limit']) ? min(20, intval($_GET['limit'])) : 10;
    
    $sql = "SELECT * FROM scholarships 
            WHERE is_active = 1 AND deadline >= CURDATE()
            ORDER BY view_count DESC, deadline ASC
            LIMIT $limit";
    
    $result = $conn->query($sql);
    $data = [];
    
    while ($row = $result->fetch_assoc()) {
        $data[] = formatScholarship($row);
    }
    
    echo json_encode([
        "status" => "success",
        "count" => count($data),
        "data" => $data
    ]);
}

/**
 * Helper: Check income eligibility
 */
function checkIncomeEligibility($studentIncome, $scholarshipIncome) {
    if ($scholarshipIncome == 'Any') return true;
    
    // Extract numeric values
    $studentValue = extractIncomeValue($studentIncome);
    $scholarshipValue = extractIncomeValue($scholarshipIncome);
    
    // If scholarship says "Below X LPA", student income should be less than X
    if ($scholarshipValue > 0 && $studentValue > 0) {
        return $studentValue <= $scholarshipValue;
    }
    
    // Fallback: exact match or scholarship is Any
    return ($studentIncome == $scholarshipIncome);
}

/**
 * Helper: Extract numeric value from income string
 */
function extractIncomeValue($incomeStr) {
    preg_match('/(\d+\.?\d*)/', str_replace(',', '', $incomeStr), $matches);
    return isset($matches[1]) ? floatval($matches[1]) : 0;
}

/**
 * Helper: Format scholarship for API response
 */
function formatScholarship($row) {
    return [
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
        "documents_required" => $row['documents_required'] ?? '',
        "application_process" => $row['application_process'] ?? '',
        "apply_url" => $row['apply_url'] ?? 'https://scholarships.gov.in/',
        "benefits" => $row['benefits'] ?? '',
        "source" => $row['source'] ?? 'Manual',
        "is_saved" => isset($row['is_saved']) ? (bool)$row['is_saved'] : false,
        "already_applied" => isset($row['already_applied']) ? (bool)$row['already_applied'] : false,
        "last_updated" => $row['last_updated'] ?? null
    ];
}
