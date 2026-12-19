# Project Architecture

JobGuard is a three-tier application.

1. **Presentation:** static HTML/Bootstrap/JS served by any web server. `fetch()` calls (via `js/api.js`) add `Authorization: Bearer <JWT>`.
2. **Business logic:** Spring Boot. `JwtAuthenticationFilter` validates the token and loads the user (so suspended users are blocked immediately). `SecurityConfig` applies role rules (`/api/candidate/**` CANDIDATE, `/api/recruiter/**` RECRUITER, `/api/admin/**` ADMIN). Controllers validate DTOs (`@Valid`) and delegate to `@Transactional` services, which map entities to response DTOs.
3. **Data access:** Spring Data JPA repositories over Hibernate and MySQL.

```mermaid
flowchart TB
    A[Browser] --> B[Fetch API + JWT]
    B --> C[JwtAuthenticationFilter]
    C --> D[SecurityConfig role rules]
    D --> E[Controller + @Valid DTO]
    E --> F[Service @Transactional]
    F --> G[Repository]
    G --> H[(MySQL)]
    F --> I[JobVerificationService]
    I --> J[RiskCalculator - pure Java]
    E --> K[GlobalExceptionHandler -> JSON errors]
```

## Security decisions
- Passwords: BCrypt. JWT: HS256, secret from configuration, 24 h default expiry, stateless.
- Authorization is enforced twice: by URL role rules, and by ownership checks in services (e.g. external jobs are looked up by `id AND user_id`; recruiter jobs/applications are checked against the logged-in recruiter). Foreign records appear as "not found", so IDs cannot be probed.
- Password-reset tokens are random, stored only as SHA-256 hashes, valid 30 minutes; the forgot-password response never reveals whether an email exists.
- Uploads: extension allow-list, 5 MB limit, random stored names, path-traversal guard, served only through authenticated endpoints.
- The frontend escapes all user text before rendering (XSS).
- Business rules: recruiter cannot create jobs until APPROVED; every new/edited job needs admin approval; changing company name/email after review forces re-verification; rejecting a recruiter closes their active jobs.

## Risk engine
`RiskCalculator.evaluate(facts, weights)`: sum of triggered weights, capped at 100. Defaults: recruiter not verified 25, company not confirmed 25, fee requested 30, suspicious description 10, duplicate advert 10. Levels: 0-29 LOW, 30-59 MEDIUM, 60-100 HIGH. Weights/thresholds are configurable under `jobguard.risk.*`.
"Verified" means approved on JobGuard, so most external adverts will trigger the two identity indicators (score 50, MEDIUM) until companies register. This is by design of the requested weights; adjust them if you prefer.
Status labels are `FEW_WARNING_SIGNS`, `CAUTION_ADVISED`, `HIGH_CAUTION`; nothing is ever labelled "genuine". No external websites are scraped.
Future work: NLP/ML on descriptions, richer duplicate detection, authorised company-registry integrations, browser extension.

## Interview talking points
DTOs vs entities; JWT statelessness; BCrypt salting; `@Transactional` and lazy loading (`open-in-view=false`, mapping inside services); N+1 awareness; global exception handling; separating pure business rules (`RiskCalculator`) for testability; IDOR prevention.
