-- Placement Tracker : database schema (MySQL 8.0.16+)
-- Run:  mysql -u root -p < database/schema.sql

CREATE DATABASE IF NOT EXISTS placement_db;
USE placement_db;

-- Admin users who can log in to the web app
CREATE TABLE IF NOT EXISTS users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    branch      VARCHAR(20)  NOT NULL,
    cgpa        DECIMAL(4,2) NOT NULL CHECK (cgpa >= 0 AND cgpa <= 10),
    study_year  INT          NOT NULL CHECK (study_year BETWEEN 1 AND 4)
);

CREATE TABLE IF NOT EXISTS companies (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL UNIQUE,
    role_offered VARCHAR(100) NOT NULL,
    package_lpa  DECIMAL(5,2) NOT NULL CHECK (package_lpa >= 0),
    min_cgpa     DECIMAL(4,2) NOT NULL CHECK (min_cgpa >= 0 AND min_cgpa <= 10)
);

-- One student can apply to a company only once (UNIQUE pair)
CREATE TABLE IF NOT EXISTS applications (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    student_id  INT         NOT NULL,
    company_id  INT         NOT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'Applied'
                CHECK (status IN ('Applied', 'Shortlisted', 'Rejected', 'Selected')),
    applied_on  DATE        NOT NULL DEFAULT (CURRENT_DATE),
    UNIQUE (student_id, company_id),
    FOREIGN KEY (student_id) REFERENCES students(id)  ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS interviews (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    application_id INT          NOT NULL,
    round_name     VARCHAR(40)  NOT NULL,
    interview_date DATE         NOT NULL,
    remarks        VARCHAR(255) NOT NULL DEFAULT '',
    FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE
);
