-- ============================================================
-- School ERP - Complete Database Schema
-- MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS school_erp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE school_erp;

-- ============================================================
-- PHASE 1: AUTH & RBAC
-- ============================================================

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE
);

INSERT INTO roles (name) VALUES ('TRUST'),('ADMIN'),('TEACHER'),('STAFF'),('STUDENT'),('PARENT');

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255),
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    avatar_url VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    oauth_provider VARCHAR(20),
    oauth_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(512) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================================
-- PHASE 2: ACADEMICS
-- ============================================================

CREATE TABLE academic_years (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_current BOOLEAN DEFAULT FALSE
);

CREATE TABLE classes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(20) NOT NULL,
    section VARCHAR(5) NOT NULL,
    academic_year_id BIGINT NOT NULL,
    class_teacher_id BIGINT,
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (class_teacher_id) REFERENCES users(id),
    UNIQUE KEY uq_class_section_year (name, section, academic_year_id)
);

CREATE TABLE students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    admission_number VARCHAR(20) NOT NULL UNIQUE,
    date_of_birth DATE NOT NULL,
    gender ENUM('MALE','FEMALE','OTHER') NOT NULL,
    blood_group VARCHAR(5),
    address TEXT,
    city VARCHAR(50),
    state VARCHAR(50),
    pincode VARCHAR(10),
    class_id BIGINT NOT NULL,
    roll_number INT,
    status ENUM('ACTIVE','INACTIVE','TRANSFERRED') DEFAULT 'ACTIVE',
    admission_date DATE NOT NULL,
    previous_school VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (class_id) REFERENCES classes(id)
);

CREATE TABLE parents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    relation ENUM('FATHER','MOTHER','GUARDIAN') NOT NULL,
    occupation VARCHAR(100),
    annual_income DECIMAL(12,2),
    is_primary_contact BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE admissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inquiry_date DATE NOT NULL,
    applicant_name VARCHAR(100) NOT NULL,
    dob DATE,
    gender ENUM('MALE','FEMALE','OTHER'),
    class_applying_for VARCHAR(10),
    parent_name VARCHAR(100),
    parent_phone VARCHAR(15),
    parent_email VARCHAR(100),
    address TEXT,
    previous_school VARCHAR(200),
    status ENUM('INQUIRY','APPLIED','UNDER_REVIEW','APPROVED','REJECTED') DEFAULT 'INQUIRY',
    remarks TEXT,
    approved_by BIGINT,
    approved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (approved_by) REFERENCES users(id)
);

CREATE TABLE student_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    verified BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (student_id) REFERENCES students(id)
);

-- ============================================================
-- PHASE 3: TEACHERS, STAFF, ATTENDANCE
-- ============================================================

CREATE TABLE teachers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    employee_code VARCHAR(20) NOT NULL UNIQUE,
    department VARCHAR(50),
    designation VARCHAR(50),
    qualification VARCHAR(100),
    experience_years INT DEFAULT 0,
    joining_date DATE NOT NULL,
    is_class_teacher BOOLEAN DEFAULT FALSE,
    class_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (class_id) REFERENCES classes(id)
);

CREATE TABLE staff (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    employee_code VARCHAR(20) NOT NULL UNIQUE,
    department ENUM('ADMIN','ACCOUNTS','LIBRARY','LAB','TRANSPORT','SECURITY','HOUSEKEEPING') NOT NULL,
    designation VARCHAR(50),
    joining_date DATE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(20) NOT NULL UNIQUE,
    class_id BIGINT NOT NULL,
    teacher_id BIGINT,
    FOREIGN KEY (class_id) REFERENCES classes(id),
    FOREIGN KEY (teacher_id) REFERENCES teachers(id)
);

CREATE TABLE teacher_subject_allocations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    FOREIGN KEY (teacher_id) REFERENCES teachers(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id),
    FOREIGN KEY (class_id) REFERENCES classes(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    UNIQUE KEY uq_allocation (teacher_id, subject_id, class_id, academic_year_id)
);

