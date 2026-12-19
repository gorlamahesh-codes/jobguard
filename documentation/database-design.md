# Database Design

Database `jobguard_db`, 9 requested tables plus `notifications` (needed for the notification screens). Schema is created by Hibernate (`ddl-auto=update`); `database/jobguard_db.sql` is an equivalent manual script.

```mermaid
erDiagram
    USERS ||--o| CANDIDATE_PROFILES : has
    USERS ||--o| RECRUITER_PROFILES : has
    USERS ||--o{ EXTERNAL_JOBS : submits
    USERS ||--o{ AUDIT_LOGS : performs
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ JOB_REPORTS : files
    RECRUITER_PROFILES ||--o{ JOBS : posts
    CANDIDATE_PROFILES ||--o{ JOB_APPLICATIONS : makes
    JOBS ||--o{ JOB_APPLICATIONS : receives
    EXTERNAL_JOBS ||--o{ VERIFICATION_REPORTS : generates
    EXTERNAL_JOBS ||--o{ JOB_REPORTS : "complaints about"
```

| Table | Key columns / constraints |
|---|---|
| users | email UNIQUE, role, enabled, reset_token_hash/expiry |
| candidate_profiles | user_id UNIQUE FK, skills, resume_file |
| recruiter_profiles | user_id UNIQUE FK, company_name, official_email, verification_status, document_paths |
| jobs | recruiter_id FK, status (PENDING_APPROVAL/ACTIVE/REJECTED/CLOSED), index on status |
| external_jobs | user_id FK, job_url, fee_requested, job_source |
| job_applications | candidate_id + job_id UNIQUE, status, interview_at |
| verification_reports | external_job_id FK (many reports per advert), risk_score, risk_level, indicators_json |
| job_reports | external_job_id FK, reported_by FK, status |
| audit_logs | user_id FK (nullable), action, entity, ip_address; index (user_id, created_at) |
| notifications | user_id FK, is_read |

Enums are stored as strings. Interview details live on `job_applications`; reset-token fields live on `users`.
