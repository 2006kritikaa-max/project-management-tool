-- Project Management Tool - Database Schema
-- Technology: MySQL

CREATE DATABASE IF NOT EXISTS project_management_db;
USE project_management_db;

-- Users Table
CREATE TABLE IF NOT EXISTS Users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    role        ENUM('ADMIN', 'MANAGER', 'DEVELOPER') DEFAULT 'DEVELOPER',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Projects Table
CREATE TABLE IF NOT EXISTS Projects (
    project_id   INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    description  TEXT,
    status       ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'ON_HOLD') DEFAULT 'PENDING',
    start_date   DATE,
    end_date     DATE,
    created_by   INT,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES Users(user_id)
);

-- Tasks Table
CREATE TABLE IF NOT EXISTS Tasks (
    task_id      INT AUTO_INCREMENT PRIMARY KEY,
    project_id   INT NOT NULL,
    title        VARCHAR(150) NOT NULL,
    description  TEXT,
    assigned_to  INT,
    status       ENUM('TODO', 'IN_PROGRESS', 'REVIEW', 'DONE') DEFAULT 'TODO',
    priority     ENUM('LOW', 'MEDIUM', 'HIGH') DEFAULT 'MEDIUM',
    due_date     DATE,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES Projects(project_id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_to) REFERENCES Users(user_id)
);

-- Comments Table
CREATE TABLE IF NOT EXISTS Comments (
    comment_id   INT AUTO_INCREMENT PRIMARY KEY,
    task_id      INT NOT NULL,
    user_id      INT NOT NULL,
    content      TEXT NOT NULL,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES Tasks(task_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES Users(user_id)
);

-- Sample Data
INSERT INTO Users (username, password, full_name, email, role) VALUES
('admin', 'admin123', 'System Admin', 'admin@pmt.com', 'ADMIN'),
('yuvraj', 'pass123', 'Kritika', 'yuvraj@pmt.com', 'MANAGER'),
('dev1', 'pass123', 'Developer One', 'dev1@pmt.com', 'DEVELOPER');

INSERT INTO Projects (name, description, status, start_date, end_date, created_by) VALUES
('PMT System', 'Project Management Tool itself', 'IN_PROGRESS', '2024-01-01', '2024-06-30', 1),
('E-Commerce App', 'Online shopping platform', 'PENDING', '2024-03-01', '2024-09-30', 2);

INSERT INTO Tasks (project_id, title, description, assigned_to, status, priority, due_date) VALUES
(1, 'Setup Database', 'Create MySQL schema and tables', 2, 'DONE', 'HIGH', '2024-01-15'),
(1, 'Build GUI', 'Design Java Swing interface', 3, 'IN_PROGRESS', 'HIGH', '2024-03-01'),
(1, 'JDBC Integration', 'Connect Java app to MySQL', 2, 'IN_PROGRESS', 'MEDIUM', '2024-02-28'),
(2, 'Requirements Gathering', 'Define project scope', 2, 'TODO', 'HIGH', '2024-03-15');

INSERT INTO Comments (task_id, user_id, content) VALUES
(1, 1, 'Schema looks good, approved!'),
(2, 2, 'Use GridBagLayout for better alignment.'),
(3, 3, 'PreparedStatement added for all queries.');
