<?php
include 'db.php';
$result = $conn->query("SELECT * FROM admins");
if ($result->num_rows > 0) {
    echo "<h3>Available Admins:</h3><ul>";
    while($row = $result->fetch_assoc()) {
        echo "<li>Username: " . $row["username"] . " | Password: " . $row["password"] . "</li>";
    }
    echo "</ul>";
} else {
    echo "No admins found in database.";
}
$conn->close();
?>
