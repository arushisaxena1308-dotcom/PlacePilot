-- Placement Tracker : sample data (all names and numbers are made up)
-- Run AFTER schema.sql:  mysql -u root -p < database/sample_data.sql

USE placement_db;

INSERT INTO students (name, email, branch, cgpa, study_year) VALUES
('Aarav Sharma',  'aarav.sharma@example.com',  'CSE',  8.70, 4),
('Priya Verma',   'priya.verma@example.com',   'IT',   8.20, 4),
('Rohan Gupta',   'rohan.gupta@example.com',   'CSE',  7.40, 4),
('Ananya Singh',  'ananya.singh@example.com',  'ECE',  7.90, 4),
('Karan Mehta',   'karan.mehta@example.com',   'IT',   6.80, 4),
('Sneha Iyer',    'sneha.iyer@example.com',    'CSE',  9.10, 4),
('Vikram Rao',    'vikram.rao@example.com',    'MECH', 6.20, 4),
('Neha Joshi',    'neha.joshi@example.com',    'ECE',  7.10, 3),
('Aditya Nair',   'aditya.nair@example.com',   'CSE',  8.00, 3),
('Pooja Reddy',   'pooja.reddy@example.com',   'IT',   7.60, 3),
('Rahul Yadav',   'rahul.yadav@example.com',   'EEE',  6.50, 4),
('Isha Kapoor',   'isha.kapoor@example.com',   'CSE',  8.50, 3);

INSERT INTO companies (name, role_offered, package_lpa, min_cgpa) VALUES
('TCS',       'Associate Software Engineer', 3.36, 6.00),
('Infosys',   'Systems Engineer',            3.60, 6.00),
('Wipro',     'Project Engineer',            3.50, 6.00),
('Zoho',      'Software Developer',          8.00, 7.00),
('Accenture', 'Associate Engineer',          4.50, 6.50),
('Capgemini', 'Analyst',                     3.80, 6.00);

-- Inserted in this order so application ids are 1..24 (used by interviews below)
INSERT INTO applications (student_id, company_id, status, applied_on) VALUES
(1, 1, 'Selected',    '2026-09-10'),
(1, 4, 'Selected',    '2026-09-12'),
(1, 5, 'Shortlisted', '2026-09-15'),
(2, 2, 'Selected',    '2026-09-11'),
(2, 4, 'Shortlisted', '2026-09-13'),
(3, 1, 'Selected',    '2026-09-10'),
(3, 3, 'Rejected',    '2026-09-14'),
(4, 2, 'Shortlisted', '2026-09-16'),
(4, 5, 'Selected',    '2026-09-17'),
(5, 1, 'Rejected',    '2026-09-10'),
(5, 3, 'Applied',     '2026-09-18'),
(5, 6, 'Selected',    '2026-09-19'),
(6, 4, 'Selected',    '2026-09-12'),
(6, 5, 'Selected',    '2026-09-15'),
(6, 2, 'Selected',    '2026-09-11'),
(7, 3, 'Rejected',    '2026-09-14'),
(7, 6, 'Applied',     '2026-09-19'),
(8, 1, 'Applied',     '2026-10-01'),
(8, 2, 'Applied',     '2026-10-02'),
(9, 4, 'Shortlisted', '2026-10-03'),
(9, 5, 'Applied',     '2026-10-04'),
(10, 2, 'Applied',    '2026-10-05'),
(11, 3, 'Applied',    '2026-10-06'),
(11, 6, 'Rejected',   '2026-10-07');

INSERT INTO interviews (application_id, round_name, interview_date, remarks) VALUES
(3,  'Technical',        '2026-12-10', 'Bring resume and project details'),
(5,  'HR',               '2026-12-11', ''),
(8,  'Technical',        '2026-12-12', 'Focus on SQL and Java basics'),
(20, 'Technical',        '2026-12-15', 'Online test link by email'),
(20, 'Group Discussion', '2026-12-16', '');
