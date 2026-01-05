-- Additional Indian Scholarships for ScholarshipFinder
-- Run this after schema.sql to add more scholarships

USE scholarshipfinder;

-- More scholarships with varied eligibility criteria
INSERT INTO scholarships (name, provider, amount, deadline, description, parent_job_type, income_range, category, education_level, eligibility_criteria, benefits, documents_required, application_process, application_link) VALUES

-- EWS (Economically Weaker Section) Scholarships
('EWS Scholarship Scheme', 'UGC', '₹10,000 - ₹25,000/year', '2026-03-31',
'Special scholarship for Economically Weaker Section (EWS) students from General category families with annual income below 8 LPA.',
'Any', 'Below 8 LPA', 'General', 'Any',
'1. Must belong to EWS category (General with income below 8 LPA)\n2. Must have valid EWS Certificate\n3. Minimum 60% marks in previous exam\n4. Enrolled in recognized institution',
'Tuition fee waiver, maintenance allowance, book grant',
'EWS Certificate, Income Certificate, Previous Marksheets, Aadhar Card, Bank Passbook',
'1. Visit National Scholarship Portal\n2. Register and create account\n3. Fill application form\n4. Upload documents\n5. Submit before deadline',
'https://scholarships.gov.in/'),

-- Government Employee Children
('Scholarship for Children of Govt Employees', 'State Government', '₹15,000 - ₹30,000/year', '2026-02-28',
'Financial assistance for children of government and semi-government employees pursuing higher education.',
'Govt', 'Below 6 LPA', 'General', 'Any',
'1. Parent must be government/semi-government employee\n2. Family income below 6 LPA\n3. Minimum 55% marks in previous exam\n4. Enrolled in recognized institution',
'Tuition fee reimbursement, book allowance, hostel charges',
'Parent Service Certificate, Income Certificate, Marksheets, Aadhar Card',
'1. Apply through department portal\n2. Get parent employer verification\n3. Submit with required documents',
'https://scholarships.gov.in/'),

-- Private Sector Employee Children
('Merit Scholarship for Private Sector Employees Children', 'EPFO', '₹8,000 - ₹20,000/year', '2026-03-15',
'Scholarship for meritorious children of EPF members working in private sector.',
'Private', 'Below 5 LPA', 'General', 'Any',
'1. Parent must be EPF member (private sector)\n2. Family income below 5 LPA\n3. Must have scored 70%+ in previous exam\n4. Regular course enrollment',
'Monthly stipend, tuition fee assistance',
'EPF Statement, Income Certificate, Marksheets, Aadhar Card, Bank Details',
'1. Apply through EPFO portal\n2. Provide EPF account details\n3. Submit academic records',
'https://www.epfindia.gov.in/'),

-- Self-Employed/Business Category
('Self-Employment/Business Category Scholarship', 'Ministry of MSME', '₹12,000 - ₹25,000/year', '2026-04-30',
'Scholarship for children of self-employed individuals and small business owners.',
'Self-Employed', 'Below 3 LPA', 'General', 'Any',
'1. Parent must be self-employed/small business owner\n2. Family income below 3 LPA\n3. Business registration proof required\n4. Minimum 50% marks in previous exam',
'Tuition fee support, skill development allowance',
'Business Registration, GST Certificate (if any), Income Certificate, Marksheets',
'1. Register on MSME portal\n2. Upload business documents\n3. Submit academic records',
'https://msme.gov.in/'),

-- Farmer Category - More Specific
('Kisan Vikas Scholarship', 'Ministry of Agriculture', '₹15,000 - ₹25,000/year', '2026-03-31',
'Comprehensive scholarship for children of farmers to promote education in rural areas.',
'Farmer', 'Below 3 LPA', 'General', 'Any',
'1. Parent must be registered farmer\n2. Must have agricultural land ownership\n3. Family income below 3 LPA\n4. Minimum 55% marks in previous exam',
'Full tuition fee, hostel charges, book allowance, travel allowance',
'Kisan Card, Land Records, Income Certificate, Caste Certificate (if applicable), Marksheets',
'1. Apply through PM-KISAN portal\n2. Verify farmer registration\n3. Submit land documents\n4. Upload academic records',
'https://pmkisan.gov.in/'),

-- Different Income Ranges
('Low Income Family Scholarship', 'State Welfare Department', '₹20,000 - ₹35,000/year', '2026-02-28',
'Financial assistance for students from families with very low income.',
'Any', 'Below 1 LPA', 'General', 'Any',
'1. Family annual income below 1 LPA\n2. BPL Card holder\n3. Minimum passing marks in previous exam\n4. Enrolled in recognized institution',
'Full tuition fee waiver, maintenance allowance, hostel charges, uniform allowance',
'BPL Card, Income Certificate, Ration Card, Marksheets, Aadhar Card',
'1. Visit District Welfare Office\n2. Apply with BPL Card\n3. Submit income proof\n4. Get verification from local officer',
'https://scholarships.gov.in/'),

('Middle Income Support Scholarship', 'MHRD', '₹10,000 - ₹18,000/year', '2026-03-31',
'Support for students from middle-income families pursuing professional courses.',
'Any', 'Below 4 LPA', 'General', 'Professional',
'1. Family income below 4 LPA\n2. Enrolled in professional course (Engineering, Medical, Management, etc.)\n3. Minimum 60% marks in qualifying exam',
'Course fee support, practical allowance',
'Income Certificate, Admission Letter, Fee Receipt, Marksheets, Aadhar Card',
'1. Apply through NSP\n2. Verify college admission\n3. Submit fee receipts',
'https://scholarships.gov.in/'),

