-- JobGuard database schema (MySQL 8). Matches the JPA entities.
-- OPTIONAL: the backend creates/updates these tables itself (spring.jpa.hibernate.ddl-auto=update).
-- Use this script if you prefer to create the schema manually in MySQL Workbench.
CREATE DATABASE IF NOT EXISTS jobguard_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE jobguard_db;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(150) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(120) NOT NULL,
  role VARCHAR(20) NOT NULL,
  enabled BIT(1) NOT NULL DEFAULT b'1',
  reset_token_hash VARCHAR(64) NULL,
  reset_token_expiry DATETIME(6) NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NULL,
  UNIQUE KEY uk_users_email (email),
  KEY idx_users_role (role)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS candidate_profiles (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  phone VARCHAR(20), location VARCHAR(100), skills VARCHAR(1000), education VARCHAR(200),
  experience_years INT, resume_file VARCHAR(100), resume_original_name VARCHAR(200),
  UNIQUE KEY uk_candidate_user (user_id),
  CONSTRAINT fk_candidate_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS recruiter_profiles (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  company_name VARCHAR(150) NOT NULL, company_website VARCHAR(200), official_email VARCHAR(150),
  registration_number VARCHAR(60), about VARCHAR(1000), document_paths TEXT,
  verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  admin_remarks VARCHAR(500), verified_at DATETIME(6), created_at DATETIME(6) NOT NULL,
  UNIQUE KEY uk_recruiter_user (user_id),
  KEY idx_recruiter_status (verification_status),
  CONSTRAINT fk_recruiter_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS jobs (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  recruiter_id BIGINT NOT NULL,
  title VARCHAR(150) NOT NULL, description TEXT NOT NULL, location VARCHAR(100) NOT NULL,
  salary_range VARCHAR(60), job_type VARCHAR(40),
  status VARCHAR(20) NOT NULL, admin_remarks VARCHAR(500), closes_at DATE,
  created_at DATETIME(6) NOT NULL, updated_at DATETIME(6),
  KEY idx_jobs_status (status),
  CONSTRAINT fk_jobs_recruiter FOREIGN KEY (recruiter_id) REFERENCES recruiter_profiles(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS external_jobs (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  job_url VARCHAR(1000), company_name VARCHAR(150) NOT NULL, job_title VARCHAR(150) NOT NULL,
  location VARCHAR(100), salary VARCHAR(100), recruiter_email VARCHAR(150),
  job_source VARCHAR(20) NOT NULL, description TEXT,
  fee_requested BIT(1) NOT NULL, fee_details VARCHAR(500), submitted_at DATETIME(6) NOT NULL,
  KEY idx_external_user (user_id),
  CONSTRAINT fk_external_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS job_applications (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  candidate_id BIGINT NOT NULL, job_id BIGINT NOT NULL,
  status VARCHAR(25) NOT NULL, cover_note VARCHAR(1000),
  interview_at DATETIME(6), interview_notes VARCHAR(500),
  applied_at DATETIME(6) NOT NULL, updated_at DATETIME(6),
  UNIQUE KEY uk_application_candidate_job (candidate_id, job_id),
  CONSTRAINT fk_app_candidate FOREIGN KEY (candidate_id) REFERENCES candidate_profiles(id),
  CONSTRAINT fk_app_job FOREIGN KEY (job_id) REFERENCES jobs(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS verification_reports (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  external_job_id BIGINT NOT NULL,
  risk_score INT NOT NULL, risk_level VARCHAR(10) NOT NULL, verification_status VARCHAR(40) NOT NULL,
  indicators_json TEXT, explanation TEXT, recommendations TEXT, created_at DATETIME(6) NOT NULL,
  KEY idx_report_external (external_job_id),
  CONSTRAINT fk_report_external FOREIGN KEY (external_job_id) REFERENCES external_jobs(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS job_reports (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  external_job_id BIGINT NOT NULL, reported_by BIGINT NOT NULL,
  reason VARCHAR(2000) NOT NULL, status VARCHAR(20) NOT NULL, admin_notes VARCHAR(2000),
  created_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_jobreport_external FOREIGN KEY (external_job_id) REFERENCES external_jobs(id),
  CONSTRAINT fk_jobreport_user FOREIGN KEY (reported_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS audit_logs (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NULL,
  action VARCHAR(60) NOT NULL, entity_type VARCHAR(60), entity_id BIGINT,
  details VARCHAR(1000), ip_address VARCHAR(64), created_at DATETIME(6) NOT NULL,
  KEY idx_audit_user_time (user_id, created_at),
  CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

-- 10th table (notifications), added to the nine requested tables
CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL, message VARCHAR(500) NOT NULL,
  is_read BIT(1) NOT NULL DEFAULT b'0', created_at DATETIME(6) NOT NULL,
  KEY idx_notification_user (user_id),
  CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;
