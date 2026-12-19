# API Documentation

Base URL: `http://localhost:8089`. Send `Authorization: Bearer <token>` on protected endpoints. Errors share one shape:
```json
{"timestamp":"2026-12-18T10:00:00","status":400,"error":"Bad Request","message":"Validation failed. Please check the highlighted fields.","path":"/api/auth/register","fieldErrors":{"password":"Password must be 8-64 characters and contain a letter and a digit"}}
```
Unauthenticated -> 401, wrong role -> 403.

## Endpoint table
| Method | Endpoint | Auth | Purpose | Status codes |
|---|---|---|---|---|
| POST | `/api/auth/register` | public | Register CANDIDATE or RECRUITER | 201 / 400 / 409 |
| POST | `/api/auth/login` | public | Login, returns JWT | 200 / 401 / 403 |
| POST | `/api/auth/forgot-password` | public | Generate reset link (console) | 200 |
| POST | `/api/auth/reset-password` | public | Set new password with token | 200 / 400 |
| POST | `/api/auth/change-password` | any logged in | Change own password | 200 / 400 |
| GET | `/api/health` | public | Health check | 200 |
| GET | `/api/public/stats` | public | Home page counters | 200 |
| GET | `/api/jobs?q=&location=` | public | Search ACTIVE jobs | 200 |
| GET | `/api/jobs/{id}` | public | Job details (ACTIVE only) | 200 / 404 |
| GET | `/api/notifications` | logged in | My notifications | 200 |
| GET | `/api/notifications/unread-count` | logged in | Unread count | 200 |
| PUT | `/api/notifications/{id}/read` | logged in | Mark one read | 200 / 404 |
| PUT | `/api/notifications/read-all` | logged in | Mark all read | 200 |
| GET | `/api/candidate/dashboard` | CANDIDATE | Dashboard data | 200 |
| GET | `/api/candidate/profile` | CANDIDATE | My profile | 200 |
| PUT | `/api/candidate/profile` | CANDIDATE | Update profile | 200 / 400 |
| POST | `/api/candidate/resume` | CANDIDATE | Upload resume (multipart `file`) | 200 / 400 |
| GET | `/api/candidate/resume` | CANDIDATE | Download my resume | 200 / 404 |
| POST | `/api/candidate/verify-job` | CANDIDATE | Submit external job, returns report | 201 / 400 |
| GET | `/api/candidate/verification-history` | CANDIDATE | My verified adverts (latest report each) | 200 |
| GET | `/api/candidate/verification-history/{id}` | CANDIDATE | One advert with all reports | 200 / 404 |
| POST | `/api/candidate/verification-history/{id}/recheck` | CANDIDATE | New report for same advert | 200 / 404 |
| POST | `/api/candidate/report-job` | CANDIDATE | Report suspicious advert | 201 / 400 / 404 |
| POST | `/api/applications/{jobId}` | CANDIDATE | Apply for job | 201 / 400 / 404 / 409 |
| GET | `/api/candidate/applications` | CANDIDATE | My applications | 200 |
| GET | `/api/recruiter/dashboard` | RECRUITER | Dashboard data | 200 |
| GET / PUT | `/api/recruiter/company` | RECRUITER | View / update company | 200 / 400 |
| POST | `/api/recruiter/company/documents` | RECRUITER | Upload document (multipart `file`) | 200 / 400 |
| DELETE | `/api/recruiter/company/documents/{storedName}` | RECRUITER | Delete document | 200 / 404 |
| GET | `/api/recruiter/jobs` | RECRUITER | My jobs | 200 |
| GET | `/api/recruiter/jobs/{id}` | RECRUITER | My job | 200 / 404 |
| POST | `/api/recruiter/jobs` | RECRUITER | Create job (needs APPROVED company) | 201 / 400 / 403 |
| PUT | `/api/recruiter/jobs/{id}` | RECRUITER | Edit job (returns to PENDING_APPROVAL) | 200 / 400 / 404 |
| PUT | `/api/recruiter/jobs/{id}/close` | RECRUITER | Close job | 200 / 404 |
| DELETE | `/api/recruiter/jobs/{id}` | RECRUITER | Delete job without applications | 200 / 400 / 404 |
| GET | `/api/recruiter/applications?jobId=` | RECRUITER | Applications (optionally per job) | 200 |
| GET | `/api/recruiter/applications/{id}` | RECRUITER | Application + candidate profile | 200 / 404 |
| PUT | `/api/recruiter/applications/{id}/status` | RECRUITER | Update status | 200 / 400 / 404 |
| PUT | `/api/recruiter/applications/{id}/interview` | RECRUITER | Schedule interview | 200 / 400 / 404 |
| GET | `/api/recruiter/applications/{id}/resume` | RECRUITER | Download applicant resume | 200 / 404 |
| GET | `/api/admin/dashboard` | ADMIN | Counters + recent activity | 200 |
| GET | `/api/admin/analytics` | ADMIN | Chart data | 200 |
| GET | `/api/admin/users?role=` | ADMIN | List users | 200 |
| PUT | `/api/admin/users/{id}/suspend | activate` | ADMIN | Suspend / activate (not admins) | 200 / 403 / 404 |
| GET | `/api/admin/recruiters?status= , /pending , /{id}` | ADMIN | List / details | 200 / 404 |
| PUT | `/api/admin/recruiters/{id}/approve` | ADMIN | Approve | 200 / 404 |
| PUT | `/api/admin/recruiters/{id}/reject` | ADMIN | Reject (remarks required) | 200 / 400 / 404 |
| GET | `/api/admin/recruiters/{id}/documents/{storedName}` | ADMIN | Download company document | 200 / 404 |
| GET | `/api/admin/jobs?status=` | ADMIN | List jobs | 200 |
| PUT | `/api/admin/jobs/{id}/approve | reject` | ADMIN | Approve / reject (remarks for reject) | 200 / 400 / 404 |
| GET | `/api/admin/verifications` | ADMIN | Latest 200 verification reports | 200 |
| GET | `/api/admin/reports?status= , /{id} , /{id}/verification` | ADMIN | Complaints and context | 200 / 404 |
| PUT | `/api/admin/reports/{id}` | ADMIN | Update complaint status/notes | 200 / 400 / 404 |
| GET | `/api/admin/audit-logs` | ADMIN | Latest 200 audit entries | 200 |

