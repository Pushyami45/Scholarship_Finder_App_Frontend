-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 30, 2025 at 09:23 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `scholarshipfinder`
--

-- --------------------------------------------------------

--
-- Table structure for table `academic`
--

CREATE TABLE `academic` (
  `students_id` int(11) NOT NULL,
  `education_level` varchar(50) NOT NULL,
  `college` varchar(200) NOT NULL,
  `course` varchar(100) NOT NULL,
  `year` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `academic`
--

INSERT INTO `academic` (`students_id`, `education_level`, `college`, `course`, `year`) VALUES
(1, 'Undergraduate', 'ABC Engineering College', 'B.Tech Computer Science', '2nd Year');

-- --------------------------------------------------------

--
-- Table structure for table `admin`
--

CREATE TABLE `admin` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `email` varchar(100) NOT NULL,
  `mobile` varchar(10) NOT NULL,
  `password` varchar(255) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `admin`
--

INSERT INTO `admin` (`id`, `username`, `email`, `mobile`, `password`, `created_at`) VALUES
(1, 'pushyamireddy4533', 'pushyamireddy4533@gmail.com', '6301632924', 'P123', '2025-12-08 03:43:37'),
(3, 'trisha', 'trisha4533@gmail.com', '6301632924', '$2y$10$n/e9oQxQao/UQ8aiScWDjuwhKZib4I8CY4RdmIshjQaitXJ3ScqQ6', '2025-12-08 04:23:39');

-- --------------------------------------------------------

--
-- Table structure for table `applications`
--

CREATE TABLE `applications` (
  `id` int(11) NOT NULL,
  `student_id` int(11) NOT NULL,
  `scholarship_id` int(11) NOT NULL,
  `status` enum('Pending','Approved','Rejected') DEFAULT 'Pending',
  `applied_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `applications`
--

INSERT INTO `applications` (`id`, `student_id`, `scholarship_id`, `status`, `applied_at`) VALUES
(2, 1, 2, 'Pending', '2025-12-08 04:48:40');

-- --------------------------------------------------------

--
-- Table structure for table `category_details`
--

CREATE TABLE `category_details` (
  `students_id` int(11) NOT NULL,
  `category` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `category_details`
--

INSERT INTO `category_details` (`students_id`, `category`) VALUES
(1, 'General');

-- --------------------------------------------------------

--
-- Table structure for table `income_details`
--

CREATE TABLE `income_details` (
  `students_id` int(11) NOT NULL,
  `income_range` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `income_details`
--

INSERT INTO `income_details` (`students_id`, `income_range`) VALUES
(1, 'Below 2.5 Lakh');

-- --------------------------------------------------------

--
-- Table structure for table `parent_details`
--

CREATE TABLE `parent_details` (
  `students_id` int(11) NOT NULL,
  `parent_job_type` varchar(50) NOT NULL,
  `occupation` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `parent_details`
--

INSERT INTO `parent_details` (`students_id`, `parent_job_type`, `occupation`) VALUES
(1, 'Private Employee', 'Software Engineer');

-- --------------------------------------------------------

--
-- Table structure for table `saved_scholarships`
--

CREATE TABLE `saved_scholarships` (
  `id` int(11) NOT NULL,
  `students_id` int(11) NOT NULL,
  `scholarship_id` int(11) NOT NULL,
  `saved_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `scholarships`
--

CREATE TABLE `scholarships` (
  `id` int(11) NOT NULL,
  `name` varchar(255) NOT NULL,
  `provider` varchar(255) NOT NULL,
  `amount` varchar(100) DEFAULT NULL,
  `deadline` date DEFAULT NULL,
  `description` text DEFAULT NULL,
  `parent_job_type` varchar(50) NOT NULL,
  `income_range` varchar(50) NOT NULL,
  `category` varchar(50) NOT NULL,
  `education_level` varchar(50) NOT NULL,
  `eligibility_criteria` text DEFAULT NULL,
  `benefits` text DEFAULT NULL,
  `documents_required` text DEFAULT NULL,
  `application_process` text DEFAULT NULL,
  `contact_info` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `scholarships`
--

INSERT INTO `scholarships` (`id`, `name`, `provider`, `amount`, `deadline`, `description`, `parent_job_type`, `income_range`, `category`, `education_level`, `eligibility_criteria`, `benefits`, `documents_required`, `application_process`, `contact_info`, `created_at`) VALUES
(2, 'National Scholarship Portal - Post-Matric', 'Ministry of Social Justice', '₹5,000-₹20,000', '2025-03-31', 'Post-matric scholarship for SC/ST/OBC students', 'Any', 'Below 2.5 Lakh', 'ST', 'Undergraduate', 'Must belong to SC/ST/OBC category, Studying post-matric courses', 'Tuition fee and maintenance allowance', 'Caste certificate, Income certificate, Admission letter, Bank details', 'Online application via NSP', 'nsp.gov.in', '2025-12-08 03:43:37'),
(3, 'Prime Minister Scholarship Scheme', 'Ministry of Defence', '₹25,000-₹30,000', '2025-02-28', 'Scholarship for wards of Armed Forces personnel', 'Government Employee', 'Any', 'General', 'Undergraduate', 'Children of ex-servicemen and serving personnel', 'Annual scholarship for professional courses', 'Service certificate, Marksheets, Aadhar card', 'Apply through KSB portal', 'ksb.gov.in', '2025-12-08 03:43:37'),
(4, 'Central Sector Scheme', 'Ministry of Education', '₹10,000-₹20,000', '2025-04-30', 'Merit-cum-means scholarship for students', 'Any', 'Below 4.5 Lakh', 'General', 'Undergraduate', 'Minimum 80% in Class 12, Family income below 4.5 lakhs', 'Financial support for higher education', 'Income certificate, Class 12 marksheet, College admission proof', 'Online via NSP', 'scholarships.gov.in', '2025-12-08 03:43:37'),
(5, 'AICTE Pragati Scholarship', 'AICTE', '₹50,000', '2025-03-15', 'Scholarship for girl students in technical education', 'Any', 'Below 8 Lakh', 'General', 'Undergraduate', 'Female students, Technical courses, Family income below 8 lakhs', 'Tuition fee reimbursement', 'Income certificate, Admission letter, Aadhar, Bank passbook', 'Apply through AICTE portal', 'aicte-india.org', '2025-12-08 03:43:37'),
(6, 'AICTE Saksham Scholarship', 'AICTE', '₹50,000', '2025-03-15', 'Scholarship for differently-abled students', 'Any', 'Below 8 Lakh', 'PWD', 'Undergraduate', 'Physically challenged students in technical courses', 'Full tuition fee coverage', 'Disability certificate, Income proof, College admission', 'AICTE online portal', 'aicte-india.org', '2025-12-08 03:43:37'),
(7, 'UGC Scholarship for SC/ST', 'University Grants Commission', '₹20,000-₹25,000', '2025-05-31', 'Scholarship for SC/ST students pursuing higher education', 'Any', 'Below 2.5 Lakh', 'SC', 'Postgraduate', 'SC/ST students enrolled in postgraduate courses', 'Monthly stipend and contingency', 'Caste certificate, Enrollment proof, Bank details', 'Apply through university', 'ugc.ac.in', '2025-12-08 03:43:37'),
(8, 'Maulana Azad National Fellowship', 'UGC', '₹31,000 per month', '2025-06-30', 'Fellowship for minority students in MPhil/PhD', 'Any', 'Any', 'Minority', 'PhD', 'Minority community students pursuing research', 'Monthly fellowship and contingency grant', 'Minority certificate, NET/GATE score, Research proposal', 'Online application through UGC', 'ugc.ac.in', '2025-12-08 03:43:37'),
(9, 'Indira Gandhi Scholarship', 'UGC', '₹2,000-₹3,000', '2025-04-15', 'Single girl child scholarship', 'Any', 'Any', 'General', 'Postgraduate', 'Must be the only girl child in family', 'Financial assistance for PG courses', 'Single girl child certificate, Marksheets, College ID', 'Apply via NSP portal', 'ugc.ac.in', '2025-12-08 03:43:37'),
(10, 'National Means cum Merit Scholarship', 'Department of School Education', '₹12,000 per annum', '2025-03-31', 'Scholarship for meritorious students from economically weaker sections', 'Any', 'Below 3.5 Lakh', 'General', 'Class 9-12', 'Class 8 passed with 55% marks, Annual income below 3.5 lakhs', 'Annual scholarship of ₹12,000', 'Income certificate, Class 8 marksheet, School bonafide', 'State-wise application process', 'education.gov.in', '2025-12-08 03:43:37'),
(11, 'AP Jagananna Vidya Deevena', 'Andhra Pradesh Govt', '₹15,000-₹20,000', '2025-04-30', 'Fee reimbursement for students in AP', 'Any', 'Below 2.5 Lakh', 'General', 'Undergraduate', 'Students studying in AP colleges', 'Complete tuition fee reimbursement', 'Income certificate, College fee receipt, Bank passbook', 'Apply through AP online portal', 'ap.gov.in', '2025-12-08 03:43:37'),
(12, 'Telangana Minority Scholarship', 'Telangana Govt', '₹10,000-₹30,000', '2025-03-31', 'Scholarship for minority students in Telangana', 'Any', 'Below 2 Lakh', 'Minority', 'Undergraduate', 'Minority community students studying in TS', 'Fee reimbursement and stipend', 'Minority certificate, Income proof, Enrollment certificate', 'TS ePass portal', 'telanganaepass.cgg.gov.in', '2025-12-08 03:43:37'),
(13, 'Karnataka Vidyanidhi Scholarship', 'Karnataka Govt', '₹20,000', '2025-05-15', 'Merit scholarship for Karnataka students', 'Any', 'Below 5 Lakh', 'General', 'Undergraduate', 'Domicile of Karnataka, Merit-based selection', 'Annual scholarship amount', 'Domicile certificate, Marksheets, College admission proof', 'Online via Karnataka portal', 'ssp.karnataka.gov.in', '2025-12-08 03:43:37'),
(14, 'Tamil Nadu Post Matric Scholarship', 'Tamil Nadu Govt', '₹1,000-₹3,000 per month', '2025-04-30', 'Scholarship for TN students in post-matric courses', 'Any', 'Below 2.5 Lakh', 'BC', 'Undergraduate', 'Students from backward classes', 'Monthly maintenance allowance', 'Community certificate, Income certificate, College ID', 'TN scholarship portal', 'tn.gov.in', '2025-12-08 03:43:37'),
(15, 'Maharashtra EBC Scholarship', 'Maharashtra Govt', '₹15,000-₹51,000', '2025-03-31', 'Scholarship for EBC students', 'Any', 'Below 8 Lakh', 'OBC', 'Undergraduate', 'Economically Backward Class students', 'Tuition fee and maintenance', 'EBC certificate, Income proof, College documents', 'Mahadbt portal', 'mahadbt.gov.in', '2025-12-08 03:43:37'),
(16, 'West Bengal Kanyashree Prakalpa', 'West Bengal Govt', '₹1,000 annually', '2025-04-30', 'Scholarship for girls to continue education', 'Any', 'Any', 'General', 'Class 8-12', 'Girl students aged 13-18 years', 'Annual grant and one-time grant', 'School certificate, Bank account, Age proof', 'Apply through school', 'wbkanyashree.gov.in', '2025-12-08 03:43:37'),
(17, 'UP Scholarship Pre-Matric', 'Uttar Pradesh Govt', '₹3,000-₹4,000', '2025-03-31', 'Pre-matric scholarship for UP students', 'Any', 'Below 2 Lakh', 'SC', 'Class 9-10', 'SC/ST/OBC students studying in classes 9-10', 'Maintenance allowance', 'Caste certificate, Income certificate, School ID', 'UP scholarship portal', 'scholarship.up.gov.in', '2025-12-08 03:43:37'),
(18, 'Bihar Post Matric Scholarship', 'Bihar Govt', '₹5,000-₹10,000', '2025-04-15', 'Post-matric scholarship for Bihar students', 'Any', 'Below 2.5 Lakh', 'ST', 'Undergraduate', 'ST students from Bihar', 'Education and maintenance allowance', 'Tribal certificate, Income proof, College enrollment', 'Bihar state portal', 'scholarship.bihar.gov.in', '2025-12-08 03:43:37'),
(19, 'Gujarat Mukhyamantri Yuva Swavalamban Yojana', 'Gujarat Govt', 'Up to ₹1,00,000', '2025-03-31', 'Interest subsidy on education loans', 'Any', 'Below 6 Lakh', 'General', 'Undergraduate', 'Students taking education loans', 'Interest subsidy on loan', 'Loan sanction letter, Income certificate, College admission', 'Online application', 'digitalgujarat.gov.in', '2025-12-08 03:43:37'),
(20, 'Rajasthan Ambedkar DBT Voucher Yojana', 'Rajasthan Govt', '₹5,000-₹10,000', '2025-04-30', 'Scholarship for SC/ST/OBC students', 'Any', 'Below 2.5 Lakh', 'OBC', 'Undergraduate', 'SC/ST/OBC students studying in Rajasthan', 'Financial assistance for education', 'Caste certificate, Income proof, College documents', 'SSO Rajasthan portal', 'sje.rajasthan.gov.in', '2025-12-08 03:43:37'),
(21, 'Tata Scholarship for Cornell University', 'Tata Education Trust', 'Full tuition', '2025-01-15', 'Scholarship for Indian students at Cornell', 'Any', 'Any', 'General', 'Undergraduate', 'Admission to Cornell University, Indian citizen', 'Full tuition and expenses', 'Cornell admission letter, Financial documents', 'Apply through Cornell', 'tataeducation.com', '2025-12-08 03:43:37'),
(22, 'Reliance Foundation Scholarship', 'Reliance Foundation', '₹2,00,000', '2025-03-31', 'Undergraduate scholarship program', 'Any', 'Below 6 Lakh', 'General', 'Undergraduate', 'Class 12 passed with good marks, Family income below 6 lakhs', 'Financial support for graduation', 'Marksheets, Income certificate, College admission', 'Online application', 'reliancefoundation.org', '2025-12-08 03:43:37'),
(23, 'Aditya Birla Scholarship', 'Aditya Birla Group', '₹1,50,000', '2025-04-15', 'Scholarship for IIT/IIM students', 'Any', 'Any', 'General', 'Undergraduate', 'Students admitted to top IITs and IIMs', 'Annual scholarship amount', 'Admission letter, Academic records', 'Apply through institution', 'adityabirla.com', '2025-12-08 03:43:37'),
(24, 'Sitaram Jindal Scholarship', 'Sitaram Jindal Foundation', '₹50,000-₹1,00,000', '2025-03-31', 'Scholarship for meritorious students', 'Any', 'Below 4.5 Lakh', 'General', 'Undergraduate', 'Minimum 60% marks, Financial need', 'Annual scholarship for 4 years', 'Marksheets, Income certificate, Recommendation letter', 'Online application', 'sitaramjindalfoundation.org', '2025-12-08 03:43:37'),
(25, 'HDFC Educational Crisis Scholarship', 'HDFC Bank', '₹10,000-₹25,000', '2025-04-30', 'Support for students facing financial crisis', 'Any', 'Below 2.5 Lakh', 'General', 'Undergraduate', 'Students facing sudden financial crisis', 'One-time financial support', 'Crisis proof documents, Income certificate, College ID', 'Buddy4Study portal', 'hdfcbank.com', '2025-12-08 03:43:37'),
(26, 'Google India Scholarship', 'Google', '$1,000', '2025-02-28', 'Scholarship for computer science students', 'Any', 'Any', 'General', 'Undergraduate', 'Women and underrepresented groups in CS', 'Financial award for education', 'Academic transcripts, Essays, Recommendation', 'Online via Google portal', 'google.com/scholarships', '2025-12-08 03:43:37'),
(27, 'Amazon WOW Scholarship', 'Amazon', '₹40,000-₹60,000', '2025-03-15', 'Scholarship for women in engineering', 'Any', 'Below 5 Lakh', 'General', 'Undergraduate', 'Female students in engineering from tier 2/3 colleges', 'Financial support and mentorship', 'Engineering enrollment proof, Income certificate', 'Apply online', 'amazon.jobs', '2025-12-08 03:43:37'),
(28, 'Facebook Fellowship', 'Facebook/Meta', '$42,000', '2025-01-31', 'PhD fellowship program', 'Any', 'Any', 'General', 'PhD', 'PhD students in CS and related fields', 'Two years of fellowship support', 'PhD enrollment, Research proposal, Recommendations', 'Online application', 'research.facebook.com', '2025-12-08 03:43:37'),
(29, 'Dell Scholars Program', 'Dell Foundation', '$20,000', '2025-12-31', 'Scholarship for undergraduate students', 'Any', 'Below 5 Lakh', 'General', 'Undergraduate', 'First-generation college students', 'Multi-year scholarship', 'Academic records, Financial documents, Essays', 'Online portal', 'dellscholars.org', '2025-12-08 03:43:37'),
(30, 'Adobe Research Women in Technology', 'Adobe', '₹2,50,000', '2025-02-28', 'Scholarship for women in technology', 'Any', 'Any', 'General', 'Postgraduate', 'Female students in MS/PhD in technology', 'Financial award and internship opportunity', 'Academic transcripts, Research statement', 'Adobe careers portal', 'adobe.com', '2025-12-08 03:43:37'),
(31, 'K C Mahindra Scholarship', 'K C Mahindra Foundation', 'Up to ₹5,00,000', '2025-03-31', 'Scholarship for postgraduate studies abroad', 'Any', 'Below 7 Lakh', 'General', 'Postgraduate', 'Students seeking higher education abroad', 'Financial grant for education', 'Admission letter, GRE/GMAT scores, Financial documents', 'Online application', 'kcmet.org', '2025-12-08 03:43:37'),
(32, 'Inlaks Shivdasani Scholarship', 'Inlaks Foundation', 'Up to $100,000', '2025-01-15', 'Scholarship for studies in USA, UK, Europe', 'Any', 'Any', 'General', 'Postgraduate', 'Students with admission to top universities abroad', 'Full scholarship including living expenses', 'Admission letters, Academic transcripts, Essays', 'Online portal', 'inlaksfoundation.org', '2025-12-08 03:43:37'),
(33, 'Narotam Sekhsaria Scholarship', 'Narotam Sekhsaria Foundation', '₹2,00,000 per year', '2025-02-28', 'Scholarship for pure sciences students', 'Any', 'Below 4.5 Lakh', 'General', 'Undergraduate', 'Students in pure sciences from premier institutions', 'Multi-year financial support', 'Admission proof, Academic records, Income certificate', 'Foundation website', 'nsfoundation.co.in', '2025-12-08 03:43:37'),
(34, 'JN Tata Endowment', 'JN Tata Trust', 'Loan scholarship', '2025-04-30', 'Interest-free loan for higher studies', 'Any', 'Any', 'General', 'Postgraduate', 'Students going abroad for higher education', 'Interest-free educational loan', 'Admission letter, Academic records, Financial plan', 'Online application', 'jntataendowment.org', '2025-12-08 03:43:37'),
(35, 'Swami Dayanand Education Foundation', 'SDEF', '₹50,000-₹1,50,000', '2025-03-31', 'Merit-cum-means scholarship', 'Any', 'Below 4.5 Lakh', 'General', 'Undergraduate', 'Meritorious students from low-income families', 'Annual scholarship amount', 'Marksheets, Income certificate, College documents', 'Foundation portal', 'sdef.co.in', '2025-12-08 03:43:37'),
(36, 'Maulana Azad Education Foundation', 'MAEF', '₹20,000', '2025-04-30', 'Scholarship for minority students', 'Any', 'Below 2.5 Lakh', 'Minority', 'Undergraduate', 'Students from minority communities', 'Financial assistance for education', 'Minority certificate, Income proof, Academic records', 'Online application', 'maef.nic.in', '2025-12-08 03:43:37'),
(37, 'Pre-Matric Scholarship for Minorities', 'Ministry of Minority Affairs', '₹1,000-₹5,700', '2025-03-31', 'Pre-matric scholarship for minority students', 'Any', 'Below 1 Lakh', 'Minority', 'Class 1-10', 'Minority community students', 'Maintenance allowance', 'Minority certificate, Income certificate, School ID', 'NSP portal', 'nsp.gov.in', '2025-12-08 03:43:37'),
(38, 'Post-Matric Scholarship for Minorities', 'Ministry of Minority Affairs', '₹5,000-₹20,000', '2025-03-31', 'Post-matric scholarship for minorities', 'Any', 'Below 2 Lakh', 'Minority', 'Undergraduate', 'Minority students in post-matric courses', 'Tuition fee and maintenance', 'Minority certificate, Income proof, College enrollment', 'NSP portal', 'nsp.gov.in', '2025-12-08 03:43:37'),
(39, 'Begum Hazrat Mahal Scholarship', 'Maulana Azad Foundation', '₹10,000-₹12,000', '2025-04-15', 'Scholarship for girl students from minority communities', 'Any', 'Any', 'Minority', 'Class 9-12', 'Girl students from minority communities', 'Annual scholarship amount', 'Minority certificate, School certificate, Bank details', 'NSP portal', 'nsp.gov.in', '2025-12-08 03:43:37'),
(40, 'National Fellowship for OBC', 'UGC', '₹31,000 per month', '2025-06-30', 'Fellowship for OBC students in research', 'Any', 'Any', 'OBC', 'PhD', 'OBC students pursuing PhD', 'Monthly fellowship and contingency', 'OBC certificate, NET score, Research proposal', 'UGC portal', 'ugc.ac.in', '2025-12-08 03:43:37'),
(41, 'INSPIRE Scholarship', 'DST', '₹80,000 per annum', '2025-04-30', 'Scholarship for science students', 'Any', 'Any', 'General', 'Undergraduate', 'Top 1% students in Class 12 pursuing basic sciences', 'Annual scholarship for 5 years', 'Class 12 marksheet, College admission in science', 'Online via DST portal', 'inspire-dst.gov.in', '2025-12-08 03:43:37'),
(42, 'KVPY Fellowship', 'IISc Bangalore', '₹5,000-₹7,000 per month', '2025-12-31', 'Fellowship for science students', 'Any', 'Any', 'General', 'Undergraduate', 'Students selected through KVPY exam', 'Monthly fellowship and contingency', 'KVPY selection letter, College enrollment', 'Apply through IISc', 'kvpy.iisc.ernet.in', '2025-12-08 03:43:37'),
(43, 'AICTE PG Scholarship', 'AICTE', '₹12,400 per month', '2025-03-15', 'Scholarship for GATE qualified students', 'Any', 'Any', 'General', 'Postgraduate', 'GATE qualified students in MTech/MPharm', 'Monthly stipend for 2 years', 'GATE scorecard, Admission letter, Bank details', 'Institute-based application', 'aicte-india.org', '2025-12-08 03:43:37'),
(44, 'Saksham Scholarship (Law)', 'Universal Legal', '₹1,50,000', '2025-02-28', 'Scholarship for law students', 'Any', 'Below 6 Lakh', 'General', 'Undergraduate', 'Students pursuing LLB/BA LLB', 'Annual scholarship amount', 'Law college admission, Income certificate, Essays', 'Online application', 'universallegal.in', '2025-12-08 03:43:37'),
(45, 'NFDC Scholarship for Medical Students', 'NFDC', '₹50,000', '2025-04-30', 'Scholarship for medical students from financially weak backgrounds', 'Any', 'Below 3 Lakh', 'General', 'Undergraduate', 'MBBS/BDS students', 'Financial support for medical education', 'Medical college admission, Income certificate', 'Online portal', 'nfdc.co.in', '2025-12-08 03:43:37'),
(46, 'PM Kaushal Vikas Yojana', 'Ministry of Skill Development', 'Free training + ₹1,500 stipend', '2025-12-31', 'Skill development training program', 'Any', 'Below 3 Lakh', 'General', 'Class 10-12', 'Youth seeking skill training', 'Free training and placement support', 'Educational certificate, Aadhar card', 'Nearest training center', 'pmkvyofficial.org', '2025-12-08 03:43:37'),
(47, 'AICTE Training And Learning (ATAL)', 'AICTE', 'Free training', '2025-12-31', 'Faculty development program', 'Any', 'Any', 'General', 'Faculty', 'Engineering college faculty', 'Free online training courses', 'Faculty ID, Institute approval', 'ATAL portal', 'aicte-india.org', '2025-12-08 03:43:37'),
(48, 'Digital India Scholarship', 'Ministry of Electronics & IT', '₹25,000', '2025-03-31', 'Scholarship for IT/Computer Science students', 'Any', 'Below 5 Lakh', 'General', 'Undergraduate', 'Students in IT/CS courses', 'Financial support for tech education', 'College enrollment, Income certificate, Academic records', 'Digital India portal', 'digitalindia.gov.in', '2025-12-08 03:43:37'),
(49, 'AICTE Margdarshan Scholarship', 'AICTE', '₹30,000', '2025-03-15', 'Mentorship and financial support', 'Any', 'Below 6 Lakh', 'General', 'Undergraduate', 'Engineering students from tier 2/3 colleges', 'Scholarship and industry mentorship', 'Engineering admission, Income proof', 'AICTE portal', 'aicte-india.org', '2025-12-08 03:43:37'),
(50, 'Siemens Scholarship', 'Siemens India', '₹1,00,000', '2025-02-28', 'Scholarship for engineering students', 'Any', 'Below 5 Lakh', 'General', 'Undergraduate', 'Engineering students with good academic record', 'Annual scholarship and internship', 'Engineering enrollment, Academic transcripts', 'Online application', 'siemens.com/in', '2025-12-08 03:43:37'),
(51, 'ONGC Scholarship', 'ONGC', '₹48,000 per annum', '2025-04-15', 'Scholarship for wards of ONGC employees and meritorious students', 'Government Employee', 'Any', 'General', 'Undergraduate', 'Students with minimum 60% marks', 'Annual scholarship for graduation', 'Marksheets, Employee ID (if applicable)', 'ONGC scholarship portal', 'ongcscholar.org', '2025-12-08 03:43:37'),
(52, 'L&T Scholarship', 'Larsen & Toubro', '₹50,000', '2025-03-31', 'Scholarship for engineering students', 'Any', 'Below 4 Lakh', 'General', 'Undergraduate', 'Engineering students from economically weaker sections', 'Annual financial support', 'Engineering admission, Income certificate', 'Buddy4Study portal', 'larsentoubro.com', '2025-12-08 03:43:37'),
(53, 'SAIL Scholarship', 'SAIL', '₹42,000 per annum', '2025-04-30', 'Scholarship for students in technical/professional courses', 'Any', 'Below 6 Lakh', 'General', 'Undergraduate', 'Students pursuing technical education', 'Annual scholarship amount', 'Admission letter, Income certificate, Academic records', 'SAIL portal', 'sail.co.in', '2025-12-08 03:43:37'),
(54, 'IOC Scholarship', 'Indian Oil Corporation', '₹1,000-₹3,000 per month', '2025-03-31', 'Scholarship for students from economically weaker sections', 'Any', 'Below 2.5 Lakh', 'General', 'Class 4-12', 'Students with good academic performance', 'Monthly maintenance allowance', 'Income certificate, School certificate, Academic records', 'IOC portal', 'iocl.com', '2025-12-08 03:43:37'),
(55, 'NTPC Scholarship', 'NTPC', '₹5,000-₹10,000', '2025-04-15', 'Merit scholarship for students', 'Any', 'Below 3 Lakh', 'General', 'Class 11-12', 'Meritorious students from economically weaker sections', 'Annual scholarship amount', 'Marksheets, Income certificate, School ID', 'Apply online', 'ntpc.co.in', '2025-12-08 03:43:37'),
(56, 'Test Scholarship', 'Test Organization', '50000', '2025-12-31', 'Test scholarship description', 'Any', 'Below 5 Lakh', 'General', 'Undergraduate', 'Merit based', 'Full tuition coverage', 'Marksheet, Income certificate', 'Online application', 'test@example.com', '2025-12-08 04:27:07');

-- --------------------------------------------------------

--
-- Table structure for table `students`
--

CREATE TABLE `students` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `mobile` varchar(10) NOT NULL,
  `password` varchar(255) NOT NULL,
  `basic_completed` tinyint(1) DEFAULT 0,
  `academic_completed` tinyint(1) DEFAULT 0,
  `parent_completed` tinyint(1) DEFAULT 0,
  `income_completed` tinyint(1) DEFAULT 0,
  `category_completed` tinyint(1) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `students`
--

INSERT INTO `students` (`id`, `name`, `email`, `mobile`, `password`, `basic_completed`, `academic_completed`, `parent_completed`, `income_completed`, `category_completed`, `created_at`) VALUES
(1, 'Vennela', 'vennela904@gmail.com', '9876543210', 'V123', 1, 1, 1, 1, 1, '2025-12-08 03:43:37'),
(3, 'harika', 'harika904@gmail.com', '9876543210', '$2y$10$lN.CmbI875G4lnYDSiZp7eNOTVwYOK2ZkP4RW5/K1rM6/wtkrocvG', 0, 0, 0, 0, 0, '2025-12-08 04:22:54');

-- --------------------------------------------------------

--
-- Table structure for table `students_profile`
--

CREATE TABLE `students_profile` (
  `students_id` int(11) NOT NULL,
  `dob` date NOT NULL,
  `gender` enum('Male','Female','Other') NOT NULL,
  `state` varchar(50) NOT NULL,
  `district` varchar(50) NOT NULL,
  `address` text NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `students_profile`
--

INSERT INTO `students_profile` (`students_id`, `dob`, `gender`, `state`, `district`, `address`) VALUES
(1, '2003-05-15', 'Female', 'Andhra Pradesh', 'Guntur', '123, Main Street, Guntur');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `academic`
--
ALTER TABLE `academic`
  ADD PRIMARY KEY (`students_id`);

--
-- Indexes for table `admin`
--
ALTER TABLE `admin`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `applications`
--
ALTER TABLE `applications`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `unique_application` (`student_id`,`scholarship_id`),
  ADD KEY `scholarship_id` (`scholarship_id`);

--
-- Indexes for table `category_details`
--
ALTER TABLE `category_details`
  ADD PRIMARY KEY (`students_id`);

--
-- Indexes for table `income_details`
--
ALTER TABLE `income_details`
  ADD PRIMARY KEY (`students_id`);

--
-- Indexes for table `parent_details`
--
ALTER TABLE `parent_details`
  ADD PRIMARY KEY (`students_id`);

--
-- Indexes for table `saved_scholarships`
--
ALTER TABLE `saved_scholarships`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `unique_save` (`students_id`,`scholarship_id`),
  ADD KEY `scholarship_id` (`scholarship_id`);

--
-- Indexes for table `scholarships`
--
ALTER TABLE `scholarships`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `students`
--
ALTER TABLE `students`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `students_profile`
--
ALTER TABLE `students_profile`
  ADD PRIMARY KEY (`students_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `admin`
--
ALTER TABLE `admin`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `applications`
--
ALTER TABLE `applications`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `saved_scholarships`
--
ALTER TABLE `saved_scholarships`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `scholarships`
--
ALTER TABLE `scholarships`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=57;

--
-- AUTO_INCREMENT for table `students`
--
ALTER TABLE `students`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `academic`
--
ALTER TABLE `academic`
  ADD CONSTRAINT `academic_ibfk_1` FOREIGN KEY (`students_id`) REFERENCES `students` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `applications`
--
ALTER TABLE `applications`
  ADD CONSTRAINT `applications_ibfk_1` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `applications_ibfk_2` FOREIGN KEY (`scholarship_id`) REFERENCES `scholarships` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `category_details`
--
ALTER TABLE `category_details`
  ADD CONSTRAINT `category_details_ibfk_1` FOREIGN KEY (`students_id`) REFERENCES `students` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `income_details`
--
ALTER TABLE `income_details`
  ADD CONSTRAINT `income_details_ibfk_1` FOREIGN KEY (`students_id`) REFERENCES `students` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `parent_details`
--
ALTER TABLE `parent_details`
  ADD CONSTRAINT `parent_details_ibfk_1` FOREIGN KEY (`students_id`) REFERENCES `students` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `saved_scholarships`
--
ALTER TABLE `saved_scholarships`
  ADD CONSTRAINT `saved_scholarships_ibfk_1` FOREIGN KEY (`students_id`) REFERENCES `students` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `saved_scholarships_ibfk_2` FOREIGN KEY (`scholarship_id`) REFERENCES `scholarships` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `students_profile`
--
ALTER TABLE `students_profile`
  ADD CONSTRAINT `students_profile_ibfk_1` FOREIGN KEY (`students_id`) REFERENCES `students` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
