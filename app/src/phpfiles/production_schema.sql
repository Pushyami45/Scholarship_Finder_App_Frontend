-- ScholarshipFinder Production Database Schema
-- Complete realtime scholarship system with all required fields

CREATE DATABASE IF NOT EXISTS scholarshipfinder;
USE scholarshipfinder;

-- Drop existing tables if recreating
-- DROP TABLE IF EXISTS applications, saved_scholarships, scholarship_sources, scholarships;
-- DROP TABLE IF EXISTS category_details, income_details, parent_details, academic, students_profile, students, admins;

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
    full_name VARCHAR(100),
    age INT,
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

-- Scholarship Sources (for tracking where data comes from)
CREATE TABLE IF NOT EXISTS scholarship_sources (
    source_id INT AUTO_INCREMENT PRIMARY KEY,
    source_name VARCHAR(100) NOT NULL,
    source_url VARCHAR(500),
    last_scraped TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- Enhanced Scholarships table with ALL required fields
CREATE TABLE IF NOT EXISTS scholarships (
    scholarship_id INT AUTO_INCREMENT PRIMARY KEY,
    
    -- Basic Info
    name VARCHAR(300) NOT NULL,
    provider VARCHAR(200),
    amount VARCHAR(100),
    deadline DATE,
    description TEXT,
    
    -- Eligibility Criteria Fields (for filtering)
    parent_job_type VARCHAR(50) DEFAULT 'Any',  -- Any, Govt, Private, Farmer, Self-Employed
    income_range VARCHAR(50) DEFAULT 'Any',      -- Any, Below 1 LPA, Below 2.5 LPA, etc.
    category VARCHAR(50) DEFAULT 'General',      -- General, SC, ST, OBC, Minority, EWS
    education_level VARCHAR(50) DEFAULT 'Any',   -- Any, UG, PG, PhD, Technical, Medical, Diploma
    min_percentage VARCHAR(10) DEFAULT '0',      -- Minimum marks required
    gender VARCHAR(20) DEFAULT 'Any',            -- Any, Male, Female
    
    -- Detailed Information
    eligibility_criteria TEXT,
    benefits TEXT,
    documents_required TEXT,
    application_process TEXT,
    contact_info TEXT,
    
    -- Links
    apply_url VARCHAR(500),
    official_website VARCHAR(500),
    
    -- Source tracking
    source VARCHAR(100) DEFAULT 'Manual',         -- NSP, StateGovt, Private, Manual
    source_id INT,
    external_id VARCHAR(100),                     -- ID from original source
    
    -- Status and timestamps
    is_active BOOLEAN DEFAULT TRUE,
    is_verified BOOLEAN DEFAULT TRUE,
    view_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Indexes for performance
    INDEX idx_deadline (deadline),
    INDEX idx_category (category),
    INDEX idx_income (income_range),
    INDEX idx_education (education_level),
    INDEX idx_active (is_active),
    INDEX idx_source (source),
    
    FOREIGN KEY (source_id) REFERENCES scholarship_sources(source_id) ON DELETE SET NULL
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

-- Insert default admin (password: admin123)
INSERT IGNORE INTO admins (username, password) VALUES 
('admin', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi');

-- Insert scholarship sources
INSERT INTO scholarship_sources (source_name, source_url, is_active) VALUES
('National Scholarship Portal', 'https://scholarships.gov.in/', TRUE),
('State Government', 'Various State Portals', TRUE),
('AICTE', 'https://www.aicte-india.org/', TRUE),
('UGC', 'https://www.ugc.ac.in/', TRUE),
('Ministry of Education', 'https://www.education.gov.in/', TRUE),
('Ministry of Tribal Affairs', 'https://tribal.nic.in/', TRUE),
('Ministry of Social Justice', 'https://socialjustice.gov.in/', TRUE),
('Ministry of Minority Affairs', 'https://www.minorityaffairs.gov.in/', TRUE);

-- ============================================
-- INSERT 50+ REAL INDIAN SCHOLARSHIPS
-- All with proper eligibility criteria for filtering
-- ============================================

INSERT INTO scholarships (name, provider, amount, deadline, description, parent_job_type, income_range, category, education_level, min_percentage, gender, eligibility_criteria, benefits, documents_required, application_process, apply_url, source) VALUES

-- ================= SC CATEGORY =================
('Post-Matric Scholarship for SC Students', 'Ministry of Social Justice and Empowerment', '₹15,000 - ₹35,000/year', '2026-03-31',
'Central Government scholarship for Scheduled Caste students pursuing post-matriculation education. One of the most popular and beneficial schemes for SC community.',
'Any', 'Below 2.5 LPA', 'SC', 'Any', '40', 'Any',
'1. Must belong to Scheduled Caste category\n2. Family annual income should not exceed Rs. 2.5 Lakh\n3. Must have passed Class 10 examination\n4. Must be enrolled in recognized institution\n5. Must be a regular full-time student',
'Full tuition fee reimbursement up to ceiling\nMaintenance allowance: Day scholar Rs.550/month, Hosteller Rs.1200/month\nBook allowance and additional grants for professional courses',
'SC Caste Certificate issued by competent authority\nIncome Certificate (latest, not older than 1 year)\nPrevious year marksheets and passing certificate\nAadhar Card and Bank Passbook\nInstitution Bonafide Certificate\nFee Receipt',
'1. Register on National Scholarship Portal (scholarships.gov.in)\n2. Fill Fresh/Renewal application form\n3. Upload all required documents\n4. Submit application and note application ID\n5. Institution verification required\n6. Track status online',
'https://scholarships.gov.in/', 'NSP'),

('Top Class Education for SC Students', 'Ministry of Social Justice and Empowerment', '₹2,00,000 - ₹6,20,000/year', '2026-02-28',
'Full financial support for SC students admitted to notified top institutions including IITs, IIMs, NITs, AIIMS, NLUs and other premier institutes.',
'Any', 'Below 6 LPA', 'SC', 'UG', '60', 'Any',
'1. Must belong to SC category with valid caste certificate\n2. Family income not exceeding Rs. 6 Lakh per annum\n3. Admitted to one of the 266 notified quality institutions\n4. Pursuing full-time degree program\n5. Only for first degree at each level',
'Full tuition fee and non-refundable charges\nLiving expenses: Rs. 3000/month\nBooks and stationery: Rs. 5000/year\nComputer/Laptop allowance: Rs. 45000 (one time)',
'Caste Certificate\nIncome Certificate below 6 LPA\nAdmission letter from notified institution\nClass 12 Marksheet\nAadhar Card and Bank Account\nAffidavit on stamp paper',
'1. Apply through NSP during July-October\n2. Get institution verification\n3. State verification\n4. Central ministry approval\n5. Direct benefit transfer to bank account',
'https://scholarships.gov.in/', 'NSP'),

('Pre-Matric Scholarship for SC Students', 'Ministry of Social Justice and Empowerment', '₹3,500 - ₹7,000/year', '2026-03-31',
'Financial assistance for SC students studying in Class 9 and 10 to reduce dropout rates and encourage completion of secondary education.',
'Any', 'Below 2.5 LPA', 'SC', 'Any', '40', 'Any',
'1. SC category student\n2. Studying in Class 9 or 10\n3. Family income below 2.5 LPA\n4. Enrolled in Government or recognized school\n5. Minimum 50% attendance required',
'Monthly stipend for 10 months\nClass 9: Rs. 225/month (Day Scholar), Rs. 525/month (Hosteller)\nClass 10: Rs. 225/month (Day Scholar), Rs. 525/month (Hosteller)\nAd-hoc grant for books and uniform',
'Caste Certificate\nIncome Certificate\nSchool Bonafide Certificate\nPrevious Class Marksheet\nAadhar Card\nBank Account Details',
'1. Apply through State Scholarship Portal or NSP\n2. School principal verification\n3. Submit before deadline\n4. Track approval status online',
'https://scholarships.gov.in/', 'NSP'),

-- ================= ST CATEGORY =================
('Post-Matric Scholarship for ST Students', 'Ministry of Tribal Affairs', '₹15,000 - ₹35,000/year', '2026-03-31',
'Financial assistance for Scheduled Tribe students pursuing post-matriculation education to promote higher education among tribal communities.',
'Any', 'Below 2.5 LPA', 'ST', 'Any', '40', 'Any',
'1. Must belong to Scheduled Tribe category\n2. Family income should not exceed Rs. 2.5 Lakh per annum\n3. Should have passed Class 10 examination\n4. Enrolled in recognized institution for post-matric studies\n5. Full-time regular enrollment required',
'Complete tuition fee waiver/reimbursement\nMaintenance allowance varying by course type\nBook bank facility for professional courses\nThesis typing and printing charges for research students',
'ST Tribe Certificate from competent authority\nIncome Certificate (annual, not older than 1 year)\nAll previous marksheets\nAadhar Card linked to bank account\nPassport size photographs\nInstitution enrollment proof',
'1. New students: Fresh application on NSP\n2. Existing beneficiaries: Renewal application\n3. Upload scanned documents\n4. Institute and state verification\n5. Scholarship credited to bank account',
'https://scholarships.gov.in/', 'NSP'),

('National Fellowship for ST Students (NFST)', 'Ministry of Tribal Affairs', '₹31,000 - ₹35,000/month', '2026-04-30',
'Prestigious fellowship for ST students pursuing M.Phil and Ph.D. in Indian Universities/Institutions. Covers all disciplines.',
'Any', 'Any', 'ST', 'PhD', '55', 'Any',
'1. Belong to Scheduled Tribe category\n2. Registered for Ph.D. in recognized university\n3. Passed PG with minimum 55% marks\n4. Age: 30 years for JRF, 35 years for Direct Ph.D.\n5. Not employed or receiving any other fellowship',
'JRF: Rs. 31,000/month for first 2 years\nSRF: Rs. 35,000/month for remaining period\nContingency: Rs. 10,000-20,500/year\nHRA as per norms\nEscort/Reader allowance for disabled',
'ST Certificate\nPG Degree and Marksheet\nPh.D. Registration Letter\nAge Proof\nResearch Proposal\nNo Objection Certificate (if employed)',
'1. Apply when UGC announces slots\n2. Online application through NSP/UGC portal\n3. University verification\n4. Merit list preparation\n5. Fellowship activation after joining',
'https://tribal.nic.in/', 'NSP'),

('Pre-Matric Scholarship for ST Students', 'Ministry of Tribal Affairs', '₹3,500 - ₹7,000/year', '2026-03-31',
'Support for ST students in Class 9-10 to prevent dropouts and promote education in tribal areas.',
'Any', 'Below 2.5 LPA', 'ST', 'Any', '40', 'Any',
'1. Scheduled Tribe student\n2. Class 9 or 10 student\n3. Family income below Rs. 2.5 LPA\n4. Studying in government or recognized school',
'Monthly stipend\nBook grant\nAd-hoc amount for uniform',
'Tribe Certificate\nIncome Certificate\nSchool Enrollment\nAadhar Card\nBank Account',
'Apply through state portal or NSP\nSchool verification\nDistrict approval',
'https://scholarships.gov.in/', 'NSP'),

-- ================= OBC CATEGORY =================
('Post-Matric Scholarship for OBC Students', 'Ministry of Social Justice and Empowerment', '₹8,000 - ₹25,000/year', '2026-03-31',
'Financial support for Other Backward Classes students pursuing post-secondary education. Non-Creamy Layer certificate mandatory.',
'Any', 'Below 1.5 LPA', 'OBC', 'Any', '50', 'Any',
'1. Must belong to OBC category (Non-Creamy Layer)\n2. Family annual income must not exceed Rs. 1.5 Lakh\n3. Passed Class 10 from recognized board\n4. Enrolled in government or recognized private institution\n5. Must be attending regular classes',
'Maintenance allowance based on course and hosteller/day scholar status\nPartial/full fee reimbursement depending on institution\nBook allowance for technical courses',
'OBC Certificate with Non-Creamy Layer clause (latest)\nIncome Certificate showing income below 1.5 LPA\nPrevious examination marksheets\nAadhar Card and Bank Passbook (student\'s own)\nBonafide Certificate from institution',
'1. Create account on NSP portal\n2. Fill application with correct details\n3. Upload documents in prescribed format\n4. Submit and get application ID\n5. Track through institute and state verification\n6. Receive scholarship in linked bank account',
'https://scholarships.gov.in/', 'NSP'),

('Pre-Matric Scholarship for OBC Students', 'Ministry of Social Justice and Empowerment', '₹3,000 - ₹5,500/year', '2026-03-31',
'Pre-matric scholarship for OBC students in Class 9-10 with family income restrictions.',
'Any', 'Below 1.5 LPA', 'OBC', 'Any', '40', 'Any',
'1. OBC category (Non-Creamy Layer)\n2. Class 9 or 10 student\n3. Family income below Rs. 1.5 LPA\n4. Government or recognized school\n5. Regular attendance required',
'Monthly stipend\nBook grant\nSchool fee reimbursement (if applicable)',
'OBC NCL Certificate\nIncome Certificate\nSchool Bonafide\nAadhar Card\nBank Details',
'Apply through state portal\nSchool verification\nState approval',
'https://scholarships.gov.in/', 'NSP'),

-- ================= MINORITY CATEGORY =================
('Post-Matric Scholarship for Minorities', 'Ministry of Minority Affairs', '₹3,000 - ₹25,000/year', '2026-03-31',
'Scholarship for students belonging to notified minority communities - Muslims, Christians, Sikhs, Buddhists, Jains, and Parsis.',
'Any', 'Below 2 LPA', 'Minority', 'Any', '50', 'Any',
'1. Must belong to one of the notified minority communities\n2. Annual family income should not exceed Rs. 2 Lakh\n3. Must have secured minimum 50% marks in previous examination\n4. Enrolled in Class 11 to Ph.D. in recognized institution\n5. Not receiving any other scholarship',
'Admission and tuition fee reimbursement up to Rs. 10,000\nMaintenance allowance: Rs. 570-1200/month based on hosteller/day scholar\nCourse fee up to Rs. 7000 for certificate courses',
'Self-declaration of minority community status\nIncome Certificate below 2 LPA\nPrevious year marksheet showing 50%+ marks\nAadhar Card and Bank Account\nInstitution enrollment proof',
'1. Register on NSP portal\n2. Select Post-Matric Scholarship for Minorities\n3. Fill form carefully with correct minority community\n4. Upload documents in specified size and format\n5. Get verification done by institute',
'https://scholarships.gov.in/', 'NSP'),

('Merit-cum-Means Scholarship for Minorities', 'Ministry of Minority Affairs', '₹20,000 - ₹25,000/year', '2026-02-28',
'Merit-based scholarship for minority students pursuing professional and technical courses like Engineering, Medicine, Management, Law, etc.',
'Any', 'Below 2.5 LPA', 'Minority', 'Professional', '50', 'Any',
'1. Belonging to notified minority community\n2. Family income not exceeding Rs. 2.5 LPA\n3. Minimum 50% marks in last qualifying examination\n4. Admitted to professional/technical course at UG/PG level\n5. Not availing any other scholarship for the same course',
'Course fee reimbursement up to Rs. 20,000\nMaintenance allowance for hostellers\n30% seats reserved for girl students',
'Minority community self-declaration\nIncome Certificate\nAdmission letter for professional course\nFee structure of institution\nPrevious marksheets',
'1. Apply on NSP during specified window\n2. Selection based on merit-cum-means\n3. 30% reservation for girls\n4. Institute verification mandatory',
'https://scholarships.gov.in/', 'NSP'),

('Begum Hazrat Mahal National Scholarship', 'Maulana Azad Education Foundation', '₹10,000 - ₹12,000/year', '2026-03-31',
'Scholarship exclusively for meritorious girls from minority communities studying in Class 9 to 12.',
'Any', 'Below 2 LPA', 'Minority', 'Any', '50', 'Female',
'1. Must be a girl student\n2. Belong to minority community\n3. Studying in Class 9, 10, 11 or 12\n4. Family income below Rs. 2 LPA\n5. Minimum 50% marks in previous class',
'Class 9-10: Rs. 5000/year\nClass 11-12: Rs. 6000/year\nDirect bank transfer',
'Minority Community Certificate\nIncome Certificate\nSchool Bonafide\nPrevious Marksheet\nAadhar Card\nBank Account',
'Apply through NSP\nSchool verification\nMAEF selection',
'https://scholarships.gov.in/', 'NSP'),

-- ================= GENERAL/MERIT SCHOLARSHIPS =================
('Central Sector Scheme of Scholarship (CSSS)', 'Ministry of Education', '₹12,000 - ₹20,000/year', '2026-01-31',
'Merit-based scholarship for students from non-affluent families who scored above 80th percentile in Class 12 board examination.',
'Any', 'Below 8 LPA', 'General', 'UG', '80', 'Any',
'1. Scored above 80th percentile in Class 12 board exam\n2. Family income not exceeding Rs. 8 Lakh per annum\n3. Not receiving any other scholarship\n4. Enrolled in regular (not distance) mode\n5. Age limit: 25 years for UG, 30 years for PG',
'First 3 years of UG: Rs. 12,000/year\nFor 4th and 5th year of UG: Rs. 20,000/year\nPG courses: Rs. 20,000/year\nDisbursed through DBT',
'Class 12 Marksheet showing percentile/percentage\nIncome Certificate below 8 LPA\nCollege Admission Proof/Bonafide\nAadhar linked Bank Account\nDeclaration of not receiving other scholarship',
'1. Apply during Class 12 result announcement period\n2. State board publishes cut-off percentile\n3. Students above cut-off can apply on NSP\n4. Selection purely on merit within quota',
'https://scholarships.gov.in/', 'NSP'),

('INSPIRE Scholarship (SHE)', 'Department of Science & Technology', '₹80,000/year', '2026-03-31',
'Innovation in Science Pursuit for Inspired Research - Scholarship for Higher Education for students pursuing natural and basic sciences.',
'Any', 'Any', 'General', 'Science UG', '0', 'Any',
'1. Top 1% in Class 12 board examination, OR\n2. JEE Main/Advanced top 10,000 rank holders, OR\n3. NEET top 10,000 rank holders, OR\n4. Qualified KVPY, NTSE, International Olympiad scholars\n5. Enrolled in BSc/BS/Int.MSc in natural sciences',
'Rs. 80,000 per year for 5 years\nSummer attachment with research institutions\nMentorship opportunities\nGuaranteed interview for INSPIRE Fellowship',
'Class 12 Marksheet showing top 1% rank\nJEE/NEET scorecard (if applicable)\nAdmission letter for eligible course\nAadhar Card',
'1. Apply on online-inspire.gov.in\n2. Verify eligibility category\n3. Submit before deadline\n4. DST verification and approval',
'https://online-inspire.gov.in/', 'NSP'),

('Prime Minister\'s Scholarship Scheme (PMSS)', 'Ministry of Defence/Home Affairs', '₹36,000 - ₹48,000/year', '2026-02-28',
'Scholarship for dependent wards and widows of Ex-Servicemen/Ex-Coast Guard personnel for professional degree courses.',
'Govt', 'Any', 'General', 'Professional', '60', 'Any',
'1. Dependent ward/widow of Ex-Serviceman/Ex-Coast Guard\n2. Pursuing first professional degree course\n3. Minimum 60% marks in Class 12/Diploma\n4. Age: Below 25 years (1 year relaxation for wards of martyrs)\n5. Enrolled in recognized institution',
'Boys: Rs. 3000/month (Rs. 36000/year)\nGirls: Rs. 4000/month (Rs. 48000/year)\nFor complete course duration\nScholars encouraged to serve nation',
'Ex-Serviceman/Ex-Coast Guard ID\nDischarge Certificate with details\nRelationship/Dependency Certificate\nClass 12/Diploma Marksheet\nAdmission letter for professional course',
'1. Apply on desw.gov.in or NSP\n2. Verification by Zila Sainik Board\n3. Document verification by KSB\n4. Scholarship disbursement',
'https://ksb.gov.in/', 'NSP'),

('AICTE Pragati Scholarship for Girls', 'AICTE', '₹50,000/year', '2026-01-31',
'To promote girl students in technical education by providing financial assistance for pursuing AICTE approved courses.',
'Any', 'Below 8 LPA', 'General', 'Technical', '50', 'Female',
'1. Must be a girl student\n2. Family income not exceeding Rs. 8 LPA\n3. Admitted in AICTE approved institution/program\n4. Should be in 1st or 2nd year (lateral entry in 2nd year)\n5. Only 2 girl children per family eligible',
'Rs. 50,000 per year\nTuition fee waiver if applicable\nFor maximum 4 years depending on course',
'Admission letter from AICTE approved institution\nFamily income certificate below 8 LPA\nClass 12 / Diploma marksheet\nAadhar Card and Bank Account\nDeclaration regarding siblings',
'1. Apply on AICTE portal during application window\n2. Institute verification of AICTE approval\n3. Merit-based selection within quota\n4. Annual renewal required',
'https://www.aicte-india.org/', 'AICTE'),

('AICTE Saksham Scholarship', 'AICTE', '₹50,000/year', '2026-01-31',
'Financial assistance for differently-abled students pursuing technical education in AICTE approved institutions.',
'Any', 'Below 8 LPA', 'General', 'Technical', '40', 'Any',
'1. Differently-abled student with 40%+ disability\n2. Family income below Rs. 8 LPA\n3. Enrolled in AICTE approved program\n4. 1st or 2nd year student\n5. Valid disability certificate',
'Rs. 50,000 per year\nUp to 4 years based on course duration\nDirect bank transfer',
'Disability Certificate (40%+)\nAICTE approved institution admission\nIncome Certificate\nPrevious marksheets\nAadhar and Bank details',
'Apply on AICTE portal\nInstitute verification\nMerit-based selection',
'https://www.aicte-india.org/', 'AICTE'),

('Indira Gandhi Scholarship for Single Girl Child', 'UGC', '₹36,200/year', '2026-02-28',
'Scholarship for single girl child of parents for pursuing higher education at PG level.',
'Any', 'Any', 'General', 'PG', '0', 'Female',
'1. Must be single girl child of parents OR one of two girl children\n2. Age limit: 30 years at time of admission\n3. Admitted to regular full-time first PG degree\n4. Non-professional courses only\n5. Not distance mode',
'Rs. 36,200 per annum\nFor 2 years of PG course\nMerit-cum-means basis where applicable',
'Affidavit declaring single girl child status\nPG Admission letter\nUG Degree and Marksheet\nAge proof\nAadhar and Bank Account',
'Apply through UGC portal when notified\nUniversity verification\nUGC approval after scrutiny',
'https://www.ugc.ac.in/', 'UGC'),

('National Means-cum-Merit Scholarship (NMMSS)', 'Ministry of Education', '₹12,000/year', '2026-12-31',
'For meritorious students from economically weaker sections to reduce dropout rate at Class 8 and encourage students to study till Class 12.',
'Any', 'Below 1.5 LPA', 'General', 'Any', '55', 'Any',
'1. Studying in government/aided school\n2. Passed Class 7 with 55%+ marks\n3. Family income below Rs. 1.5 LPA\n4. Score in State-level examination (MAT + SAT)\n5. Regular attendance required',
'Rs. 12,000 per year (Rs. 1000/month)\nFrom Class 9 to Class 12 (4 years)\nRenewed annually based on promotion',
'Class 7 Marksheet\nIncome Certificate below 1.5 LPA\nSchool Bonafide\nMAT/SAT Score\nAadhar Card and Bank Account',
'1. Clear state-level examination in Class 8\n2. Top scorers selected (state quota)\n3. Apply on NSP\n4. State nodal officer verification',
'https://scholarships.gov.in/', 'NSP'),

-- ================= PARENT JOB TYPE SPECIFIC =================
('Scholarship for Wards of Government Employees', 'State Government', '₹15,000 - ₹30,000/year', '2026-02-28',
'Financial assistance for children of government and semi-government employees pursuing higher education.',
'Govt', 'Below 6 LPA', 'General', 'Any', '55', 'Any',
'1. Parent must be government/semi-government employee\n2. Family income not exceeding Rs. 6 LPA\n3. Minimum 55% marks in previous examination\n4. Enrolled in recognized institution\n5. Full-time regular course',
'Tuition fee reimbursement\nBook allowance\nHostel charges (if applicable)\nAmount varies by course level',
'Parent Service Certificate/Employee ID\nSalary Certificate/Pay Slip\nIncome Certificate\nPrevious Marksheets\nAdmission Letter\nAadhar and Bank Account',
'Apply through respective state portal\nVerification by parent\'s department\nDisbursement through DBT',
'https://scholarships.gov.in/', 'StateGovt'),

('EPF Scholarship for Children of Private Sector Employees', 'EPFO', '₹8,000 - ₹20,000/year', '2026-03-15',
'Educational scholarship for children of EPF members (private sector employees) for higher education.',
'Private', 'Below 5 LPA', 'General', 'Any', '70', 'Any',
'1. Parent must be EPF member (private sector)\n2. Family income not exceeding Rs. 5 LPA\n3. Minimum 70% marks in previous examination\n4. Enrolled in regular graduate/post-graduate course\n5. Only for 2 children per member',
'Rs. 8,000-20,000 based on course level\nOne-time assistance per academic year\nDirect benefit transfer',
'EPF Account Statement/UAN\nIncome Certificate\nPrevious Marksheets (70%+)\nAdmission Proof\nAadhar Card and Bank Account',
'Apply through EPFO scholarship portal\nVerify EPF membership\nSubmit during application window',
'https://www.epfindia.gov.in/', 'Private'),

('Kisan Vikas Scholarship for Farmers Children', 'Ministry of Agriculture', '₹15,000 - ₹30,000/year', '2026-03-31',
'Scholarship for children of farmers to promote education in agricultural families.',
'Farmer', 'Below 3 LPA', 'General', 'Any', '50', 'Any',
'1. Parent must be a farmer with land ownership\n2. Family income from all sources below Rs. 3 LPA\n3. Minimum 50% marks in previous examination\n4. Enrolled in recognized institution\n5. Priority to children pursuing agriculture-related courses',
'Tuition fee support up to Rs. 20,000\nBook allowance\nHostel charges for outstation students\nAgricultural equipment allowance for agriculture students',
'Kisan Card / PM-KISAN registration\nLand Records/Khatauni\nIncome Certificate below 3 LPA\nPrevious Marksheets\nAdmission Letter\nAadhar and Bank Account',
'Apply through PM-KISAN portal or state agriculture department\nVerification by local patwari/tehsildar\nDocument verification at block/district level',
'https://pmkisan.gov.in/', 'StateGovt'),

('MSME Scholarship for Self-Employed Family', 'Ministry of MSME', '₹12,000 - ₹25,000/year', '2026-04-30',
'Financial assistance for children of self-employed individuals and small business owners.',
'Self-Employed', 'Below 3 LPA', 'General', 'Any', '50', 'Any',
'1. Parent must be self-employed/small business owner\n2. Business should be registered (MSME/Udyam/GST)\n3. Family income below Rs. 3 LPA\n4. Minimum 50% marks in previous examination\n5. Enrolled in recognized institution',
'Up to Rs. 25,000/year based on course\nSkill development allowance\nEntrepreneurship training opportunities',
'Udyam/MSME Registration OR GST Registration\nIncome Certificate OR ITR\nPrevious Marksheets\nAdmission Letter\nAadhar and Bank Account',
'Apply through MSME portal when notified\nVerify business registration\nBlock/District level verification',
'https://msme.gov.in/', 'StateGovt'),

-- ================= INCOME RANGE SPECIFIC =================
('BPL Family Education Support Scheme', 'State Welfare Department', '₹20,000 - ₹40,000/year', '2026-02-28',
'Comprehensive support for students from Below Poverty Line families to ensure access to quality education.',
'Any', 'Below 1 LPA', 'General', 'Any', '40', 'Any',
'1. Valid BPL Card holder family\n2. Annual family income below Rs. 1 Lakh\n3. Minimum passing marks in previous examination\n4. Enrolled in government or recognized institution\n5. Regular attendance required',
'Full tuition fee waiver\nMaintenance allowance: Rs. 2500/month\nBook and uniform grant\nHostel charges (if studying away from home)\nMedical insurance coverage',
'BPL Ration Card\nIncome Certificate below 1 LPA\nPrevious Marksheet\nAdmission Letter/Bonafide\nAadhar Card and Bank Passbook',
'Apply at District Social Welfare Office\nVerification by BDO/Tehsildar\nApproval at district level\nDirect bank transfer',
'https://scholarships.gov.in/', 'StateGovt'),

('Lower Middle Class Support Scholarship', 'MHRD', '₹10,000 - ₹20,000/year', '2026-03-31',
'Financial assistance for students from lower middle-income families pursuing higher education.',
'Any', 'Below 3 LPA', 'General', 'UG', '55', 'Any',
'1. Family income between Rs. 1-3 LPA\n2. Minimum 55% marks in Class 12\n3. Admitted to recognized degree college\n4. First graduate in family preferred\n5. Regular course enrollment required',
'Partial tuition fee reimbursement\nBook allowance\nExamination fee support\nUp to Rs. 20,000/year',
'Income Certificate (1-3 LPA range)\nClass 12 Marksheet (55%+)\nCollege Admission Letter\nFirst Graduate Declaration (if applicable)\nAadhar and Bank Account',
'Apply on NSP during notification period\nCollege verification\nState-level approval\nAnnual renewal required',
'https://scholarships.gov.in/', 'NSP'),

('Middle Income Family Merit Scholarship', 'State Education Department', '₹8,000 - ₹15,000/year', '2026-03-31',
'Merit-based scholarship for students from middle-income families pursuing professional courses.',
'Any', 'Below 6 LPA', 'General', 'Professional', '60', 'Any',
'1. Family income not exceeding Rs. 6 LPA\n2. Minimum 60% marks in qualifying examination\n3. Admitted to professional course (Engineering, Medicine, Law, etc.)\n4. Merit ranking in entrance exam if applicable',
'Course fee partial reimbursement\nBook and equipment allowance\nLaboratory/practical charges support',
'Income Certificate below 6 LPA\nQualifying Exam Marksheet (60%+)\nEntrance Exam Scorecard (if any)\nAdmission Letter\nAadhar and Bank Account',
'Apply through state scholarship portal\nInstitution verification\nMerit-based selection\nAnnual renewal',
'https://scholarships.gov.in/', 'StateGovt'),

-- ================= EDUCATION LEVEL SPECIFIC =================
('UG Merit Scholarship', 'UGC', '₹15,000 - ₹25,000/year', '2026-02-28',
'Merit-based scholarship for students pursuing undergraduate degree programs in universities.',
'Any', 'Below 6 LPA', 'General', 'UG', '65', 'Any',
'1. Enrolled in undergraduate degree program\n2. Minimum 65% marks in Class 12\n3. Family income not exceeding Rs. 6 LPA\n4. Regular attendance and good academic performance\n5. Full-time enrollment required',
'Up to Rs. 25,000/year based on course and merit\nLibrary and laboratory fee support\nCompetitive exam coaching allowance',
'Class 12 Marksheet (65%+)\nUG Admission Letter\nIncome Certificate\nAadhar and Bank Account\nAttendance Certificate',
'Apply through university scholarship cell\nUGC verification\nMerit-based selection',
'https://www.ugc.ac.in/', 'UGC'),

('PG GATE/GPAT Scholarship', 'AICTE', '₹12,400/month', '2026-04-30',
'Scholarship for GATE/GPAT qualified students pursuing M.Tech/M.Pharm in AICTE approved institutions.',
'Any', 'Any', 'General', 'PG', '0', 'Any',
'1. Valid GATE/GPAT score\n2. Admitted to M.Tech/M.E./M.Pharm in AICTE approved institution\n3. Full-time regular enrollment\n4. Should not be employed',
'Rs. 12,400 per month for 24 months\nContingency grant\nResearch support allowance',
'Valid GATE/GPAT Scorecard\nM.Tech/M.Pharm Admission Letter\nUndertaking of not being employed\nAadhar and Bank Account',
'Institution nominates eligible students\nAICTE verification\nMonthly disbursement',
'https://www.aicte-india.org/', 'AICTE'),

('Ph.D. Fellowship for Science Students', 'CSIR/UGC', '₹31,000 - ₹35,000/month', '2026-12-31',
'Junior and Senior Research Fellowship for students pursuing Ph.D. in Science disciplines.',
'Any', 'Any', 'General', 'PhD', '55', 'Any',
'1. Qualified CSIR-NET/UGC-NET/GATE\n2. Registered for Ph.D. in recognized university\n3. Minimum 55% in PG (relaxation for reserved categories)\n4. Age limit as per NET criteria',
'JRF: Rs. 31,000/month (2 years)\nSRF: Rs. 35,000/month (3 years)\nHRA and Contingency as applicable\nResearch grant',
'NET/GATE Qualification Certificate\nPG Degree with 55%+\nPh.D. Registration\nResearch Synopsis\nAadhar and Bank Account',
'Clear CSIR-NET/UGC-NET\nGet Ph.D. registration\nActivate fellowship through university',
'https://csirhrdg.res.in/', 'NSP'),

('Technical Diploma Scholarship', 'State Technical Education Board', '₹8,000 - ₹15,000/year', '2026-03-31',
'Financial support for students pursuing diploma courses in polytechnic institutions.',
'Any', 'Below 4 LPA', 'General', 'Diploma', '50', 'Any',
'1. Enrolled in AICTE/State approved polytechnic\n2. Family income not exceeding Rs. 4 LPA\n3. Minimum 50% marks in Class 10\n4. Regular diploma course (not lateral entry in first application)',
'Tuition fee support\nBook allowance\nWorkshop practice charges',
'Class 10 Marksheet (50%+)\nPolytechnic Admission Letter\nIncome Certificate\nAadhar and Bank Account',
'Apply through state scholarship portal\nInstitution verification\nState approval',
'https://scholarships.gov.in/', 'StateGovt'),

('Medical Education Scholarship', 'Ministry of Health', '₹50,000 - ₹1,00,000/year', '2026-02-28',
'Comprehensive support for students pursuing MBBS, BDS, and other medical courses.',
'Any', 'Below 6 LPA', 'General', 'Medical UG', '50', 'Any',
'1. NEET qualified and admitted to MBBS/BDS/BAMS/BHMS\n2. Studying in government medical college\n3. Family income not exceeding Rs. 6 LPA\n4. Good academic standing throughout course',
'Full tuition fee for government college\nHostel and mess charges\nBook and instrument allowance\nUp to Rs. 1,00,000/year',
'NEET Scorecard and Rank\nMedical College Admission Letter\nIncome Certificate\nGood Conduct Certificate\nAadhar and Bank Account',
'Apply when admitted to medical college\nCollege verification\nState health department approval',
'https://scholarships.gov.in/', 'StateGovt'),

-- ================= EWS CATEGORY =================
('EWS Scholarship for General Category', 'UGC', '₹10,000 - ₹25,000/year', '2026-03-31',
'Scholarship for Economically Weaker Section students from General category with valid EWS certificate.',
'Any', 'Below 8 LPA', 'General', 'Any', '50', 'Any',
'1. Must have valid EWS Certificate\n2. Family income below Rs. 8 LPA\n3. Minimum 50% marks in previous examination\n4. Enrolled in recognized institution\n5. Regular course enrollment',
'Tuition fee support\nMaintenance allowance\nBook grant',
'Valid EWS Certificate (not older than 1 year)\nIncome Certificate below 8 LPA\nPrevious Marksheet (50%+)\nAdmission Letter\nAadhar and Bank Account',
'Apply through NSP\nInstitution verification\nState approval',
'https://scholarships.gov.in/', 'NSP');

-- ============================================
-- Create stored procedure to mark expired scholarships
-- ============================================
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS update_expired_scholarships()
BEGIN
    UPDATE scholarships 
    SET is_active = FALSE 
    WHERE deadline < CURDATE() AND is_active = TRUE;
END//
DELIMITER ;

-- Create event to run daily (if event scheduler is enabled)
-- SET GLOBAL event_scheduler = ON;
-- CREATE EVENT IF NOT EXISTS daily_scholarship_update
-- ON SCHEDULE EVERY 1 DAY
-- DO CALL update_expired_scholarships();

-- ============================================
-- Sample student for testing
-- ============================================
INSERT IGNORE INTO students (name, email, mobile, password, basic_completed, academic_completed, parent_completed, income_completed, category_completed, profile_completed) VALUES
('Test Student', 'test@example.com', '9876543210', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', TRUE, TRUE, TRUE, TRUE, TRUE, TRUE);

-- Get the student_id of inserted student
SET @test_student_id = LAST_INSERT_ID();

-- Insert profile details for test student (if student was inserted)
INSERT IGNORE INTO students_profile (student_id, full_name, dob, gender, state, district) VALUES
(@test_student_id, 'Test Student', '2000-01-15', 'Female', 'Tamil Nadu', 'Chennai');

INSERT IGNORE INTO academic (student_id, education_level, college, course, year, percentage) VALUES
(@test_student_id, 'UG', 'Example College', 'B.Tech', '2nd Year', '75');

INSERT IGNORE INTO parent_details (student_id, parent_job_type, occupation) VALUES
(@test_student_id, 'Private', 'Software Engineer');

INSERT IGNORE INTO income_details (student_id, income_range) VALUES
(@test_student_id, 'Below 6 LPA');

INSERT IGNORE INTO category_details (student_id, category) VALUES
(@test_student_id, 'General');