## Examples
**Register** `POST /api/auth/register`
```json
{"fullName":"Asha Rao","email":"asha@example.com","password":"Strong@123","role":"CANDIDATE"}
```
Recruiter adds `"companyName":"Acme Technologies","companyWebsite":"https://acme.example","officialEmail":"hr@acme.example"`.
Response `201`: `{"token":"eyJ...","role":"CANDIDATE","fullName":"Asha Rao","email":"asha@example.com"}`

**Login** `POST /api/auth/login` -> `{"email":"asha@example.com","password":"Strong@123"}`

**Verify a job** `POST /api/candidate/verify-job`
```json
{"jobUrl":"https://example.com/job/123","companyName":"QuickHire Pvt Ltd","jobTitle":"Data Entry Executive","location":"Remote","salary":"50000/month","recruiterEmail":"hr.quickhire@gmail.com","jobSource":"SOCIAL_MEDIA","description":"Pay a registration fee of 2000, refundable. Contact on WhatsApp only.","feeRequested":true,"feeDetails":"Rs 2000 registration"}
```
Response `201` (abridged): `latestReport` = `{"riskScore":90,"riskLevel":"HIGH","verificationStatus":"HIGH_CAUTION","indicators":[...5 items...],"explanation":"...","recommendations":[...],"disclaimer":"This is a heuristic risk indicator, not a fraud probability..."}`.
(25 + 25 + 30 + 10 = 90; duplicate adds 10 only if the same advert was submitted before.)

**Create job** `POST /api/recruiter/jobs`
```json
{"title":"Junior Java Developer","description":"Build and maintain Spring Boot REST services backed by MySQL.","location":"Hyderabad","salaryRange":"4-6 LPA","jobType":"Full-time","closesAt":"2027-01-31"}
```
**Reject recruiter** `PUT /api/admin/recruiters/{id}/reject` -> `{"remarks":"Documents unreadable"}`
**Schedule interview** `PUT /api/recruiter/applications/{id}/interview` -> `{"interviewAt":"2027-01-10T10:30","notes":"Google Meet link"}`

## Postman testing
1. Create an environment with `base = http://localhost:8089` and `token` (empty).
2. `POST {{base}}/api/auth/login`; in the **Tests** tab add: `pm.environment.set("token", pm.response.json().token);`
3. For protected requests set *Authorization > Bearer Token* = `{{token}}`.
4. Suggested negative cases: duplicate email (409), weak password (400), wrong password (401), candidate calling `/api/admin/dashboard` (403), no token (401), recruiter creating a job before approval (403), applying twice (409), reading another user's verification id (404), rejecting without remarks (400), uploading a `.exe` (400).
5. Suggested order: register candidate -> register recruiter -> admin login -> approve recruiter -> recruiter login -> create job -> admin approve job -> candidate search -> apply -> recruiter status/interview -> candidate verify-job -> history -> recheck -> report-job -> admin reports.

## MySQL checks after each step
```sql
SELECT id,email,role,enabled FROM users;
SELECT id,company_name,verification_status FROM recruiter_profiles;
SELECT id,title,status FROM jobs;
SELECT id,risk_score,risk_level FROM verification_reports;
SELECT action,created_at FROM audit_logs ORDER BY id DESC LIMIT 10;
```
