-- ScholarshipFinder Database Schema
-- Run this script in MySQL/phpMyAdmin to set up the database

CREATE DATABASE IF NOT EXISTS scholarshipfinder;
USE scholarshipfinder;

-- Students table (main user table)
CREATE TABLE IF NOT EXISTS students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    mobile VARCHAR(15) NOT NULL,
    password VARCHAR(255) NOT NULL,
    basic_completed BOOLEAN DEFAULT FALSE,
    academic_completed BOOLEAN DEFAULT FALSE,
    parent_completed BOOLEAN DEFAULT FALSE,
    income_completed BOOLEAN DEFAULT FALSE,
    category_completed BOOLEAN DEFAULT FALSE,
    profile_completed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Students Profile (Basic Details)
CREATE TABLE IF NOT EXISTS students_profile (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    dob DATE,
    gender VARCHAR(10),
    state VARCHAR(50),
    district VARCHAR(50),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    UNIQUE(student_id)
);

-- Academic Details
CREATE TABLE IF NOT EXISTS academic (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    education_level VARCHAR(50),
    college VARCHAR(200),
    course VARCHAR(100),
    year VARCHAR(20),
    percentage VARCHAR(10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    UNIQUE(student_id)
);

-- Parent Details
CREATE TABLE IF NOT EXISTS parent_details (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    parent_job_type VARCHAR(50),
    occupation VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    UNIQUE(student_id)
);

-- Income Details
CREATE TABLE IF NOT EXISTS income_details (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    income_range VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    UNIQUE(student_id)
);

-- Category Details
CREATE TABLE IF NOT EXISTS category_details (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    category VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    UNIQUE(student_id)
);

-- Admins table
CREATE TABLE IF NOT EXISTS admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Scholarships table
CREATE TABLE IF NOT EXISTS scholarships (
    scholarship_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    provider VARCHAR(100),
    amount VARCHAR(50),
    deadline DATE,
    description TEXT,
    parent_job_type VARCHAR(50) DEFAULT 'Any',
    income_range VARCHAR(50) DEFAULT 'Any',
    category VARCHAR(50) DEFAULT 'General',
    education_level VARCHAR(50) DEFAULT 'Any',
    eligibility_criteria TEXT,
    benefits TEXT,
    documents_required TEXT,
    application_process TEXT,
    contact_info TEXT,
    application_link VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Saved scholarships
CREATE TABLE IF NOT EXISTS saved_scholarships (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    scholarship_id INT NOT NULL,
    saved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (scholarship_id) REFERENCES scholarships(scholarship_id) ON DELETE CASCADE,
    UNIQUE(student_id, scholarship_id)
);

-- Applications table
CREATE TABLE IF NOT EXISTS applications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    scholarship_id INT NOT NULL,
    status VARCHAR(50) DEFAULT 'pending',
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (scholarship_id) REFERENCES scholarships(scholarship_id) ON DELETE CASCADE,
    UNIQUE(student_id, scholarship_id)
);

-- ============================================
-- INSERT REAL INDIAN GOVERNMENT SCHOLARSHIPS
-- ============================================

INSERT INTO scholarships (name, provider, amount, deadline, description, parent_job_type, income_range, category, education_level, eligibility_criteria, benefits, documents_required, application_link) VALUES

-- SC Category Scholarships
('Post-Matric Scholarship for SC Students', 'Ministry of Social Justice and Empowerment', '₹15,000 - ₹35,000/year', '2026-03-31', 
'The Post-Matric Scholarship for SC students is one of the most popular scholarship schemes funded by the Central Government of India. This scholarship aims to provide financial assistance to Scheduled Caste students studying at the post-matriculation or post-secondary stage.',
'Any', 'Below 2.5 LPA', 'SC', 'Any',
'1. Must belong to SC category\n2. Family income below 2.5 LPA\n3. Must have passed Class 10\n4. Must be enrolled in a recognized institution',
'Full tuition fee reimbursement, maintenance allowance, book allowance',
'Caste Certificate, Income Certificate, Marksheets, Aadhar Card, Bank Passbook, Institution Bonafide',
'https://scholarships.gov.in/'),

('Top Class Education Scheme for SC Students', 'Ministry of Social Justice and Empowerment', '₹2,00,000 - ₹6,20,000/year', '2026-02-28',
'This scholarship provides full financial support to SC students pursuing studies in top 246 quality institutions like IITs, IIMs, NITs, AIIMS, etc.',
'Any', 'Below 6 LPA', 'SC', 'UG/PG',
'1. Belong to SC category\n2. Family income below 6 LPA\n3. Admission to listed institutions (IIT, IIM, NIT, AIIMS, etc.)\n4. Must be studying full-time',
'Full tuition fees, living expenses, books and stationery, computer allowance',
'Caste Certificate, Income Certificate, Admission Letter, Aadhar Card, Bank Account',
'https://scholarships.gov.in/'),

-- ST Category Scholarships
('Post-Matric Scholarship for ST Students', 'Ministry of Tribal Affairs', '₹15,000 - ₹35,000/year', '2026-03-31',
'Financial assistance for Scheduled Tribe students pursuing post-matriculation education in recognized institutions across India.',
'Any', 'Below 2.5 LPA', 'ST', 'Any',
'1. Must belong to ST category\n2. Family income below 2.5 LPA\n3. Must have passed Class 10\n4. Must be studying in a recognized institution',
'Full tuition fee, maintenance allowance, book grant, thesis typing/printing charges',
'Tribe Certificate, Income Certificate, Previous Marksheets, Aadhar Card, Bank Passbook',
'https://scholarships.gov.in/'),

('National Fellowship for ST Students (NFST)', 'Ministry of Tribal Affairs', '₹31,000 - ₹35,000/month', '2026-04-30',
'Fellowship for ST students pursuing M.Phil and Ph.D. degrees in universities and research institutions.',
'Any', 'Any', 'ST', 'PhD',
'1. Must belong to ST category\n2. Must be admitted to M.Phil/Ph.D. program\n3. Age limit: 30 years for JRF, 35 years for Ph.D.',
'Monthly fellowship of Rs. 31,000 for JRF and Rs. 35,000 for SRF, HRA, Contingency',
'ST Certificate, Ph.D. Admission Letter, UGC NET Qualification (if applicable)',
'https://tribal.nic.in/'),

-- OBC Category Scholarships
('Post-Matric Scholarship for OBC Students', 'Ministry of Social Justice and Empowerment', '₹8,000 - ₹25,000/year', '2026-03-31',
'Financial support for Other Backward Classes students studying beyond Class 10 in recognized institutions.',
'Any', 'Below 1.5 LPA', 'OBC', 'Any',
'1. Must belong to OBC category (Non-Creamy Layer)\n2. Family income below 1.5 LPA\n3. Must have passed Class 10\n4. Enrolled in recognized institution',
'Maintenance allowance, tuition fees, book allowance',
'OBC Certificate (Non-Creamy Layer), Income Certificate, Marksheets, Aadhar',
'https://scholarships.gov.in/'),

-- Minority Scholarships
('Post-Matric Scholarship for Minorities', 'Ministry of Minority Affairs', '₹3,000 - ₹25,000/year', '2026-03-31',
'Scholarship for students belonging to minority communities (Muslim, Christian, Sikh, Buddhist, Jain, Parsi) pursuing post-matric education.',
'Any', 'Below 2 LPA', 'Minority', 'Any',
'1. Must belong to notified minority community\n2. Family income below 2 LPA\n3. Minimum 50% marks in previous exam\n4. Must be enrolled in recognized institution',
'Admission fee, tuition fee, maintenance allowance',
'Minority Community Certificate, Income Certificate, Marksheets, Aadhar Card',
'https://scholarships.gov.in/'),

('Merit-cum-Means Scholarship for Minorities', 'Ministry of Minority Affairs', '₹20,000 - ₹25,000/year', '2026-02-28',
'Merit-based scholarship for minority students pursuing professional and technical courses.',
'Any', 'Below 2.5 LPA', 'Minority', 'Professional',
'1. Must belong to minority community\n2. Family income below 2.5 LPA\n3. Minimum 50% marks in last qualifying exam\n4. Enrolled in professional/technical course',
'Full course fee up to Rs. 20,000, maintenance allowance',
'Minority Certificate, Income Certificate, Admission Letter, Marksheets',
'https://scholarships.gov.in/'),

-- General/Merit-Based Scholarships
('Central Sector Scholarship Scheme (CSSS)', 'Ministry of Education', '₹12,000 - ₹20,000/year', '2026-01-31',
'Merit-based scholarship for students who scored above 80th percentile in Class 12 board exams.',
'Any', 'Below 8 LPA', 'General', 'UG',
'1. Must have scored above 80th percentile in Class 12\n2. Family income below 8 LPA\n3. Must not receive any other scholarship\n4. Enrolled in regular degree course',
'Rs. 12,000/year for first 3 years, Rs. 20,000/year for 4th and 5th year, Rs. 20,000/year for PG',
'Class 12 Marksheet, Income Certificate, College Admission Proof, Aadhar Card',
'https://scholarships.gov.in/'),

('Prime Ministers Scholarship Scheme (PMSS)', 'Ministry of Defence', '₹36,000 - ₹48,000/year', '2026-02-28',
'Scholarship for dependent children and widows of ex-servicemen/ex-coast guard personnel pursuing professional degree courses.',
'Govt', 'Any', 'General', 'Professional',
'1. Must be ward of Ex-Serviceman/Ex-Coast Guard\n2. Enrolled in recognized professional course\n3. Minimum 60% marks in 10+2\n4. Age limit: 25 years',
'Rs. 3,000/month for boys, Rs. 4,000/month for girls, for duration of course',
'Discharge Certificate, Relationship Certificate, Class 12 Marksheet, Aadhar',
'https://ksb.gov.in/'),

('INSPIRE Scholarship for Higher Education (SHE)', 'Department of Science and Technology', '₹80,000/year', '2026-03-31',
'Innovation in Science Pursuit for Inspired Research - for students pursuing BSc, BS, Int. MSc in natural and basic sciences.',
'Any', 'Any', 'General', 'Science UG',
'1. Must be in top 1% of Class 12 board OR\n2. JEE Main/NEET qualified OR\n3. KVPY/NTSE/Olympiad Scholar\n4. Enrolled in BSc/BS/Int.MSc in natural sciences',
'Rs. 80,000/year for 5 years + summer research attachment opportunity at leading institutions',
'Class 12 Marksheet, JEE/NEET Score (if applicable), Admission Letter, Aadhar',
'https://online-inspire.gov.in/'),

('National Merit Scholarship Scheme', 'NCERT', '₹12,000/year', '2026-02-28',
'For meritorious students who have passed Class 8 with distinction, to encourage them to pursue secondary education.',
'Any', 'Below 1.5 LPA', 'General', 'Any',
'1. Must have passed Class 8 with minimum 55% marks\n2. Family income below 1.5 LPA\n3. Must be studying in government or recognized school',
'Rs. 1,000/month for Class 9 to 12 students',
'Class 8 Marksheet, Income Certificate, School Bonafide, Aadhar Card',
'https://scholarships.gov.in/'),

-- Women-Specific Scholarships
('AICTE Pragati Scholarship for Girls', 'AICTE', '₹50,000/year', '2026-01-31',
'Financial assistance for girl students to pursue technical/professional degree programs approved by AICTE.',
'Any', 'Below 8 LPA', 'General', 'Technical',
'1. Must be a girl student\n2. Family income below 8 LPA\n3. Admitted to AICTE approved institution\n4. Only for 1st or 2nd year students',
'Rs. 50,000 per year + tuition fee waiver (if applicable)',
'Admission Letter, Income Certificate, Class 12 Marksheet, Aadhar Card',
'https://www.aicte-india.org/'),

('Indira Gandhi Scholarship for Single Girl Child', 'UGC', '₹36,200/year', '2026-02-28',
'Scholarship for single girl child of parents pursuing higher education.',
'Any', 'Any', 'General', 'UG/PG',
'1. Must be single girl child of parents\n2. Age limit: 30 years for UG, no limit for PG\n3. Enrolled in regular Non-professional postgraduate course\n4. Only two unmarried girl children are eligible',
'Rs. 36,200 per year for 2 years (PG courses)',
'Single Girl Child Affidavit, Admission Letter, Marksheets, Aadhar Card',
'https://scholarships.gov.in/'),

-- Farmer Children Scholarships
('National Scholarship for Children of Farmers', 'Ministry of Agriculture', '₹10,000 - ₹15,000/year', '2026-03-15',
'For children of farmers to pursue higher education and reduce financial burden.',
'Farmer', 'Below 2 LPA', 'General', 'Any',
'1. Parent must be a farmer with agricultural land\n2. Family income below 2 LPA\n3. Minimum 60% marks in previous exam\n4. Enrolled in recognized institution',
'Rs. 10,000-15,000 per year based on course level',
'Land Ownership Document, Income Certificate, Marksheets, Aadhar Card',
'https://scholarships.gov.in/'),

-- State-Specific Scholarships
('NSP Fresh Scholarship', 'National Scholarship Portal', 'Varies by Scheme', '2026-03-31',
'Unified portal for various central and state scholarship schemes for fresh applicants.',
'Any', 'Any', 'General', 'Any',
'1. Must be Indian citizen\n2. Must have valid bank account\n3. Must meet specific scheme criteria\n4. First-time applicant on NSP',
'Varies based on selected scheme - tuition fee, maintenance allowance, etc.',
'Aadhar Card, Bank Account, Category Certificate, Income Certificate, Marksheets',
'https://scholarships.gov.in/');

-- Insert default admin (password: admin123)
INSERT IGNORE INTO admins (username, password) VALUES 
('admin', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi');