CREATE TABLE student_attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    date DATE NOT NULL,
    period INT,
    status ENUM('PRESENT','ABSENT','LATE','HALF_DAY') NOT NULL,
    marked_by BIGINT,
    remarks VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (class_id) REFERENCES classes(id),
    FOREIGN KEY (marked_by) REFERENCES users(id),
    UNIQUE KEY uq_student_attendance (student_id, date, period)
);

CREATE TABLE staff_attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    staff_id BIGINT NOT NULL,
    date DATE NOT NULL,
    check_in TIME,
    check_out TIME,
    status ENUM('PRESENT','ABSENT','LATE','ON_LEAVE') NOT NULL,
    work_hours DECIMAL(4,2),
    auto_late BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (staff_id) REFERENCES staff(id),
    UNIQUE KEY uq_staff_attendance (staff_id, date)
);

CREATE TABLE leaves (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    leave_type ENUM('SICK','CASUAL','EARNED','MATERNITY') NOT NULL,
    from_date DATE NOT NULL,
    to_date DATE NOT NULL,
    days INT NOT NULL,
    reason TEXT,
    status ENUM('PENDING','APPROVED','REJECTED') DEFAULT 'PENDING',
    approved_by BIGINT,
    approved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (approved_by) REFERENCES users(id)
);

-- ============================================================
-- PHASE 4: FEES & PAYMENTS
-- ============================================================

CREATE TABLE fee_structures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    class_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    frequency ENUM('MONTHLY','QUARTERLY','SEMI_ANNUAL','ANNUAL') NOT NULL,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (class_id) REFERENCES classes(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE fee_components (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fee_structure_id BIGINT NOT NULL,
    component_name ENUM('TUITION','TRANSPORT','HOSTEL','LAB','LIBRARY','SPORTS','MISCELLANEOUS') NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    is_optional BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (fee_structure_id) REFERENCES fee_structures(id)
);

CREATE TABLE fee_discounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    discount_type ENUM('SIBLING','MERIT','STAFF_WARD','MANAGEMENT','SCHOLARSHIP') NOT NULL,
    percentage DECIMAL(5,2) DEFAULT 0,
    amount DECIMAL(10,2) DEFAULT 0,
    valid_from DATE NOT NULL,
    valid_to DATE,
    approved_by BIGINT,
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (approved_by) REFERENCES users(id)
);

CREATE TABLE student_fees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    fee_structure_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    month INT,
    year INT NOT NULL,
    due_date DATE NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    discount DECIMAL(10,2) DEFAULT 0,
    late_fee DECIMAL(10,2) DEFAULT 0,
    net_amount DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING','PARTIAL','PAID','OVERDUE','WAIVED') DEFAULT 'PENDING',
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (fee_structure_id) REFERENCES fee_structures(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (created_by) REFERENCES users(id),
    UNIQUE KEY uq_student_fee_month (student_id, fee_structure_id, month, year)
);

CREATE TABLE fee_payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_fee_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    payment_mode ENUM('ONLINE','CASH','CHEQUE','DD','BANK_TRANSFER') NOT NULL,
    amount_paid DECIMAL(10,2) NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    razorpay_order_id VARCHAR(100),
    razorpay_payment_id VARCHAR(100),
    razorpay_signature VARCHAR(500),
    transaction_reference VARCHAR(100),
    status ENUM('PENDING','SUCCESS','FAILED','REFUNDED') DEFAULT 'PENDING',
    collected_by BIGINT,
    receipt_number VARCHAR(30),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_fee_id) REFERENCES student_fees(id),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (collected_by) REFERENCES users(id)
);

-- ============================================================
-- PHASE 5: ACCOUNTS, TRANSPORT, NOTIFICATIONS
-- ============================================================

CREATE TABLE expense_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200)
);

