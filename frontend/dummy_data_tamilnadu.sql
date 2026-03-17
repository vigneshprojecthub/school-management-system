-- ============================================================
-- St. Mary's School, Chennai — Tamil Nadu Dummy Data
-- 2 Academic Years: 2023-24 and 2024-25
-- ============================================================

USE school_erp;

-- ============================================================
-- ACADEMIC YEARS
-- ============================================================
INSERT INTO academic_years (name, start_date, end_date, is_current) VALUES
('2023-24', '2023-06-01', '2024-03-31', FALSE),
('2024-25', '2024-06-01', '2025-03-31', TRUE);

-- ============================================================
-- ROLES (skip if already exist)
-- ============================================================
INSERT IGNORE INTO roles (name) VALUES
('TRUST'),('ADMIN'),('TEACHER'),('STAFF'),('STUDENT'),('PARENT');

-- ============================================================
-- USERS — Admin, Trust, Teachers, Staff
-- ============================================================
-- Password for all = Role@123 (e.g. Admin@123, Teacher@123)
-- BCrypt hash below works for "Password@123" for teachers/staff

INSERT INTO users (email, password_hash, full_name, phone, is_active) VALUES
-- Admin
('admin@marys.edu',       '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Rajan Krishnamurthy',   '9444012345', TRUE),
-- Trust
('trust@marys.edu',       '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Dr. Sudha Ramasamy',    '9444087654', TRUE),
-- Teachers
('meena.k@marys.edu',     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Meenakshi Kumari',      '9443211001', TRUE),
('arjun.n@marys.edu',     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Arjun Natarajan',       '9443211002', TRUE),
('priya.v@marys.edu',     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Priya Venkatesh',       '9443211003', TRUE),
('senthil.m@marys.edu',   '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Senthilkumar Murugan',  '9443211004', TRUE),
('kavitha.r@marys.edu',   '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Kavitha Rajan',         '9443211005', TRUE),
('suresh.p@marys.edu',    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Suresh Pandian',        '9443211006', TRUE),
('anitha.s@marys.edu',    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Anitha Sundaram',       '9443211007', TRUE),
('mani.t@marys.edu',      '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Manikandan Thiyagaraj', '9443211008', TRUE),
('lakshmi.b@marys.edu',   '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Lakshmi Balakrishnan',  '9443211009', TRUE),
('vimal.c@marys.edu',     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Vimalraj Chandrasekhar','9443211010', TRUE),
-- Staff
('office.staff@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Saraswathi Pillai',     '9443220001', TRUE),
('lab.staff@marys.edu',   '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Murugesan Karthik',     '9443220002', TRUE),
('driver1@marys.edu',     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Ramachandran Pillai',   '9443220003', TRUE),
('security@marys.edu',    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Govindasamy Nadar',     '9443220004', TRUE);

-- Assign roles
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE (u.email='admin@marys.edu' AND r.name='ADMIN')
   OR (u.email='trust@marys.edu' AND r.name='TRUST')
   OR (u.email IN ('meena.k@marys.edu','arjun.n@marys.edu','priya.v@marys.edu',
       'senthil.m@marys.edu','kavitha.r@marys.edu','suresh.p@marys.edu',
       'anitha.s@marys.edu','mani.t@marys.edu','lakshmi.b@marys.edu','vimal.c@marys.edu')
       AND r.name='TEACHER')
   OR (u.email IN ('office.staff@marys.edu','lab.staff@marys.edu','driver1@marys.edu','security@marys.edu')
       AND r.name='STAFF');

-- ============================================================
-- CLASSES  (2023-24 = year_id 1, 2024-25 = year_id 2)
-- ============================================================
INSERT INTO classes (name, section, academic_year_id, class_teacher_id) VALUES
('6',  'A', 1, (SELECT id FROM users WHERE email='meena.k@marys.edu')),
('7',  'A', 1, (SELECT id FROM users WHERE email='arjun.n@marys.edu')),
('8',  'A', 1, (SELECT id FROM users WHERE email='priya.v@marys.edu')),
('9',  'A', 1, (SELECT id FROM users WHERE email='senthil.m@marys.edu')),
('10', 'A', 1, (SELECT id FROM users WHERE email='kavitha.r@marys.edu')),
('11', 'A', 1, (SELECT id FROM users WHERE email='suresh.p@marys.edu')),
('12', 'A', 1, (SELECT id FROM users WHERE email='anitha.s@marys.edu')),
('6',  'A', 2, (SELECT id FROM users WHERE email='meena.k@marys.edu')),
('7',  'A', 2, (SELECT id FROM users WHERE email='arjun.n@marys.edu')),
('8',  'A', 2, (SELECT id FROM users WHERE email='priya.v@marys.edu')),
('9',  'A', 2, (SELECT id FROM users WHERE email='senthil.m@marys.edu')),
('10', 'A', 2, (SELECT id FROM users WHERE email='kavitha.r@marys.edu')),
('11', 'A', 2, (SELECT id FROM users WHERE email='suresh.p@marys.edu')),
('12', 'A', 2, (SELECT id FROM users WHERE email='anitha.s@marys.edu'));

-- ============================================================
-- TEACHERS
-- ============================================================
INSERT INTO teachers (user_id, employee_code, department, designation, qualification, experience_years, joining_date, is_class_teacher, class_id)
VALUES
((SELECT id FROM users WHERE email='meena.k@marys.edu'),   'T001','Mathematics','Senior Teacher','M.Sc B.Ed', 12,'2012-06-01',TRUE, (SELECT id FROM classes WHERE name='6'  AND section='A' AND academic_year_id=2)),
((SELECT id FROM users WHERE email='arjun.n@marys.edu'),   'T002','English',    'Senior Teacher','M.A B.Ed',  8, '2016-06-01',TRUE, (SELECT id FROM classes WHERE name='7'  AND section='A' AND academic_year_id=2)),
((SELECT id FROM users WHERE email='priya.v@marys.edu'),   'T003','Science',    'Senior Teacher','M.Sc B.Ed', 9, '2015-06-01',TRUE, (SELECT id FROM classes WHERE name='8'  AND section='A' AND academic_year_id=2)),
((SELECT id FROM users WHERE email='senthil.m@marys.edu'), 'T004','Social',     'Teacher',       'M.A B.Ed',  6, '2018-06-01',TRUE, (SELECT id FROM classes WHERE name='9'  AND section='A' AND academic_year_id=2)),
((SELECT id FROM users WHERE email='kavitha.r@marys.edu'), 'T005','Mathematics','Head of Dept',  'M.Sc B.Ed',15, '2009-06-01',TRUE, (SELECT id FROM classes WHERE name='10' AND section='A' AND academic_year_id=2)),
((SELECT id FROM users WHERE email='suresh.p@marys.edu'),  'T006','Chemistry',  'Senior Teacher','M.Sc B.Ed',10, '2014-06-01',TRUE, (SELECT id FROM classes WHERE name='11' AND section='A' AND academic_year_id=2)),
((SELECT id FROM users WHERE email='anitha.s@marys.edu'),  'T007','Tamil',      'Teacher',       'M.A B.Ed',  7, '2017-06-01',TRUE, (SELECT id FROM classes WHERE name='12' AND section='A' AND academic_year_id=2)),
((SELECT id FROM users WHERE email='mani.t@marys.edu'),    'T008','Physics',    'Teacher',       'M.Sc B.Ed', 5, '2019-06-01',FALSE,NULL),
((SELECT id FROM users WHERE email='lakshmi.b@marys.edu'), 'T009','Biology',    'Teacher',       'M.Sc B.Ed', 4, '2020-06-01',FALSE,NULL),
((SELECT id FROM users WHERE email='vimal.c@marys.edu'),   'T010','Computer Sc','Teacher',       'M.C.A B.Ed',6, '2018-06-01',FALSE,NULL);

-- ============================================================
-- STAFF
-- ============================================================
INSERT INTO staff (user_id, employee_code, department, designation, joining_date) VALUES
((SELECT id FROM users WHERE email='office.staff@marys.edu'), 'S001', 'ADMIN',     'Office Assistant',  '2015-06-01'),
((SELECT id FROM users WHERE email='lab.staff@marys.edu'),    'S002', 'LAB',       'Lab Assistant',     '2018-06-01'),
((SELECT id FROM users WHERE email='driver1@marys.edu'),      'S003', 'TRANSPORT', 'Bus Driver',        '2016-06-01'),
((SELECT id FROM users WHERE email='security@marys.edu'),     'S004', 'SECURITY',  'Security Guard',    '2017-06-01');

-- ============================================================
-- STUDENT USERS (30 students — Tamil Nadu names)
-- ============================================================
INSERT INTO users (email, password_hash, full_name, phone, is_active) VALUES
('st-2023-0001@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Aarav Shanmugam',   '9500011001',TRUE),
('st-2023-0002@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Kavya Subramaniam', '9500011002',TRUE),
('st-2023-0003@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Deepan Rajendran',  '9500011003',TRUE),
('st-2023-0004@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Ishwarya Pillai',   '9500011004',TRUE),
('st-2023-0005@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Karthik Murugan',   '9500011005',TRUE),
('st-2023-0006@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Nithya Devi',       '9500011006',TRUE),
('st-2023-0007@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Pranav Krishnan',   '9500011007',TRUE),
('st-2023-0008@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Rani Palaniswamy',  '9500011008',TRUE),
('st-2023-0009@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Surya Narayanan',   '9500011009',TRUE),
('st-2023-0010@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Varsha Gopalakrishnan','9500011010',TRUE),
('st-2024-0001@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Abishek Chandran',  '9500012001',TRUE),
('st-2024-0002@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Brindha Selvam',    '9500012002',TRUE),
('st-2024-0003@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Dinesh Ramamurthy', '9500012003',TRUE),
('st-2024-0004@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Eswari Thiyagarajan','9500012004',TRUE),
('st-2024-0005@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Gokul Annamalai',   '9500012005',TRUE),
('st-2024-0006@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Harini Sundaresan', '9500012006',TRUE),
('st-2024-0007@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Ilavarasan Perumal','9500012007',TRUE),
('st-2024-0008@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Janani Venkataraman','9500012008',TRUE),
('st-2024-0009@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Kavin Subramanian',  '9500012009',TRUE),
('st-2024-0010@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Lavanya Natarajan',  '9500012010',TRUE),
('st-2024-0011@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Madhan Kumar',       '9500012011',TRUE),
('st-2024-0012@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Nandhini Rajaram',   '9500012012',TRUE),
('st-2024-0013@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Oviya Karthikeyan',  '9500012013',TRUE),
('st-2024-0014@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Prasanth Balaji',    '9500012014',TRUE),
('st-2024-0015@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Ragavi Murugesan',   '9500012015',TRUE),
('st-2024-0016@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Sanjay Arunachalam', '9500012016',TRUE),
('st-2024-0017@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Thenmozhi Arumugam', '9500012017',TRUE),
('st-2024-0018@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Udhayakumar Pillai', '9500012018',TRUE),
('st-2024-0019@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Vaishnavi Palani',   '9500012019',TRUE),
('st-2024-0020@marys.edu','$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi','Yuvan Shankar',      '9500012020',TRUE);

-- Assign STUDENT role
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email LIKE 'st-%@marys.edu' AND r.name='STUDENT';

-- ============================================================
-- STUDENTS
-- ============================================================
-- Class IDs for 2024-25: 6A=8, 7A=9, 8A=10, 9A=11, 10A=12, 11A=13, 12A=14
INSERT INTO students (user_id, admission_number, date_of_birth, gender, blood_group, address, city, state, pincode, class_id, roll_number, status, admission_date) VALUES
((SELECT id FROM users WHERE email='st-2023-0001@marys.edu'),'ST-2023-0001','2011-04-15','MALE',  'B+', '12, Anna Nagar, Chennai',          'Chennai',    'Tamil Nadu','600040',8, 1,'ACTIVE','2023-06-01'),
((SELECT id FROM users WHERE email='st-2023-0002@marys.edu'),'ST-2023-0002','2011-07-22','FEMALE','A+', '45, T. Nagar, Chennai',             'Chennai',    'Tamil Nadu','600017',8, 2,'ACTIVE','2023-06-01'),
((SELECT id FROM users WHERE email='st-2023-0003@marys.edu'),'ST-2023-0003','2010-02-18','MALE',  'O+', '78, Velachery Main Rd, Chennai',    'Chennai',    'Tamil Nadu','600042',9, 1,'ACTIVE','2023-06-01'),
((SELECT id FROM users WHERE email='st-2023-0004@marys.edu'),'ST-2023-0004','2010-09-30','FEMALE','AB+','23, Tambaram, Chennai',             'Chennai',    'Tamil Nadu','600045',9, 2,'ACTIVE','2023-06-01'),
((SELECT id FROM users WHERE email='st-2023-0005@marys.edu'),'ST-2023-0005','2009-11-05','MALE',  'B-', '56, Adyar, Chennai',                'Chennai',    'Tamil Nadu','600020',10,1,'ACTIVE','2023-06-01'),
((SELECT id FROM users WHERE email='st-2023-0006@marys.edu'),'ST-2023-0006','2009-03-14','FEMALE','O-', '34, Mylapore, Chennai',             'Chennai',    'Tamil Nadu','600004',10,2,'ACTIVE','2023-06-01'),
((SELECT id FROM users WHERE email='st-2023-0007@marys.edu'),'ST-2023-0007','2008-06-25','MALE',  'A+', '89, Guindy, Chennai',               'Chennai',    'Tamil Nadu','600032',11,1,'ACTIVE','2023-06-01'),
((SELECT id FROM users WHERE email='st-2023-0008@marys.edu'),'ST-2023-0008','2008-12-10','FEMALE','B+', '12, Chrompet, Chennai',             'Chennai',    'Tamil Nadu','600044',11,2,'ACTIVE','2023-06-01'),
((SELECT id FROM users WHERE email='st-2023-0009@marys.edu'),'ST-2023-0009','2007-08-20','MALE',  'O+', '67, Madurai Main Rd, Coimbatore',   'Coimbatore', 'Tamil Nadu','641001',12,1,'ACTIVE','2023-06-01'),
((SELECT id FROM users WHERE email='st-2023-0010@marys.edu'),'ST-2023-0010','2007-01-29','FEMALE','A-', '90, RS Puram, Coimbatore',          'Coimbatore', 'Tamil Nadu','641002',12,2,'ACTIVE','2023-06-01'),
((SELECT id FROM users WHERE email='st-2024-0001@marys.edu'),'ST-2024-0001','2012-05-10','MALE',  'B+', '22, Vadapalani, Chennai',           'Chennai',    'Tamil Nadu','600026',8, 3,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0002@marys.edu'),'ST-2024-0002','2012-08-15','FEMALE','O+', '11, Perambur, Chennai',             'Chennai',    'Tamil Nadu','600011',8, 4,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0003@marys.edu'),'ST-2024-0003','2011-03-22','MALE',  'A+', '44, Kodambakkam, Chennai',          'Chennai',    'Tamil Nadu','600024',9, 3,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0004@marys.edu'),'ST-2024-0004','2011-11-07','FEMALE','AB-','77, Nungambakkam, Chennai',          'Chennai',    'Tamil Nadu','600034',9, 4,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0005@marys.edu'),'ST-2024-0005','2010-04-19','MALE',  'B-', '33, Porur, Chennai',                'Chennai',    'Tamil Nadu','600116',10,3,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0006@marys.edu'),'ST-2024-0006','2010-07-30','FEMALE','O+', '55, Sholinganallur, Chennai',       'Chennai',    'Tamil Nadu','600119',10,4,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0007@marys.edu'),'ST-2024-0007','2009-02-14','MALE',  'A+', '88, Trichy Main Rd, Trichy',        'Trichy',     'Tamil Nadu','620001',11,3,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0008@marys.edu'),'ST-2024-0008','2009-09-23','FEMALE','B+', '99, Thillai Nagar, Trichy',         'Trichy',     'Tamil Nadu','620018',11,4,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0009@marys.edu'),'ST-2024-0009','2008-01-11','MALE',  'O-', '16, Anna Nagar, Madurai',           'Madurai',    'Tamil Nadu','625020',12,3,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0010@marys.edu'),'ST-2024-0010','2008-06-17','FEMALE','A+', '27, KK Nagar, Madurai',             'Madurai',    'Tamil Nadu','625020',12,4,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0011@marys.edu'),'ST-2024-0011','2012-10-05','MALE',  'B+', '38, Gandhipuram, Coimbatore',       'Coimbatore', 'Tamil Nadu','641012',8, 5,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0012@marys.edu'),'ST-2024-0012','2012-12-20','FEMALE','O+', '49, Saibaba Colony, Coimbatore',    'Coimbatore', 'Tamil Nadu','641011',8, 6,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0013@marys.edu'),'ST-2024-0013','2011-06-08','FEMALE','A-', '61, Ondipudur, Coimbatore',         'Coimbatore', 'Tamil Nadu','641016',9, 5,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0014@marys.edu'),'ST-2024-0014','2010-03-25','MALE',  'B+', '72, Peelamedu, Coimbatore',         'Coimbatore', 'Tamil Nadu','641004',10,5,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0015@marys.edu'),'ST-2024-0015','2010-08-13','FEMALE','O+', '83, Singanallur, Coimbatore',       'Coimbatore', 'Tamil Nadu','641005',10,6,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0016@marys.edu'),'ST-2024-0016','2009-05-31','MALE',  'A+', '14, West Mambalam, Chennai',        'Chennai',    'Tamil Nadu','600033',11,5,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0017@marys.edu'),'ST-2024-0017','2009-10-16','FEMALE','B-', '25, Ashok Nagar, Chennai',          'Chennai',    'Tamil Nadu','600083',11,6,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0018@marys.edu'),'ST-2024-0018','2008-04-02','MALE',  'O+', '36, Pallikaranai, Chennai',         'Chennai',    'Tamil Nadu','600100',12,5,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0019@marys.edu'),'ST-2024-0019','2008-11-28','FEMALE','AB+','47, Nanganallur, Chennai',          'Chennai',    'Tamil Nadu','600061',12,6,'ACTIVE','2024-06-01'),
((SELECT id FROM users WHERE email='st-2024-0020@marys.edu'),'ST-2024-0020','2007-07-19','MALE',  'A+', '58, Chromepet, Chennai',            'Chennai',    'Tamil Nadu','600044',12,7,'ACTIVE','2024-06-01');