-- More Category-Specific
('SC/ST Pre-Matric Scholarship', 'Ministry of Social Justice', '₹5,000 - ₹10,000/year', '2026-03-31',
'Pre-matric scholarship for SC/ST students studying in Class 9 and 10.',
'Any', 'Below 2.5 LPA', 'SC', 'Any',
'1. Must belong to SC/ST category\n2. Studying in Class 9 or 10\n3. Family income below 2.5 LPA\n4. Minimum 50% attendance',
'Monthly stipend, book allowance',
'Caste Certificate, Income Certificate, School Bonafide, Aadhar Card',
'1. Apply through school\n2. Submit caste certificate\n3. Verify through school principal',
'https://scholarships.gov.in/'),

('OBC Pre-Matric Scholarship', 'Ministry of Social Justice', '₹4,000 - ₹8,000/year', '2026-03-31',
'Pre-matric scholarship for OBC students studying in Class 9 and 10.',
'Any', 'Below 1.5 LPA', 'OBC', 'Any',
'1. Must belong to OBC category (Non-Creamy Layer)\n2. Studying in Class 9 or 10\n3. Family income below 1.5 LPA\n4. Minimum 50% marks',
'Monthly stipend, book grant',
'OBC Certificate (NCL), Income Certificate, School Bonafide, Aadhar Card',
'1. Apply through NSP\n2. Submit NCL certificate\n3. School verification',
'https://scholarships.gov.in/'),

-- Education Level Specific
('Graduate Level Merit Scholarship', 'UGC', '₹15,000 - ₹25,000/year', '2026-02-28',
'Merit-based scholarship for students pursuing undergraduate degree programs.',
'Any', 'Below 6 LPA', 'General', 'UG',
'1. Enrolled in undergraduate degree program\n2. Minimum 70% marks in Class 12\n3. Family income below 6 LPA\n4. Regular college attendance required',
'Tuition fee, library fee, laboratory fee',
'Class 12 Marksheet, Admission Letter, Income Certificate, Aadhar Card',
'1. Apply during first year of UG\n2. Submit Class 12 marksheet\n3. College verification',
'https://scholarships.gov.in/'),

('Postgraduate Research Fellowship', 'UGC', '₹25,000 - ₹40,000/year', '2026-04-30',
'Fellowship for students pursuing postgraduate and research programs.',
'Any', 'Below 8 LPA', 'General', 'PG',
'1. Enrolled in PG/Research program\n2. Minimum 60% in UG degree\n3. Family income below 8 LPA\n4. Full-time enrollment required',
'Monthly fellowship, contingency grant, HRA',
'UG Degree, Admission Letter for PG, Income Certificate, Aadhar Card',
'1. Apply through UGC portal\n2. Submit UG transcripts\n3. Research proposal (for PhD)',
'https://scholarships.gov.in/'),

('Technical Education Scholarship', 'AICTE', '₹35,000 - ₹50,000/year', '2026-03-15',
'Scholarship for students pursuing technical education in AICTE approved institutions.',
'Any', 'Below 8 LPA', 'General', 'Technical',
'1. Enrolled in AICTE approved course\n2. Family income below 8 LPA\n3. First year or second year student\n4. Minimum 60% in qualifying exam',
'Full tuition fee, development fee, book allowance',
'Admission Letter from AICTE institution, Income Certificate, Marksheets, Aadhar',
'1. Register on AICTE portal\n2. Verify institution approval\n3. Submit academic records',
'https://www.aicte-india.org/'),

('Medical Education Support Scheme', 'Ministry of Health', '₹50,000 - ₹1,00,000/year', '2026-02-28',
'Financial support for students pursuing MBBS, BDS, BAMS, BHMS and nursing courses.',
'Any', 'Below 6 LPA', 'General', 'Medical UG',
'1. Enrolled in government medical college\n2. NEET qualified\n3. Family income below 6 LPA\n4. Good academic standing required',
'Full tuition fee, hostel charges, book allowance, instrument allowance',
'NEET Scorecard, Admission Letter, Income Certificate, Aadhar Card',
'1. Apply through college\n2. Submit NEET rank\n3. Income verification',
'https://scholarships.gov.in/'),

('Science Stream Scholarship', 'DST', '₹20,000 - ₹50,000/year', '2026-03-31',
'Scholarship for students pursuing pure science subjects at undergraduate and postgraduate level.',
'Any', 'Any', 'General', 'Science UG',
'1. Enrolled in BSc/MSc in pure sciences\n2. Minimum 65% in previous exam\n3. Science subjects in Class 11-12\n4. Regular attendance required',
'Tuition fee, lab equipment allowance, summer internship support',
'Class 12 Marksheet (Science), Admission Letter, Aadhar Card',
'1. Apply through DST portal\n2. Submit science background proof\n3. College verification',
'https://dst.gov.in/');

-- Update to ensure all scholarships have proper apply_url field mapped
UPDATE scholarships SET application_link = 'https://scholarships.gov.in/' WHERE application_link IS NULL OR application_link = '';
