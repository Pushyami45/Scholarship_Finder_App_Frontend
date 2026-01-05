<?php
require("db.php");

$status = $_GET['status'] ?? 'all'; // 'all', 'active', 'expired'
$page = isset($_GET['page']) ? intval($_GET['page']) : 1;
$limit = isset($_GET['limit']) ? intval($_GET['limit']) : 50;
$offset = ($page - 1) * $limit;

$whereClause = "";
if ($status === 'active') {
    // Assuming deadline is stored as 'DD/MM/YYYY' or 'YYYY-MM-DD'. 
    // Best effort comparison if format varies. 
    // If strict DATE type: WHERE deadline >= CURDATE()
    // For now, let's fetch all and filter or use generic check
    $whereClause = "WHERE STR_TO_DATE(deadline, '%d/%m/%Y') >= CURDATE() OR deadline >= CURDATE()"; 
} else if ($status === 'expired') {
    $whereClause = "WHERE STR_TO_DATE(deadline, '%d/%m/%Y') < CURDATE() OR deadline < CURDATE()";
}

$query = "SELECT * FROM scholarships $whereClause ORDER BY id DESC LIMIT $limit OFFSET $offset";
$result = $conn->query($query);

$data = [];
if ($result) {
    while($row = $result->fetch_assoc()){
        // Calculate status for UI
        // You might want to do this in SQL or PHP
        $data[] = $row;
    }
}

echo json_encode([
    "status" => "success",
    "data" => $data,
    "filter" => $status
]);

$conn->close();
?>
