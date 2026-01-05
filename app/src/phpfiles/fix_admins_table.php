<?php
include 'db.php';

// Create admins table
$sql = "CREATE TABLE IF NOT EXISTS admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)";

if ($conn->query($sql) === TRUE) {
    echo "Table 'admins' created successfully or already exists.<br>";
} else {
    echo "Error creating table: " . $conn->error . "<br>";
}

// Check if admin exists
$check = $conn->query("SELECT * FROM admins WHERE username = 'admin'");
if ($check->num_rows == 0) {
    // Insert default admin with plain text password (as login.php uses plain text comparison)
    // Username: admin, Password: admin123
    $sql_insert = "INSERT INTO admins (username, password) VALUES ('admin', 'admin123')";
    
    if ($conn->query($sql_insert) === TRUE) {
        echo "Default admin user created (admin/admin123).<br>";
    } else {
        echo "Error creating admin user: " . $conn->error . "<br>";
    }
} else {
    echo "Admin user already exists.<br>";
}

$conn->close();
?>
