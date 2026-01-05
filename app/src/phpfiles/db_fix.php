<?php
require 'db.php';

echo "<h2>Database Auto-Fixer</h2>";

// 1. Check connection
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}
echo "Connected successfully.<br>";

// 2. Add missing columns to 'students' table
$columns = [
    "basic_completed" => "TINYINT(1) DEFAULT 0",
    "academic_completed" => "TINYINT(1) DEFAULT 0",
    "parent_completed" => "TINYINT(1) DEFAULT 0",
    "income_completed" => "TINYINT(1) DEFAULT 0",
    "category_completed" => "TINYINT(1) DEFAULT 0"
];

foreach ($columns as $col => $def) {
    // Check if column exists
    $check = $conn->query("SHOW COLUMNS FROM students LIKE '$col'");
    if ($check->num_rows == 0) {
        // Add column
        $sql = "ALTER TABLE students ADD COLUMN $col $def";
        if ($conn->query($sql) === TRUE) {
            echo "Added column '$col'.<br>";
        } else {
            echo "Error adding '$col': " . $conn->error . "<br>";
        }
    } else {
        echo "Column '$col' already exists.<br>";
    }
}

// 3. Create missing tables if they don't exist (Simplified check)
$tables = [
    "students_profile" => "CREATE TABLE IF NOT EXISTS students_profile (
        id INT AUTO_INCREMENT PRIMARY KEY,
        student_id INT,
        dob DATE,
        gender VARCHAR(10),
        state VARCHAR(50),
        FOREIGN KEY (student_id) REFERENCES students(student_id)
    )",
    "academic" => "CREATE TABLE IF NOT EXISTS academic (
        id INT AUTO_INCREMENT PRIMARY KEY,
        student_id INT,
        education_level VARCHAR(50),
        institute VARCHAR(100),
        percentage DECIMAL(5,2),
        FOREIGN KEY (student_id) REFERENCES students(student_id)
    )",
    // Add other tables as needed from schema.sql
];

foreach ($tables as $name => $sql) {
    if ($conn->query($sql) === TRUE) {
        echo "Table '$name' checked/created.<br>";
    } else {
        echo "Error checking table '$name': " . $conn->error . "<br>";
    }
}

echo "<h3>Fix Complete! You can now try logging in from the app.</h3>";

$conn->close();
?>
