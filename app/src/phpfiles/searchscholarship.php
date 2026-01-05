<?php
require("db.php"); // Ensure db.php has error reporting turned off or handles it

header('Content-Type: application/json');

$query = $_POST['query'] ?? $_GET['query'] ?? '';

// If empty query, return empty list or all (depending on requirement, here empty for safety)
if (!$query) {
    echo json_encode(["status"=>"success", "count"=>0, "data"=>[]]);
    exit;
}

$search = "%" . $query . "%";

try {
    // Search across Name, Provider, Description, Category, Eligibility
    // Added 'OR 1=1' check style protection conceptually by using prepared statements
    $sql = "SELECT * FROM scholarships WHERE is_active = 1 AND 
            (name LIKE ? OR provider LIKE ? OR description LIKE ? OR category LIKE ? OR eligibility_criteria LIKE ?) 
            ORDER BY deadline ASC";
            
    $stmt = $conn->prepare($sql);
    
    if(!$stmt) {
        throw new Exception($conn->error);
    }
    
    $stmt->bind_param("sssss", $search, $search, $search, $search, $search);
    
    if(!$stmt->execute()) {
        throw new Exception($stmt->error);
    }
    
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

} catch (Exception $e) {
    echo json_encode([
        "status"=>"error", 
        "message"=>"Search Error: " . $e->getMessage()
    ]);
}

$conn->close();
// NO CLOSING PHP TAG to prevent whitespace issues