<?php
require("db.php");

$parent_job_type = $_POST['parent_job_type'] ?? '';
$income_range = $_POST['income_range'] ?? '';
$category = $_POST['category'] ?? '';
$education_level = $_POST['education_level'] ?? '';

$conditions = ["is_active = 1"];
$params = [];
$types = "";

if ($parent_job_type) {
    $conditions[] = "(parent_job_type = ? OR parent_job_type = 'Any')";
    $params[] = $parent_job_type;
    $types .= "s";
}

if ($income_range) {
    $conditions[] = "(income_range = ? OR income_range = 'Any')";
    $params[] = $income_range;
    $types .= "s";
}

if ($category) {
    $conditions[] = "(category = ? OR category = 'General')";
    $params[] = $category;
    $types .= "s";
}

if ($education_level) {
    $conditions[] = "(education_level = ? OR education_level = 'Any')";
    $params[] = $education_level;
    $types .= "s";
}

// If no filters provided, return all active scholarships
$sql = "SELECT * FROM scholarships WHERE " . implode(" AND ", $conditions) . " ORDER BY deadline ASC";

$stmt = $conn->prepare($sql);

if (!empty($params)) {
    $stmt->bind_param($types, ...$params);
}

$stmt->execute();
$result = $stmt->get_result();

$data = [];
while($row = $result->fetch_assoc()){
    $data[] = $row;
}

echo json_encode([
    "status"=>"success",
    "count"=>count($data),
    "data"=>$data
]);

$stmt->close();
$conn->close();
?>