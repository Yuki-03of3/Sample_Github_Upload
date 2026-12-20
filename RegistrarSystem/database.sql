-- Safe to import on an empty server OR on top of your existing dump
CREATE DATABASE IF NOT EXISTS student_enrollment_db;
USE student_enrollment_db;
CREATE TABLE IF NOT EXISTS courses (course_id VARCHAR(20) PRIMARY KEY, course_name VARCHAR(100) NOT NULL, description TEXT);
CREATE TABLE IF NOT EXISTS students (student_id VARCHAR(20) PRIMARY KEY, first_name VARCHAR(50) NOT NULL, last_name VARCHAR(50) NOT NULL,
  gender VARCHAR(10), birthdate DATE, address TEXT, contact_number VARCHAR(20), course_id VARCHAR(20),
  FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE SET NULL);
CREATE TABLE IF NOT EXISTS subjects (subject_id VARCHAR(20) PRIMARY KEY, subject_name VARCHAR(100) NOT NULL, units INT NOT NULL,
  course_id VARCHAR(20), semester VARCHAR(20), FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE);
CREATE TABLE IF NOT EXISTS enrollments (enrollment_id INT AUTO_INCREMENT PRIMARY KEY, student_id VARCHAR(20) NOT NULL,
  academic_year VARCHAR(10) NOT NULL, semester VARCHAR(20) NOT NULL, enrollment_date DATE NOT NULL, status VARCHAR(20) NOT NULL,
  FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE);
CREATE TABLE IF NOT EXISTS enrollment_subjects (id INT AUTO_INCREMENT PRIMARY KEY, enrollment_id INT NOT NULL, subject_id VARCHAR(20) NOT NULL,
  FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id) ON DELETE CASCADE,
  FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE CASCADE);
CREATE TABLE IF NOT EXISTS users (user_id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(64) NOT NULL, full_name VARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL);
ALTER TABLE users MODIFY password VARCHAR(64) NOT NULL;
INSERT IGNORE INTO users (username,password,full_name,role) VALUES ('admin',SHA2('admin123',256),'Administrator','Admin');
INSERT IGNORE INTO courses VALUES ('BSIT','BS Information Technology',NULL);
INSERT IGNORE INTO subjects VALUES ('IT214','Object Oriented Programming',3,'BSIT','1st');
