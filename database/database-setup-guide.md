# Database Setup Guide (Windows 11, MySQL 8)

The backend can create the database and all tables for you. Manual SQL is optional.

## 1. Start MySQL Server
Open **Services** (`Win + R`, type `services.msc`) and make sure **MySQL80** is *Running*. Or in an Administrator PowerShell: `net start MySQL80`.

## 2. Open MySQL Workbench
Open **MySQL Workbench**, double-click your local connection (e.g. *Local instance MySQL80*), and enter your root password.

## 3. Create the database
Either let the backend do it (the JDBC URL contains `createDatabaseIfNotExist=true`) or run:
```sql
CREATE DATABASE jobguard_db;
```

## 4. (Optional) Run the SQL script
In Workbench: **File > Open SQL Script...**, choose `database/jobguard_db.sql`, then click the lightning-bolt **Execute** button. It creates the 9 requested tables plus `notifications`.

## 5. Configure credentials (never commit them)
Copy `jobguard-backend\application.properties.example` to `jobguard-backend\config\application.properties` (`scripts\setup.bat` does this) and set:
```
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```
That file is git-ignored.

## 6. Verify the tables
Start the backend once, then in Workbench run:
```sql
USE jobguard_db;
SHOW TABLES;                 -- expect 10 tables
SELECT COUNT(*) FROM users;  -- 1 after the admin is seeded
SELECT id, email, role, enabled FROM users;
DESCRIBE verification_reports;
```
Expected tables: users, candidate_profiles, recruiter_profiles, jobs, external_jobs, job_applications, verification_reports, job_reports, audit_logs, notifications.

## 7. (Optional) Load demo data
After the first backend start: open `database/sample-data.sql` in Workbench and execute it. It adds `candidate.demo@jobguard.local` and `recruiter.demo@jobguard.local` (password `Demo@12345`), an approved demo company and two jobs. **Local testing only.**

## Useful verification queries
```sql
SELECT e.job_title, v.risk_score, v.risk_level, v.created_at
FROM verification_reports v JOIN external_jobs e ON e.id = v.external_job_id ORDER BY v.created_at DESC;

SELECT action, entity_type, created_at FROM audit_logs ORDER BY created_at DESC LIMIT 20;
SELECT status, COUNT(*) FROM job_applications GROUP BY status;
```