CREATE TABLE expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description TEXT,
    date DATE NOT NULL,
    vendor VARCHAR(100),
    bill_number VARCHAR(50),
    bill_file_path VARCHAR(500),
    approved_by BIGINT,
    status ENUM('PENDING','APPROVED','REJECTED') DEFAULT 'PENDING',
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES expense_categories(id),
    FOREIGN KEY (approved_by) REFERENCES users(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE salary_structures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    basic DECIMAL(10,2) NOT NULL,
    hra DECIMAL(10,2) DEFAULT 0,
    da DECIMAL(10,2) DEFAULT 0,
    other_allowances DECIMAL(10,2) DEFAULT 0,
    pf_deduction DECIMAL(10,2) DEFAULT 0,
    tax_deduction DECIMAL(10,2) DEFAULT 0,
    effective_from DATE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE salary_payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    month INT NOT NULL,
    year INT NOT NULL,
    gross_salary DECIMAL(10,2) NOT NULL,
    deductions DECIMAL(10,2) DEFAULT 0,
    net_salary DECIMAL(10,2) NOT NULL,
    payment_date DATE,
    payment_mode VARCHAR(30),
    transaction_ref VARCHAR(100),
    status ENUM('PENDING','PAID') DEFAULT 'PENDING',
    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY uq_salary_month (user_id, month, year)
);

CREATE TABLE purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vendor_name VARCHAR(100) NOT NULL,
    vendor_contact VARCHAR(100),
    category VARCHAR(50),
    description TEXT,
    quantity INT,
    unit_price DECIMAL(10,2),
    total_amount DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING','APPROVED','RECEIVED') DEFAULT 'PENDING',
    ordered_date DATE,
    received_date DATE,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE transport_routes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_name VARCHAR(100) NOT NULL,
    route_number VARCHAR(20) NOT NULL UNIQUE,
    start_point VARCHAR(100),
    end_point VARCHAR(100),
    distance_km DECIMAL(6,2),
    stops JSON
);

CREATE TABLE buses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_id BIGINT NOT NULL,
    registration_number VARCHAR(20) NOT NULL UNIQUE,
    capacity INT NOT NULL,
    driver_id BIGINT,
    conductor_id BIGINT,
    gps_device_id VARCHAR(50),
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (route_id) REFERENCES transport_routes(id),
    FOREIGN KEY (driver_id) REFERENCES users(id),
    FOREIGN KEY (conductor_id) REFERENCES users(id)
);

CREATE TABLE student_transport (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    route_id BIGINT NOT NULL,
    bus_id BIGINT NOT NULL,
    boarding_stop VARCHAR(100),
    monthly_fee DECIMAL(10,2),
    valid_from DATE,
    valid_to DATE,
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (route_id) REFERENCES transport_routes(id),
    FOREIGN KEY (bus_id) REFERENCES buses(id)
);

CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    body TEXT NOT NULL,
    type ENUM('FEE_REMINDER','ABSENCE_ALERT','ANNOUNCEMENT','EXAM_REMINDER','GENERAL') NOT NULL,
    target_role VARCHAR(20),
    target_user_id BIGINT,
    is_read BOOLEAN DEFAULT FALSE,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    priority ENUM('LOW','NORMAL','HIGH') DEFAULT 'NORMAL',
    FOREIGN KEY (target_user_id) REFERENCES users(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
);

-- ============================================================
-- SEED DATA
-- ============================================================

INSERT INTO expense_categories (name, description) VALUES
('Salaries','Staff salaries and wages'),
('Utilities','Electricity, water, internet'),
('Maintenance','Building and equipment maintenance'),
('Supplies','Stationery, lab, office supplies'),
('Transport','Fuel and vehicle maintenance'),
('Marketing','Advertising and promotions'),
('Others','Miscellaneous expenses');

INSERT INTO academic_years (name, start_date, end_date, is_current) VALUES
('2024-25', '2024-04-01', '2025-03-31', TRUE);

-- Default admin user (password: Admin@123)
INSERT INTO users (email, password_hash, full_name, phone, is_active) VALUES
('admin@school.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6Kkk1cLuJi', 'School Admin', '9876543210', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.email='admin@school.com' AND r.name='ADMIN';
