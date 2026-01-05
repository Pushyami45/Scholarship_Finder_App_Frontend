<?php
/**
 * Seed Scholarships Database
 * This script adds sample scholarships to the database for testing
 * Run this once to populate the scholarships table with real-time data
 */

require("db.php");

// Sample scholarships data matching the Figma designs
$scholarships = [
    [
        'name' => 'EWS Scholarship Scheme',
        'provider' => 'UGC',
        'description' => 'Scholarship for Economically Weaker Section students',
        'amount' => '₹10,000 - ₹25,000 per year',
        'deadline' => '2025-01-25',
        'parent_job_type' => 'Any',
        'income_range' => 'Below 2.5 Lakhs OR 2.5 - 5 Lakhs',
        'category' => 'General',
        'education_level' => 'Any',
        'eligibility_criteria' => 'Economically Weaker Section students with family income below 2.5 lakhs or 2.5-5 lakhs',
        'benefits' => 'Financial assistance for tuition fees and living expenses',
        'documents_required' => 'EWS Certificate, Income Certificate, Marks Sheet, Aadhar Card',
        'application_process' => '1. Register on the portal 2. Fill application form 3. Upload documents 4. Submit',
        'contact_info' => 'Email: ews@ugc.ac.in, Phone: 1800-XXX-XXXX',
        'apply_url' => 'https://scholarships.gov.in/ews-scholarship',
        'is_active' => 1
    ],
    [
        'name' => 'Central Sector Scholarship Scheme',
        'provider' => 'Ministry of Education',
        'description' => 'Merit-based scholarship for students from government employee families',
        'amount' => '₹12,000 - ₹20,000 per year',
        'deadline' => '2025-03-31',
        'parent_job_type' => 'Government Employee',
        'income_range' => 'Any',
        'category' => 'General',
        'education_level' => 'Undergraduate',
        'eligibility_criteria' => 'Students whose parents are government employees, minimum 60% marks',
        'benefits' => 'Tuition fee reimbursement and maintenance allowance',
        'documents_required' => 'Parent Employment Certificate, Marks Sheet, Income Certificate',
        'application_process' => 'Apply through National Scholarship Portal',
        'contact_info' => 'Email: css@education.gov.in',
        'apply_url' => 'https://scholarships.gov.in/central-sector',
        'is_active' => 1
    ],
    [
        'name' => 'Post Matric Scholarship for SC Students',
        'provider' => 'Ministry of Social Justice',
        'description' => 'Financial assistance for SC category students pursuing higher education',
        'amount' => '₹15,000 - ₹30,000 per year',
        'deadline' => '2025-04-15',
        'parent_job_type' => 'Any',
        'income_range' => 'Below 2.5 Lakhs',
        'category' => 'SC',
        'education_level' => 'Post Matric',
        'eligibility_criteria' => 'SC category students with family income below 2.5 lakhs',
        'benefits' => 'Full tuition fee and maintenance allowance',
        'documents_required' => 'SC Certificate, Income Certificate, Marks Sheet',
        'application_process' => 'Apply through state scholarship portal',
        'contact_info' => 'Email: scscholarship@socialjustice.gov.in',
        'apply_url' => 'https://scholarships.gov.in/sc-post-matric',
        'is_active' => 1
    ],
    [
        'name' => 'National Merit Scholarship',
        'provider' => 'Ministry of Education',
        'description' => 'Merit-based scholarship for top performing students',
        'amount' => '₹20,000 per year',
        'deadline' => '2025-05-30',
        'parent_job_type' => 'Any',
        'income_range' => 'Any',
        'category' => 'General',
        'education_level' => 'Undergraduate',
        'eligibility_criteria' => 'Minimum 90% marks in 12th standard',
        'benefits' => 'Full tuition fee coverage',
        'documents_required' => 'Marks Sheet, Aadhar Card, Bank Details',
        'application_process' => 'Online application through NSP portal',
        'contact_info' => 'Email: merit@education.gov.in',
        'apply_url' => 'https://scholarships.gov.in/national-merit',
        'is_active' => 1
    ],
    [
        'name' => 'Minority Scholarship Scheme',
        'provider' => 'Ministry of Minority Affairs',
        'description' => 'Scholarship for students from minority communities',
        'amount' => '₹8,000 - ₹15,000 per year',
        'deadline' => '2025-06-20',
        'parent_job_type' => 'Any',
        'income_range' => 'Below 2.5 Lakhs',
        'category' => 'Minority',
        'education_level' => 'Any',
        'eligibility_criteria' => 'Students from minority communities with income below 2.5 lakhs',
        'benefits' => 'Financial assistance for education',
        'documents_required' => 'Minority Certificate, Income Certificate, Marks Sheet',
        'application_process' => 'Apply through minority scholarship portal',
        'contact_info' => 'Email: minority@ma.gov.in',
        'apply_url' => 'https://scholarships.gov.in/minority',
        'is_active' => 1
    ],
    [
        'name' => 'OBC Scholarship Scheme',
        'provider' => 'Ministry of Social Justice',
        'description' => 'Scholarship for OBC category students',
        'amount' => '₹10,000 - ₹20,000 per year',
        'deadline' => '2025-07-10',
        'parent_job_type' => 'Any',
        'income_range' => 'Below 2.5 Lakhs OR 2.5 - 5 Lakhs',
        'category' => 'OBC',
        'education_level' => 'Any',
        'eligibility_criteria' => 'OBC students with family income below 5 lakhs',
        'benefits' => 'Tuition fee and maintenance allowance',
        'documents_required' => 'OBC Certificate, Income Certificate, Marks Sheet',
        'application_process' => 'Online application',
        'contact_info' => 'Email: obc@socialjustice.gov.in',
        'apply_url' => 'https://scholarships.gov.in/obc',
        'is_active' => 1
    ],
    [
        'name' => 'ST Scholarship Scheme',
        'provider' => 'Ministry of Tribal Affairs',
        'description' => 'Scholarship for Scheduled Tribe students',
        'amount' => '₹12,000 - ₹25,000 per year',
        'deadline' => '2025-08-05',
        'parent_job_type' => 'Any',
        'income_range' => 'Below 2.5 Lakhs',
        'category' => 'ST',
        'education_level' => 'Any',
        'eligibility_criteria' => 'ST students with family income below 2.5 lakhs',
        'benefits' => 'Full financial support',
        'documents_required' => 'ST Certificate, Income Certificate, Marks Sheet',
        'application_process' => 'Apply through tribal affairs portal',
        'contact_info' => 'Email: st@tribal.gov.in',
        'apply_url' => 'https://scholarships.gov.in/st',
        'is_active' => 1
    ],
    [
        'name' => 'PWD Scholarship Scheme',
        'provider' => 'Ministry of Social Justice',
        'description' => 'Scholarship for Persons with Disabilities',
        'amount' => '₹15,000 - ₹30,000 per year',
        'deadline' => '2025-09-15',
        'parent_job_type' => 'Any',
        'income_range' => 'Below 2.5 Lakhs OR 2.5 - 5 Lakhs',
        'category' => 'General',
        'education_level' => 'Any',
        'eligibility_criteria' => 'Students with 40% or more disability',
        'benefits' => 'Enhanced financial assistance',
        'documents_required' => 'Disability Certificate, Income Certificate, Marks Sheet',
        'application_process' => 'Online application with disability proof',
        'contact_info' => 'Email: pwd@socialjustice.gov.in',
        'apply_url' => 'https://scholarships.gov.in/pwd',
        'is_active' => 1
    ]
];

