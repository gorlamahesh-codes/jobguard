# Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| `IllegalStateException: jobguard.jwt.secret is not configured` | No local config | Run `scripts\setup.bat`, or create `jobguard-backend\config\application.properties` from the example |
| `Access denied for user 'root'@'localhost'` | Wrong DB password | Fix `spring.datasource.password` in `config\application.properties` |
| `Communications link failure` / `Connection refused` | MySQL is not running | `services.msc` -> start **MySQL80**; check port 3306 |
| `Unknown database 'jobguard_db'` | URL lacks auto-create | Use the URL from the example (has `createDatabaseIfNotExist=true`) or create the DB in Workbench |
| `Port 8089 was already in use` | Another app on 8089 | Close it, or set `server.port=8090` in your config and change `API_BASE` in `jobguard-frontend\js\config.js` |
| Browser: "Cannot reach the server" | Backend not running / wrong URL | Open `http://localhost:8089/api/health`; check `js/config.js` |
| Browser console: CORS error | Frontend served from another origin | Add the origin to `jobguard.cors.allowed-origins` (comma separated) and restart |
| Opening `index.html` by double-click does nothing useful | `file://` origin is blocked by CORS | Use `python -m http.server 5500` |
| Maven: `release version 17 not supported` | Older JDK in use | `java -version` must be 17+; set `JAVA_HOME` to the JDK 17 folder |
| Maven cannot download dependencies | No internet / proxy | Check connection; configure proxy in `%USERPROFILE%\.m2\settings.xml` |
| `package lombok does not exist` / getters missing (STS) | Lombok not installed in the IDE | Install Lombok into STS, then *Maven > Update Project* |
| `mysql` not recognized | Not on PATH | Add the MySQL `bin` folder to PATH, or use Workbench only |
| Login says suspended | Admin suspended the account | Admin -> Users -> Activate |
| Reset-password link never arrives | No email service | Copy the link printed in the backend console |
| 403 when posting a job | Company not approved | Admin must approve the recruiter first |
| `Failed to determine a suitable driver class` | DB URL/properties not loaded | Ensure `config\application.properties` is next to `pom.xml` (not inside `src`) and you started from `jobguard-backend` |

**Reading errors:** find the first line containing `Caused by:` at the bottom of the stack trace; that is the root cause. Paste it when asking for help.
