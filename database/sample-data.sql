-- OPTIONAL demo data for LOCAL TESTING ONLY. Never load this into a public/production database.
-- Demo password for both accounts: Demo@12345   (BCrypt-hashed below; change or delete them after testing)
-- Run AFTER the backend has started once (so the tables exist).
USE jobguard_db;

INSERT IGNORE INTO users (email, password_hash, full_name, role, enabled, created_at, updated_at) VALUES
 ('candidate.demo@jobguard.local', '$2a$10$cGgNpUfSEy/YNVHXWMjase1X2Vc4wdVgLbj0wk.9ktIHserqfrE3W', 'Demo Candidate', 'CANDIDATE', b'1', NOW(6), NOW(6)),
 ('recruiter.demo@jobguard.local', '$2a$10$cGgNpUfSEy/YNVHXWMjase1X2Vc4wdVgLbj0wk.9ktIHserqfrE3W', 'Demo Recruiter', 'RECRUITER', b'1', NOW(6), NOW(6));

INSERT INTO candidate_profiles (user_id, phone, location, skills, education, experience_years)
SELECT id, '9000000000', 'Hyderabad', 'Java, Spring Boot, MySQL, REST', 'MCA', 0 FROM users
WHERE email='candidate.demo@jobguard.local' AND NOT EXISTS (SELECT 1 FROM candidate_profiles c WHERE c.user_id = users.id);

INSERT INTO recruiter_profiles (user_id, company_name, company_website, official_email, registration_number, about, verification_status, verified_at, created_at)
SELECT id, 'Acme Technologies', 'https://acmetech.example', 'hr@acmetech.example', 'U00000TG2020PTC000000', 'Demo company for local testing.', 'APPROVED', NOW(6), NOW(6) FROM users
WHERE email='recruiter.demo@jobguard.local' AND NOT EXISTS (SELECT 1 FROM recruiter_profiles r WHERE r.user_id = users.id);

INSERT INTO jobs (recruiter_id, title, description, location, salary_range, job_type, status, created_at, updated_at)
SELECT r.id, 'Junior Java Developer', 'Build and maintain Spring Boot REST services backed by MySQL. Work with senior engineers, write unit tests and take part in code reviews. Knowledge of Java, JPA and Git is required.', 'Hyderabad', '4-6 LPA', 'Full-time', 'ACTIVE', NOW(6), NOW(6)
FROM recruiter_profiles r WHERE r.company_name='Acme Technologies'
AND NOT EXISTS (SELECT 1 FROM jobs j WHERE j.title='Junior Java Developer' AND j.recruiter_id=r.id);

INSERT INTO jobs (recruiter_id, title, description, location, salary_range, job_type, status, created_at, updated_at)
SELECT r.id, 'QA Automation Intern', 'Learn test automation with Selenium and JUnit while supporting the release team. Good communication and basic programming skills expected.', 'Remote', 'Stipend 15k', 'Internship', 'PENDING_APPROVAL', NOW(6), NOW(6)
FROM recruiter_profiles r WHERE r.company_name='Acme Technologies'
AND NOT EXISTS (SELECT 1 FROM jobs j WHERE j.title='QA Automation Intern' AND j.recruiter_id=r.id);
