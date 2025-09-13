-- MySQL Database Setup for Student Grade Generation System

-- Create database
CREATE DATABASE IF NOT EXISTS studentgrade;

-- Use the database
USE studentgrade;

-- Create students table
CREATE TABLE IF NOT EXISTS students (
                                        id INT AUTO_INCREMENT PRIMARY KEY,
                                        student_id VARCHAR(10) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    mark1 INT NOT NULL CHECK (mark1 >= 0 AND mark1 <= 100),
    mark2 INT NOT NULL CHECK (mark2 >= 0 AND mark2 <= 100),
    mark3 INT NOT NULL CHECK (mark3 >= 0 AND mark3 <= 100),
    mark4 INT NOT NULL CHECK (mark4 >= 0 AND mark4 <= 100),
    mark5 INT NOT NULL CHECK (mark5 >= 0 AND mark5 <= 100),
    total INT NOT NULL,
    average_marks INT NOT NULL,
    grade VARCHAR(1) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- Create index on student_id for faster lookups
CREATE INDEX idx_student_id ON students(student_id);

-- Display table structure
DESCRIBE students;

-- Sample queries to verify the setup
-- SELECT * FROM students;
-- SELECT COUNT(*) as total_students FROM students;