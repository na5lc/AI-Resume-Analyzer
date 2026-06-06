-- AI Resume Analyzer — Database Schema
-- H2 compatible; adapt for MySQL/PostgreSQL as needed

CREATE TABLE IF NOT EXISTS analysis_results (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_name     VARCHAR(255),
    job_description TEXT,
    resume_text   TEXT,
    score         INTEGER,
    score_label   VARCHAR(100),
    summary       TEXT,
    raw_response  TEXT,
    analyzed_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
