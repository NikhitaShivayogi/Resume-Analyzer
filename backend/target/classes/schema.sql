-- Resume Analyzer Database Schema
-- Run this if you prefer manual setup over JPA auto-create

CREATE DATABASE IF NOT EXISTS resume_analyzer_db;
USE resume_analyzer_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    preferred_job_role VARCHAR(255),
    profile_summary TEXT,
    linkedin_url VARCHAR(500),
    github_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- User skills
CREATE TABLE IF NOT EXISTS user_skills (
    user_id BIGINT NOT NULL,
    skill VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Resumes table
CREATE TABLE IF NOT EXISTS resumes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    file_name VARCHAR(500) NOT NULL,
    file_path VARCHAR(1000) NOT NULL,
    file_type VARCHAR(100),
    file_size BIGINT,
    extracted_text LONGTEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Resume extracted skills
CREATE TABLE IF NOT EXISTS resume_extracted_skills (
    resume_id BIGINT NOT NULL,
    skill VARCHAR(255),
    FOREIGN KEY (resume_id) REFERENCES resumes(id) ON DELETE CASCADE
);

-- Job descriptions table
CREATE TABLE IF NOT EXISTS job_descriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    job_title VARCHAR(255),
    company_name VARCHAR(255),
    content LONGTEXT NOT NULL,
    experience_level VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- JD extracted keywords
CREATE TABLE IF NOT EXISTS jd_extracted_keywords (
    jd_id BIGINT NOT NULL,
    keyword VARCHAR(255),
    FOREIGN KEY (jd_id) REFERENCES job_descriptions(id) ON DELETE CASCADE
);

-- JD required skills
CREATE TABLE IF NOT EXISTS jd_required_skills (
    jd_id BIGINT NOT NULL,
    skill VARCHAR(255),
    FOREIGN KEY (jd_id) REFERENCES job_descriptions(id) ON DELETE CASCADE
);

-- Analysis results table
CREATE TABLE IF NOT EXISTS analysis_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    resume_id BIGINT NOT NULL,
    jd_id BIGINT NOT NULL,
    overall_score DOUBLE,
    match_percentage DOUBLE,
    ats_score DOUBLE,
    keyword_match_score DOUBLE,
    skills_section_score DOUBLE,
    experience_score DOUBLE,
    structure_score DOUBLE,
    ats_compatibility_score DOUBLE,
    grammar_score DOUBLE,
    shortlist_probability VARCHAR(20),
    readiness_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (resume_id) REFERENCES resumes(id) ON DELETE CASCADE,
    FOREIGN KEY (jd_id) REFERENCES job_descriptions(id) ON DELETE CASCADE
);

-- Analysis matched skills
CREATE TABLE IF NOT EXISTS analysis_matched_skills (
    analysis_id BIGINT NOT NULL,
    skill VARCHAR(255),
    FOREIGN KEY (analysis_id) REFERENCES analysis_results(id) ON DELETE CASCADE
);

-- Analysis missing skills
CREATE TABLE IF NOT EXISTS analysis_missing_skills (
    analysis_id BIGINT NOT NULL,
    skill VARCHAR(255),
    FOREIGN KEY (analysis_id) REFERENCES analysis_results(id) ON DELETE CASCADE
);

-- Analysis strengths
CREATE TABLE IF NOT EXISTS analysis_strengths (
    analysis_id BIGINT NOT NULL,
    strength VARCHAR(500),
    FOREIGN KEY (analysis_id) REFERENCES analysis_results(id) ON DELETE CASCADE
);

-- Analysis improvements
CREATE TABLE IF NOT EXISTS analysis_improvements (
    analysis_id BIGINT NOT NULL,
    improvement VARCHAR(500),
    FOREIGN KEY (analysis_id) REFERENCES analysis_results(id) ON DELETE CASCADE
);

-- Analysis learning recommendations
CREATE TABLE IF NOT EXISTS analysis_learning_recs (
    analysis_id BIGINT NOT NULL,
    recommendation VARCHAR(500),
    FOREIGN KEY (analysis_id) REFERENCES analysis_results(id) ON DELETE CASCADE
);

-- Analysis ATS suggestions
CREATE TABLE IF NOT EXISTS analysis_ats_suggestions (
    analysis_id BIGINT NOT NULL,
    suggestion VARCHAR(500),
    FOREIGN KEY (analysis_id) REFERENCES analysis_results(id) ON DELETE CASCADE
);
