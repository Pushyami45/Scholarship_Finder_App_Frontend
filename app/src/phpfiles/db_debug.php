<?php
require 'db.php';

echo "<h2>Table Columns Check</h2>";

// Check columns for 'students' table
$tableName = 'students';
$result = $conn->query("SHOW COLUMNS FROM $tableName");

if ($result) {
    echo "<h3>Columns in '$tableName':</h3><ul>";
    while ($row = $result->fetch_assoc()) {
        echo "<li>" . $row['Field'] . " (" . $row['Type'] . ")</li>";
    }
    echo "</ul>";
} else {
    echo "Error: " . $conn->error;
}

$conn->close();
?>
