<?php
// Set the content type to application/json
header('Content-Type: application/json');

// Include your database connection
include "db.php";

// Initialize a response array
$response = [];

// Check if all required POST variables are set
if (isset($_POST['email']) && isset($_POST['password']) && isset($_POST['type'])) {
    
    $email = trim($_POST['email']);
    $password = $_POST['password'];
    $type = trim($_POST['type']);

    if ($type === 'Student') {
        // Query students table
        try {
            $query = "SELECT * FROM students WHERE email = ?";
            $stmt = $conn->prepare($query);
            
            if (!$stmt) {
                throw new Exception("Prepare failed: " . $conn->error);
            }

            $stmt->bind_param("s", $email);
            $stmt->execute();
            $result = $stmt->get_result();

            if ($result->num_rows > 0) {
                $user = $result->fetch_assoc();
                
                // Plain text password verification only
                if ($password === $user['password']) {
                    // completion flags (handle potential missing columns with null coalescence)
                    $basic = $user['basic_completed'] ?? 0;
                    $academic = $user['academic_completed'] ?? 0;
                    $parent = $user['parent_completed'] ?? 0;
                    $income = $user['income_completed'] ?? 0;
                    $category = $user['category_completed'] ?? 0;
                    
                    $profile_completed = ($basic && $academic && $parent && $income && $category) ? true : false;
                    
                    // Handle id vs student_id dynamically
                    $student_id = $user['student_id'] ?? $user['id'] ?? 0;
                    
                    $response["status"] = "success";
                    $response["message"] = "Login successful";
                    $response["student_id"] = intval($student_id);
                    $response["user_id"] = intval($student_id);
                    $response["name"] = $user['name'];
                    $response["email"] = $user['email'];
                    $response["user_type"] = "Student";
                    $response["profile_completed"] = $profile_completed;
                } else {
                    $response["status"] = "error";
                    $response["message"] = "Invalid password";
                }
            } else {
                $response["status"] = "error";
                $response["message"] = "Email not registered";
            }
            $stmt->close();
        } catch (Exception $e) {
            $response["status"] = "error";
            $response["message"] = "Server Error: " . $e->getMessage();
        }

    } else if ($type === 'Admin') {
        // Check if admins table exists
        $checkTable = $conn->query("SHOW TABLES LIKE 'admins'");
        if ($checkTable->num_rows == 0) {
            $createTable = "CREATE TABLE admins (
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(50) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )";
            $conn->query($createTable);
            
            // Create default admin
            $defaultPass = "admin123"; // In real app, hash this
            $conn->query("INSERT INTO admins (username, password) VALUES ('admin', '$defaultPass')");
        }

        // Check if apply_url exists in scholarships table (Self-healing for Apply feature)
        $checkColumn = $conn->query("SHOW COLUMNS FROM scholarships LIKE 'apply_url'");
        if ($checkColumn->num_rows == 0) {
            $conn->query("ALTER TABLE scholarships ADD COLUMN apply_url VARCHAR(512) DEFAULT 'https://www.scholarships.gov.in/'");
        }

        // Query admin table
        $query = "SELECT admin_id, username, password FROM admins WHERE username = ?";
        $stmt = $conn->prepare($query);
        
        if (!$stmt) {
            $response["status"] = "error";
            $response["message"] = "Database error: " . $conn->error;
            echo json_encode($response);
            $conn->close();
            exit();
        }

        $stmt->bind_param("s", $email);
        $stmt->execute();
        $result = $stmt->get_result();

        if ($result->num_rows > 0) {
            $admin = $result->fetch_assoc();
            
            // Plain text password verification only
            if ($password === $admin['password']) {
                $response["status"] = "success";
                $response["message"] = "Admin login successful";
                $response["user_id"] = intval($admin['admin_id']);
                $response["name"] = $admin['username'];
                $response["email"] = $admin['username'];
                $response["user_type"] = "Admin";
                $response["profile_completed"] = true;
            } else {
                $response["status"] = "error";
                $response["message"] = "Invalid password";
            }
        } else {
            $response["status"] = "error";
            $response["message"] = "Admin not found";
        }
        $stmt->close();

    } else {
        $response["status"] = "error";
        $response["message"] = "Invalid user type";
    }

} else {
    $response["status"] = "error";
    $response["message"] = "Required parameters are missing.";
}

// Output JSON response
echo json_encode($response);

$conn->close();