-- ============================================================
-- PARENT USERS
-- ============================================================
INSERT INTO users (email, password_hash, full_name, phone, is_active) VALUES
('shanmugam.r@gmail.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Shanmugam Rajan',        '9841001001', TRUE),
('subramani.k@gmail.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Subramaniam Kavya',      '9841001002', TRUE),
('rajendran.d@gmail.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Rajendran Deepan',       '9841001003', TRUE),
('pillai.i@gmail.com',    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Pillai Ishwarya',        '9841001004', TRUE),
('murugan.k@gmail.com',   '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Murugan Karthik Sr',     '9841001005', TRUE),
('devi.n@gmail.com',      '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Devaraj Nithya',         '9841001006', TRUE),
('krishnan.p@gmail.com',  '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Krishnan Pranav',        '9841001007', TRUE),
('palani.r@gmail.com',    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Palaniswamy Rani',       '9841001008', TRUE),
('narayanan.s@gmail.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Narayanan Surya',        '9841001009', TRUE),
('gopal.v@gmail.com',     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'Gopalakrishnan Varsha',  '9841001010', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email IN ('shanmugam.r@gmail.com','subramani.k@gmail.com','rajendran.d@gmail.com',
                  'pillai.i@gmail.com','murugan.k@gmail.com','devi.n@gmail.com',
                  'krishnan.p@gmail.com','palani.r@gmail.com','narayanan.s@gmail.com','gopal.v@gmail.com')
AND r.name = 'PARENT';

-- Parents linked to students (first 10)
INSERT INTO parents (student_id, user_id, relation, occupation, annual_income, is_primary_contact)
SELECT s.id, u.id, 'FATHER', 'Engineer', 800000.00, TRUE
FROM students s, users u
WHERE (s.admission_number='ST-2023-0001' AND u.email='shanmugam.r@gmail.com')
   OR (s.admission_number='ST-2023-0002' AND u.email='subramani.k@gmail.com')
   OR (s.admission_number='ST-2023-0003' AND u.email='rajendran.d@gmail.com')
   OR (s.admission_number='ST-2023-0004' AND u.email='pillai.i@gmail.com')
   OR (s.admission_number='ST-2023-0005' AND u.email='murugan.k@gmail.com')
   OR (s.admission_number='ST-2023-0006' AND u.email='devi.n@gmail.com')
   OR (s.admission_number='ST-2023-0007' AND u.email='krishnan.p@gmail.com')
   OR (s.admission_number='ST-2023-0008' AND u.email='palani.r@gmail.com')
   OR (s.admission_number='ST-2023-0009' AND u.email='narayanan.s@gmail.com')
   OR (s.admission_number='ST-2023-0010' AND u.email='gopal.v@gmail.com');

-- ============================================================
-- EXPENSE CATEGORIES
-- ============================================================
INSERT IGNORE INTO expense_categories (name, description) VALUES
('Salaries',     'Staff salaries'),
('Utilities',    'Electricity, water, internet'),
('Maintenance',  'Building and equipment'),
('Supplies',     'Stationery, lab, office'),
('Transport',    'Fuel, vehicle maintenance'),
('Events',       'Annual day, sports day'),
('Others',       'Miscellaneous');

-- ============================================================
-- TRANSPORT ROUTES (Chennai & surroundings)
-- ============================================================
INSERT INTO transport_routes (route_name, route_number, start_point, end_point, distance_km, stops) VALUES
('Anna Nagar Route',      'R01', 'School - Nungambakkam', 'Anna Nagar West',        12.5, '["Nungambakkam","Kilpauk","Aminjikarai","Anna Nagar"]'),
('Adyar Route',           'R02', 'School - Nungambakkam', 'Adyar',                  14.0, '["Mylapore","Alwarpet","Adyar","Thiruvanmiyur"]'),
('Tambaram Route',        'R03', 'School - Nungambakkam', 'Tambaram',               22.0, '["Guindy","Chrompet","Tambaram"]'),
('Velachery Route',       'R04', 'School - Nungambakkam', 'Velachery',              18.0, '["Kodambakkam","Ashok Nagar","Velachery"]'),
('Porur Route',           'R05', 'School - Nungambakkam', 'Porur',                  20.0, '["Koyambedu","Virugambakkam","Porur"]');

-- ============================================================
-- FEE STRUCTURES (2024-25)
-- ============================================================
INSERT INTO fee_structures (name, class_id, academic_year_id, frequency, created_by)
VALUES
('Class 8 Monthly Fee',  (SELECT id FROM classes WHERE name='8'  AND section='A' AND academic_year_id=2), 2, 'MONTHLY', (SELECT id FROM users WHERE email='admin@marys.edu')),
('Class 9 Monthly Fee',  (SELECT id FROM classes WHERE name='9'  AND section='A' AND academic_year_id=2), 2, 'MONTHLY', (SELECT id FROM users WHERE email='admin@marys.edu')),
('Class 10 Monthly Fee', (SELECT id FROM classes WHERE name='10' AND section='A' AND academic_year_id=2), 2, 'MONTHLY', (SELECT id FROM users WHERE email='admin@marys.edu')),
('Class 11 Monthly Fee', (SELECT id FROM classes WHERE name='11' AND section='A' AND academic_year_id=2), 2, 'MONTHLY', (SELECT id FROM users WHERE email='admin@marys.edu')),
('Class 12 Monthly Fee', (SELECT id FROM classes WHERE name='12' AND section='A' AND academic_year_id=2), 2, 'MONTHLY', (SELECT id FROM users WHERE email='admin@marys.edu'));

-- Fee components
INSERT INTO fee_components (fee_structure_id, component_name, amount, is_optional)
SELECT fs.id, 'TUITION', 3500.00, FALSE FROM fee_structures fs WHERE fs.name LIKE 'Class 8%';
INSERT INTO fee_components (fee_structure_id, component_name, amount, is_optional)
SELECT fs.id, 'TRANSPORT', 1500.00, TRUE FROM fee_structures fs WHERE fs.name LIKE 'Class 8%';
INSERT INTO fee_components (fee_structure_id, component_name, amount, is_optional)
SELECT fs.id, 'TUITION', 4000.00, FALSE FROM fee_structures fs WHERE fs.name LIKE 'Class 9%';
INSERT INTO fee_components (fee_structure_id, component_name, amount, is_optional)
SELECT fs.id, 'TRANSPORT', 1500.00, TRUE FROM fee_structures fs WHERE fs.name LIKE 'Class 9%';
INSERT INTO fee_components (fee_structure_id, component_name, amount, is_optional)
SELECT fs.id, 'TUITION', 4500.00, FALSE FROM fee_structures fs WHERE fs.name LIKE 'Class 10%';
INSERT INTO fee_components (fee_structure_id, component_name, amount, is_optional)
SELECT fs.id, 'TRANSPORT', 1500.00, TRUE FROM fee_structures fs WHERE fs.name LIKE 'Class 10%';
INSERT INTO fee_components (fee_structure_id, component_name, amount, is_optional)
SELECT fs.id, 'LAB', 500.00, FALSE FROM fee_structures fs WHERE fs.name LIKE 'Class 10%';
INSERT INTO fee_components (fee_structure_id, component_name, amount, is_optional)
SELECT fs.id, 'TUITION', 5000.00, FALSE FROM fee_structures fs WHERE fs.name LIKE 'Class 11%';
INSERT INTO fee_components (fee_structure_id, component_name, amount, is_optional)
SELECT fs.id, 'LAB', 750.00, FALSE FROM fee_structures fs WHERE fs.name LIKE 'Class 11%';
INSERT INTO fee_components (fee_structure_id, component_name, amount, is_optional)
SELECT fs.id, 'TUITION', 5500.00, FALSE FROM fee_structures fs WHERE fs.name LIKE 'Class 12%';
INSERT INTO fee_components (fee_structure_id, component_name, amount, is_optional)
SELECT fs.id, 'LAB', 750.00, FALSE FROM fee_structures fs WHERE fs.name LIKE 'Class 12%';

-- ============================================================
-- FEE PAYMENTS (sample paid fees)
-- ============================================================
INSERT INTO student_fees (student_id, fee_structure_id, academic_year_id, month, year, due_date, total_amount, discount, late_fee, net_amount, status, created_by)
SELECT
  s.id,
  fs.id,
  2,
  6, 2024,
  '2024-06-10',
  5000.00, 0, 0, 5000.00,
  'PAID',
  (SELECT id FROM users WHERE email='admin@marys.edu')
FROM students s
JOIN classes c ON s.class_id = c.id
JOIN fee_structures fs ON fs.class_id = c.id AND fs.academic_year_id = 2
WHERE s.admission_number IN ('ST-2024-0005','ST-2024-0006') AND c.name='10';

INSERT INTO student_fees (student_id, fee_structure_id, academic_year_id, month, year, due_date, total_amount, discount, late_fee, net_amount, status, created_by)
SELECT
  s.id, fs.id, 2, 7, 2024, '2024-07-10',
  5000.00, 0, 0, 5000.00, 'PENDING',
  (SELECT id FROM users WHERE email='admin@marys.edu')
FROM students s
JOIN classes c ON s.class_id = c.id
JOIN fee_structures fs ON fs.class_id = c.id AND fs.academic_year_id = 2
WHERE s.admission_number IN ('ST-2024-0005','ST-2024-0006') AND c.name='10';

-- ============================================================
-- ADMISSIONS HISTORY (both years — Tamil names)
-- ============================================================
INSERT INTO admissions (inquiry_date, applicant_name, dob, gender, class_applying_for, parent_name, parent_phone, parent_email, address, previous_school, status, remarks, approved_at) VALUES
('2023-04-10','Aakash Sivakumar',   '2011-03-12','MALE',  '8','Sivakumar Rajaram',    '9842201001','siva.r@gmail.com',   '23, West Mambalam, Chennai',       'GBHSS Chennai',     'APPROVED', 'Documents verified', '2023-05-15 10:00:00'),
('2023-04-12','Bharathi Krishnan',  '2011-06-20','FEMALE','8','Krishnan Murali',      '9842201002','krish.m@gmail.com',  '45, Kodambakkam, Chennai',         'St. Peters School', 'APPROVED', 'Documents verified', '2023-05-16 10:00:00'),
('2023-04-15','Chandru Palaniappan','2010-01-08','MALE',  '9','Palaniappan Raj',      '9842201003','palani.r@gmail.com', '67, Saidapet, Chennai',            'Vivekananda School','APPROVED', 'Documents verified', '2023-05-17 10:00:00'),
('2023-04-18','Dharshini Ramesh',   '2010-09-14','FEMALE','9','Ramesh Kumar',         '9842201004','ramesh.k@gmail.com', '89, Ashok Nagar, Chennai',         'DAV School',        'APPROVED', 'Documents verified', '2023-05-18 10:00:00'),
('2023-04-20','Elavarasan Manoharan','2009-05-25','MALE', '10','Manoharan Selvam',    '9842201005','mano.s@gmail.com',   '34, Guindy, Chennai',              'KV School',         'APPROVED', 'Documents verified', '2023-05-19 10:00:00'),
('2024-04-05','Fathima Begum',      '2012-02-14','FEMALE','8','Mohammed Ismail',      '9842202001','ismail.m@gmail.com', '56, Washermenpet, Chennai',        'Crescent School',   'APPROVED', 'Documents verified', '2024-05-10 10:00:00'),
('2024-04-08','Ganesh Prabhu',      '2012-07-30','MALE',  '8','Prabhu Dhanasekaran', '9842202002','prabhu.d@gmail.com', '78, Villivakkam, Chennai',         'Kendriya Vidyalaya','APPROVED', 'Documents verified', '2024-05-11 10:00:00'),
('2024-04-10','Hemalatha Suresh',   '2011-04-18','FEMALE','9','Suresh Babu',          '9842202003','suresh.b@gmail.com', '90, Perungudi, Chennai',           'Don Bosco School',  'APPROVED', 'Documents verified', '2024-05-12 10:00:00'),
('2024-04-12','Iniyan Thangavel',   '2010-11-22','MALE',  '10','Thangavel Kumar',     '9842202004','thangavel.k@gmail.com','12, Selaiyur, Chennai',          'PSBB School',       'APPROVED', 'Documents verified', '2024-05-13 10:00:00'),
('2024-04-15','Jayanthi Ravi',      '2009-08-05','FEMALE','11','Ravi Shankar',         '9842202005','ravi.s@gmail.com',  '34, Velachery, Chennai',           'Sri Vidya School',  'APPROVED', 'Documents verified', '2024-05-14 10:00:00'),
('2024-05-01','Kalaiarasan Murugan','2012-09-12','MALE',  '8','Murugan Selvam',       '9842202006','murugan.s@gmail.com','56, Pallavaram, Chennai',          'SRM School',        'UNDER_REVIEW','Documents pending',NULL),
('2024-05-03','Lekha Venkatesh',    '2011-12-25','FEMALE','9','Venkatesh Iyer',       '9842202007','venkat.i@gmail.com', '78, Thoraipakkam, Chennai',        'CBSE School',       'APPLIED', 'Application received',NULL),
('2024-05-05','Mahesh Arumugam',    '2010-06-18','MALE',  '10','Arumugam Pillai',     '9842202008','aru.p@gmail.com',    '90, Perungalathur, Chennai',       'Govt School',       'INQUIRY', NULL,                  NULL),
('2024-05-07','Nithila Rajasekaran','2009-03-09','FEMALE','11','Rajasekaran Nadar',   '9842202009','raja.n@gmail.com',   '23, Sholinganallur, Chennai',      'Apollo School',     'INQUIRY', NULL,                  NULL);

-- ============================================================
-- SALARY STRUCTURES
-- ============================================================
INSERT INTO salary_structures (user_id, basic, hra, da, other_allowances, pf_deduction, tax_deduction, effective_from) VALUES
((SELECT id FROM users WHERE email='meena.k@marys.edu'),   45000,9000,4500,2000,5400,2000,'2023-06-01'),
((SELECT id FROM users WHERE email='arjun.n@marys.edu'),   40000,8000,4000,1500,4800,1500,'2023-06-01'),
((SELECT id FROM users WHERE email='priya.v@marys.edu'),   42000,8400,4200,1500,5040,1800,'2023-06-01'),
((SELECT id FROM users WHERE email='senthil.m@marys.edu'), 38000,7600,3800,1200,4560,1200,'2023-06-01'),
((SELECT id FROM users WHERE email='kavitha.r@marys.edu'), 55000,11000,5500,3000,6600,3500,'2023-06-01'),
((SELECT id FROM users WHERE email='suresh.p@marys.edu'),  48000,9600,4800,2000,5760,2500,'2023-06-01'),
((SELECT id FROM users WHERE email='anitha.s@marys.edu'),  36000,7200,3600,1000,4320,1000,'2023-06-01'),
((SELECT id FROM users WHERE email='mani.t@marys.edu'),    34000,6800,3400,1000,4080,800,'2023-06-01'),
((SELECT id FROM users WHERE email='lakshmi.b@marys.edu'), 32000,6400,3200,800,3840,600,'2023-06-01'),
((SELECT id FROM users WHERE email='vimal.c@marys.edu'),   35000,7000,3500,1000,4200,900,'2023-06-01'),
((SELECT id FROM users WHERE email='office.staff@marys.edu'),18000,3600,1800,500,2160,0,'2023-06-01'),
((SELECT id FROM users WHERE email='lab.staff@marys.edu'),   16000,3200,1600,400,1920,0,'2023-06-01'),
((SELECT id FROM users WHERE email='driver1@marys.edu'),     20000,4000,2000,500,2400,0,'2023-06-01'),
((SELECT id FROM users WHERE email='security@marys.edu'),    15000,3000,1500,300,1800,0,'2023-06-01');

-- ============================================================
-- SALARY PAYMENTS (Jun-Dec 2024)
-- ============================================================
INSERT INTO salary_payments (user_id, month, year, gross_salary, deductions, net_salary, payment_date, payment_mode, status)
SELECT u.id, m.mon, 2024,
       ss.basic + ss.hra + ss.da + ss.other_allowances,
       ss.pf_deduction + ss.tax_deduction,
       (ss.basic + ss.hra + ss.da + ss.other_allowances) - (ss.pf_deduction + ss.tax_deduction),
       STR_TO_DATE(CONCAT('2024-', LPAD(m.mon, 2, '0'), '-28'), '%Y-%m-%d'),
       'BANK_TRANSFER', 'PAID'
FROM salary_structures ss
JOIN users u ON ss.user_id = u.id
CROSS JOIN (SELECT 6 AS mon UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12) m
WHERE u.email IN ('meena.k@marys.edu','arjun.n@marys.edu','priya.v@marys.edu','senthil.m@marys.edu','kavitha.r@marys.edu',
                  'suresh.p@marys.edu','anitha.s@marys.edu','mani.t@marys.edu','lakshmi.b@marys.edu','vimal.c@marys.edu',
                  'office.staff@marys.edu','lab.staff@marys.edu','driver1@marys.edu','security@marys.edu');

-- ============================================================
-- EXPENSES (Tamil Nadu school context)
-- ============================================================
INSERT INTO expenses (category_id, amount, description, date, vendor, bill_number, status, created_by)
VALUES
(2,  8400.00,  'TNEB electricity bill - June 2024',          '2024-06-05', 'TNEB Chennai',         'TNEB-24-0601', 'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(2,  1200.00,  'Water charges - CMWSSB June 2024',           '2024-06-05', 'CMWSSB',               'CWSSB-24-061', 'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(3,  15000.00, 'Classroom whiteboard replacement',           '2024-06-12', 'Chennai Office Depot', 'INV-COD-2401', 'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(4,  8500.00,  'Lab chemicals and equipment - Biology',      '2024-06-18', 'Scientific Suppliers', 'SS-2024-0618', 'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(4,  3200.00,  'Stationery for term start 2024',             '2024-06-20', 'Annamalai Traders',    'AT-24-0620',   'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(5,  12000.00, 'Diesel for school buses - June 2024',        '2024-06-25', 'Indian Oil Petrol',    'IO-24-0625',   'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(6,  45000.00, 'Preparaion for Annual Day 2024',             '2024-07-10', 'Event Management TN',  'EM-24-0710',   'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(2,  8600.00,  'TNEB electricity bill - July 2024',          '2024-07-05', 'TNEB Chennai',         'TNEB-24-0701', 'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(3,  22000.00, 'Plumbing repairs - admin block',             '2024-07-22', 'Murugan Plumbing',     'MP-24-0722',   'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(5,  11500.00, 'Diesel for school buses - July 2024',        '2024-07-28', 'Indian Oil Petrol',    'IO-24-0728',   'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(4,  6800.00,  'Computer lab consumables',                   '2024-08-05', 'Tech Solutions TN',    'TS-24-0805',   'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(6,  18000.00, 'Sports Day equipment',                       '2024-08-15', 'Khelokricket Sports',  'KS-24-0815',   'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(2,  9100.00,  'TNEB electricity bill - Aug 2024',           '2024-08-05', 'TNEB Chennai',         'TNEB-24-0801', 'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(7,  5500.00,  'Miscellaneous admin expenses',               '2024-08-28', 'Various',              'MISC-24-0828', 'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(4,  4200.00,  'Tamil books for school library',             '2024-09-10', 'Vikatan Publications', 'VP-24-0910',   'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(3,  35000.00, 'Compound wall painting',                     '2024-09-20', 'Murugan Painters',     'MP-24-0920',   'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(5,  13000.00, 'Diesel for buses - Sep 2024',                '2024-09-28', 'Indian Oil Petrol',    'IO-24-0928',   'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu')),
(7,  2800.00,  'Office supplies - toner cartridge',          '2024-10-05', 'Print Zone Chennai',   'PZ-24-1005',   'PENDING',  (SELECT id FROM users WHERE email='admin@marys.edu')),
(6,  28000.00, 'Deepavali celebration expenses',             '2024-10-28', 'Decoration Stores TN', 'DS-24-1028',   'APPROVED', (SELECT id FROM users WHERE email='admin@marys.edu'));

-- ============================================================
-- NOTIFICATIONS
-- ============================================================
INSERT INTO notifications (title, body, type, target_role, is_read, created_by, priority)
VALUES
('Welcome to 2024-25 Academic Year', 'Dear Students and Parents, welcome to the new academic year 2024-25. Classes begin on June 3rd.', 'ANNOUNCEMENT', 'ALL', FALSE, (SELECT id FROM users WHERE email='admin@marys.edu'), 'HIGH'),
('Fee Due Reminder - July 2024', 'Monthly fees for July 2024 are due by July 10th. Kindly pay before the due date to avoid late charges.', 'FEE_REMINDER', 'PARENT', FALSE, (SELECT id FROM users WHERE email='admin@marys.edu'), 'NORMAL'),
('Tamil Nadu State Board Exam Schedule', 'Class 10 and 12 students: Board exam timetable has been released. Check the noticeboard.', 'EXAM_REMINDER', 'STUDENT', FALSE, (SELECT id FROM users WHERE email='admin@marys.edu'), 'HIGH'),
('Holiday Notice - Pongal 2025', 'School will remain closed from January 14 to 17, 2025 for Pongal festival. Classes resume January 20.', 'ANNOUNCEMENT', 'ALL', FALSE, (SELECT id FROM users WHERE email='admin@marys.edu'), 'NORMAL'),
('Sports Day Registration Open', 'Annual Sports Day will be held on August 15th. Students interested in participation must register by August 5th.', 'ANNOUNCEMENT', 'STUDENT', FALSE, (SELECT id FROM users WHERE email='admin@marys.edu'), 'NORMAL'),
('Staff Meeting - Curriculum Planning', 'All teaching staff must attend the curriculum planning meeting on Saturday 10 AM in the conference room.', 'ANNOUNCEMENT', 'TEACHER', FALSE, (SELECT id FROM users WHERE email='admin@marys.edu'), 'NORMAL'),
('Independence Day Celebration', 'Annual Independence Day celebration on August 15th. All students must wear full uniform.', 'ANNOUNCEMENT', 'ALL', FALSE, (SELECT id FROM users WHERE email='admin@marys.edu'), 'NORMAL'),
('Fee Hike Notice 2025-26', 'Notice: Nominal 5% fee revision for 2025-26 academic year. Detailed circular will be sent to parents.', 'ANNOUNCEMENT', 'PARENT', FALSE, (SELECT id FROM users WHERE email='admin@marys.edu'), 'HIGH');

-- ============================================================
-- STUDENT ATTENDANCE (sample - last 10 school days for class 10A)
-- ============================================================
SET @cls10 = (SELECT id FROM classes WHERE name='10' AND section='A' AND academic_year_id=2);
SET @teacher_id = (SELECT id FROM users WHERE email='kavitha.r@marys.edu');
SET @st1 = (SELECT s.id FROM students s WHERE admission_number='ST-2024-0005');
SET @st2 = (SELECT s.id FROM students s WHERE admission_number='ST-2024-0006');
SET @st3 = (SELECT s.id FROM students s WHERE admission_number='ST-2024-0014');
SET @st4 = (SELECT s.id FROM students s WHERE admission_number='ST-2024-0015');

INSERT INTO student_attendance (student_id, class_id, date, status, marked_by)
VALUES
(@st1, @cls10, '2024-12-09', 'PRESENT', @teacher_id),
(@st2, @cls10, '2024-12-09', 'PRESENT', @teacher_id),
(@st3, @cls10, '2024-12-09', 'ABSENT',  @teacher_id),
(@st4, @cls10, '2024-12-09', 'PRESENT', @teacher_id),
(@st1, @cls10, '2024-12-10', 'PRESENT', @teacher_id),
(@st2, @cls10, '2024-12-10', 'LATE',    @teacher_id),
(@st3, @cls10, '2024-12-10', 'PRESENT', @teacher_id),
(@st4, @cls10, '2024-12-10', 'PRESENT', @teacher_id),
(@st1, @cls10, '2024-12-11', 'PRESENT', @teacher_id),
(@st2, @cls10, '2024-12-11', 'PRESENT', @teacher_id),
(@st3, @cls10, '2024-12-11', 'PRESENT', @teacher_id),
(@st4, @cls10, '2024-12-11', 'ABSENT',  @teacher_id);

-- ============================================================
-- LEAVES
-- ============================================================
INSERT INTO leaves (user_id, leave_type, from_date, to_date, days, reason, status, approved_at)
VALUES
((SELECT id FROM users WHERE email='mani.t@marys.edu'),    'SICK',   '2024-07-15','2024-07-17',3,'Fever and cold',           'APPROVED','2024-07-14 09:00:00'),
((SELECT id FROM users WHERE email='lakshmi.b@marys.edu'), 'CASUAL', '2024-08-20','2024-08-21',2,'Personal work',            'APPROVED','2024-08-19 09:00:00'),
((SELECT id FROM users WHERE email='arjun.n@marys.edu'),   'EARNED', '2024-10-14','2024-10-16',3,'Family function - Diwali', 'APPROVED','2024-10-11 09:00:00'),
((SELECT id FROM users WHERE email='priya.v@marys.edu'),   'SICK',   '2024-11-05','2024-11-06',2,'Viral fever',              'APPROVED','2024-11-04 09:00:00'),
((SELECT id FROM users WHERE email='senthil.m@marys.edu'), 'CASUAL', '2024-12-02','2024-12-02',1,'Bank work',                'PENDING', NULL);

-- ============================================================
-- PURCHASE ORDERS
-- ============================================================
INSERT INTO purchase_orders (vendor_name, vendor_contact, category, description, quantity, unit_price, total_amount, status, ordered_date, received_date, created_by)
VALUES
('Navneet Education Ltd',     'navneet@tn.com',  'Supplies',    'Tamil Nadu State Board textbooks Std 10-12', 200, 450.00, 90000.00, 'RECEIVED', '2024-05-15','2024-05-28', (SELECT id FROM users WHERE email='admin@marys.edu')),
('Kores India Ltd',           'kores@tn.com',    'Supplies',    'Whiteboard markers, dusters, chalk',         100, 120.00, 12000.00, 'RECEIVED', '2024-06-01','2024-06-05', (SELECT id FROM users WHERE email='admin@marys.edu')),
('Samsung India Electronics', 'samsung@tn.com',  'Lab',         '55-inch Smart TV for auditorium',            2,  45000.00,90000.00, 'APPROVED', '2024-07-10', NULL,        (SELECT id FROM users WHERE email='admin@marys.edu')),
('Wipro Infrastructure',      'wipro@tn.com',    'Maintenance', 'Annual AMC for computers - 25 systems',      1, 125000.00,125000.00,'PENDING',  '2024-08-01', NULL,        (SELECT id FROM users WHERE email='admin@marys.edu')),
('Mahindra School Buses',     'mahindra@tn.com', 'Transport',   'School bus annual service contract',         3,  18000.00,54000.00, 'RECEIVED', '2024-04-01','2024-04-10', (SELECT id FROM users WHERE email='admin@marys.edu'));

-- ============================================================
-- SUMMARY
-- ============================================================
SELECT 'DATA LOAD COMPLETE' AS status;
SELECT 'Users'     AS entity, COUNT(*) AS count FROM users;
SELECT 'Students'  AS entity, COUNT(*) AS count FROM students;
SELECT 'Teachers'  AS entity, COUNT(*) AS count FROM teachers;
SELECT 'Staff'     AS entity, COUNT(*) AS count FROM staff;
SELECT 'Classes'   AS entity, COUNT(*) AS count FROM classes;
SELECT 'Admissions' AS entity, COUNT(*) AS count FROM admissions;
SELECT 'Expenses'  AS entity, COUNT(*) AS count FROM expenses;
SELECT 'Notifications' AS entity, COUNT(*) AS count FROM notifications;