// Create scholarships table if not exists
$create_table = "CREATE TABLE IF NOT EXISTS scholarships (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    provider VARCHAR(255),
    description TEXT,
    amount VARCHAR(100),
    deadline DATE,
    parent_job_type VARCHAR(100),
    income_range VARCHAR(100),
    category VARCHAR(50),
    education_level VARCHAR(100),
    eligibility_criteria TEXT,
    benefits TEXT,
    documents_required TEXT,
    application_process TEXT,
    contact_info TEXT,
    apply_url VARCHAR(500),
    is_active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)";

if ($conn->query($create_table)) {
    echo "Table created or already exists.\n";
} else {
    echo "Error creating table: " . $conn->error . "\n";
}

// Clear existing data (optional - comment out if you want to keep existing data)
// $conn->query("DELETE FROM scholarships");

// Insert scholarships
$inserted = 0;
$stmt = $conn->prepare("INSERT INTO scholarships (
    name, provider, description, amount, deadline, parent_job_type, income_range, 
    category, education_level, eligibility_criteria, benefits, documents_required, 
    application_process, contact_info, apply_url, is_active
) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");

if (!$stmt) {
    echo "Error preparing statement: " . $conn->error . "\n";
    exit;
}

foreach ($scholarships as $scholarship) {
    $stmt->bind_param(
        "sssssssssssssssi",
        $scholarship['name'],
        $scholarship['provider'],
        $scholarship['description'],
        $scholarship['amount'],
        $scholarship['deadline'],
        $scholarship['parent_job_type'],
        $scholarship['income_range'],
        $scholarship['category'],
        $scholarship['education_level'],
        $scholarship['eligibility_criteria'],
        $scholarship['benefits'],
        $scholarship['documents_required'],
        $scholarship['application_process'],
        $scholarship['contact_info'],
        $scholarship['apply_url'],
        $scholarship['is_active']
    );
    
    if ($stmt->execute()) {
        $inserted++;
    } else {
        echo "Error inserting " . $scholarship['name'] . ": " . $stmt->error . "\n";
    }
}

$stmt->close();
$conn->close();

echo json_encode([
    "status" => "success",
    "message" => "Successfully inserted $inserted scholarships",
    "count" => $inserted
]);
?>

