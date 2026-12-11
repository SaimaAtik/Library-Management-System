CREATE DATABASE IF NOT EXISTS library_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE library_db;

CREATE TABLE IF NOT EXISTS admin (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    full_name VARCHAR(100) NOT NULL DEFAULT 'Library Administrator'
);

CREATE TABLE IF NOT EXISTS students (
    student_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(100) NOT NULL,
    phone VARCHAR(25),
    email VARCHAR(120),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS books (
    book_id VARCHAR(20) PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(150) NOT NULL,
    category VARCHAR(100),
    quantity INT NOT NULL DEFAULT 0,
    available INT NOT NULL DEFAULT 0,
    CHECK (quantity >= 0),
    CHECK (available >= 0),
    CHECK (available <= quantity)
);

CREATE TABLE IF NOT EXISTS issue_records (
    issue_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    book_id VARCHAR(20) NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE NULL,
    status ENUM('ISSUED', 'RETURNED') NOT NULL DEFAULT 'ISSUED',
    CONSTRAINT fk_issue_student FOREIGN KEY (student_id)
        REFERENCES students(student_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_issue_book FOREIGN KEY (book_id)
        REFERENCES books(book_id) ON UPDATE CASCADE ON DELETE RESTRICT
);

-- Demo account: username=admin, password=admin123
-- SHA-256("admin123")
INSERT INTO admin (username, password_hash, full_name)
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Library Administrator')
ON DUPLICATE KEY UPDATE username = VALUES(username);

-- Sample data (safe to run more than once)
INSERT IGNORE INTO students (student_id, name, department, phone, email) VALUES
('S001', 'Ayesha Rahman', 'CSE', '01710000001', 'ayesha@example.com'),
('S002', 'Rahim Ahmed', 'EEE', '01710000002', 'rahim@example.com'),
('S003', 'Nusrat Jahan', 'BBA', '01710000003', 'nusrat@example.com');

INSERT IGNORE INTO books (book_id, title, author, category, quantity, available) VALUES
('B001', 'Python Programming', 'John Smith', 'Programming', 10, 10),
('B002', 'Database System Concepts', 'Abraham Silberschatz', 'Database', 7, 7),
('B003', 'Clean Code', 'Robert C. Martin', 'Software Engineering', 5, 5),
('B004', 'Computer Networks', 'Andrew S. Tanenbaum', 'Networking', 4, 4);
