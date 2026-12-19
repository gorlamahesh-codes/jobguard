# JobGuard - Intelligent Job Verification & Fraud Detection Platform

JobGuard helps job seekers check job adverts for scam warning signs, and offers a small trusted job board where administrator-verified recruiters publish vacancies.

> **Honest limits:** the risk score counts warning signs. It is *not* a fraud probability. A low score does not prove a job is genuine; a high score does not prove fraud.

## Project status (read this first)
| Item | Status |
|---|---|
| Risk engine logic (scoring, thresholds, cap at 100, phrase detection) | **Verified**: 18 checks run and passed during packaging |
| All frontend JavaScript parses; every frontend API call matches a backend endpoint | **Verified** by script |
| Backend Java syntax | No syntax errors found; full compile **not** possible during packaging (no access to Maven Central) |
| `mvnw.cmd clean install`, Spring startup, MySQL connection, table creation | **To verify on your laptop** (steps below) |
| Registration, login, JWT, dashboards, apply, approvals, admin operations in the browser | **To verify on your laptop**; code is written, not yet run end to end |
| Flyway migrations | Not implemented; Hibernate `ddl-auto=update` is used. `database/jobguard_db.sql` is a manual alternative |
| Email sending (password reset) | Not implemented; the reset link is printed in the backend console |
| Contact form | Demo only (sends nothing) |

If the first build fails, see `documentation/troubleshooting.md` and send me the full error text; fixing it is part of the job.

## Features
- **Candidate:** register/login, profile, resume upload, verify external jobs, re-check and keep history, report suspicious jobs, search and apply to jobs, track applications, notifications, change password.
- **Recruiter:** register with company details, upload verification documents, post/edit/close/delete jobs (only after admin approval), view applications and candidate profiles, update status, schedule interviews, notifications.
- **Admin:** dashboard, approve/reject recruiters (with documents), approve/reject jobs, investigate complaints, suspend/activate accounts, analytics charts, audit logs.

## Technology
Java 17, Spring Boot 3.3.5, Spring MVC, Spring Data JPA/Hibernate, Spring Security + JWT (jjwt 0.12), BCrypt, Jakarta Validation, Maven, MySQL 8. Frontend: HTML5, CSS3, JavaScript, Bootstrap 5, Fetch API, Chart.js (no React/Angular/Vue).

## Architecture
```mermaid
flowchart TB
    U[Users] --> FE[Frontend: HTML + Bootstrap + JS]
    FE -->|Fetch API + JWT| API[Spring Boot REST API :8089]
    API --> SEC[Spring Security + JWT filter]
    SEC --> C[Controllers + validation]
    C --> S[Services + transactions]
    S --> V[JobVerificationService -> RiskCalculator]
    S --> R[Repositories - Spring Data JPA]
    R --> H[Hibernate]
    H --> DB[(MySQL jobguard_db)]
```

## Folder structure
```
JobGuard-Complete-Project/
  jobguard-backend/   Spring Boot project (pom.xml, mvnw.cmd, src/, application.properties.example)
  jobguard-frontend/  static site (index.html, pages/, css/, js/, assets/)
  database/           jobguard_db.sql, sample-data.sql, database-setup-guide.md
  scripts/            setup.bat, start-backend.bat, start-frontend.bat, start-project.bat
  documentation/      architecture, database design, API docs, installation guide, troubleshooting
```

## Quick start (Windows 11)
1. Install JDK 17, MySQL Server 8 and Python 3 (see `documentation/installation-guide.md`).
2. Double-click `scripts\setup.bat`. It checks prerequisites, creates `jobguard-backend\config\application.properties` with a random JWT secret, and opens it.
3. In that file set `spring.datasource.password` (your MySQL password) and `jobguard.admin.password` (the first admin's password). Save.
4. Double-click `scripts\start-project.bat`.
5. Check `http://localhost:8089/api/health` returns `{"status":"UP",...}` and open `http://localhost:5500`.

Manual commands:
```powershell
## cd JobGuard-Complete-Project\jobguard-frontend
python -m http.server 5500

## run in terminal or command prompt(Run Database)
cd "C:\Users\mahiy\Downloads\mysql-8.4.13.1-winx64\mysql-8.4.13.1-winx64\bin"
.\mysqld --defaults-file="C:\Users\mahiy\Downloads\mysql-8.4.13.1-winx64\mysql-8.4.13.1-winx64\my.ini" --console

## cd JobGuard-Complete-Project\jobguard-backend
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```
Do not open the HTML files with `file://`; use the local server so API calls and CORS work.

## Accounts
- **Admin:** created at startup from `jobguard.admin.email` / `jobguard.admin.password` in your local config.
- **Candidate / Recruiter:** register on `/pages/auth/register.html`. A new recruiter is `PENDING`; log in as admin and approve them before they can post jobs.
- **Optional demo data:** `database/sample-data.sql` (local only; password `Demo@12345`).

## Main API endpoints
See `documentation/api-documentation.md` for the full list with JSON examples. Highlights: `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/candidate/verify-job`, `GET /api/candidate/verification-history`, `GET /api/jobs`, `POST /api/applications/{jobId}`, `POST /api/recruiter/jobs`, `PUT /api/admin/recruiters/{id}/approve`, `GET /api/admin/dashboard`, `GET /api/health`.

## Screenshots
Add your own after the first run, e.g. in `documentation/screenshots/` (home, verification result, candidate dashboard, admin approvals).

## Tests
```powershell
cd jobguard-backend
.\mvnw.cmd test
```
`RiskCalculatorTest` covers the scoring rules. Add API tests with Postman (see `documentation/api-documentation.md`).

## Deployment
- **Database:** managed MySQL (Railway, Aiven, PlanetScale-compatible, etc.).
- **Backend (Render/Railway):** build `./mvnw clean package -DskipTests`, run `java -jar target/jobguard-backend-1.0.0.jar`. Set environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ORIGINS` (your frontend URL), `FRONTEND_URL`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, optionally `UPLOAD_DIR` (use a persistent disk).
- **Frontend (Netlify/Vercel):** deploy the `jobguard-frontend` folder as a static site after setting `API_BASE` in `js/config.js` to your backend URL (e.g. `https://your-api.onrender.com/api`).
- Never commit passwords or secrets. Uploaded files on free hosts may be lost on restart; use persistent storage for real use.

## Troubleshooting
See `documentation/troubleshooting.md`.
