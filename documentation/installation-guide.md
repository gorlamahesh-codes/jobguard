# Installation Guide (Windows 11)

## 1. Check what you already have
Open **PowerShell** and run:
```powershell
java -version
javac -version
mysql --version
mvn -version
python --version
```
- `java` and `javac` must report **17** (or newer; the project targets 17).
- `mvn` is **optional**: the project includes the Maven Wrapper (`mvnw.cmd`).
- `mysql` may say "not recognized" even when the server is installed; see below.

## 2. Install what is missing
| Tool | How |
|---|---|
| JDK 17 | Download Temurin 17 from https://adoptium.net, tick "Set JAVA_HOME" and "Add to PATH" in the installer. Reopen PowerShell. |
| MySQL 8 + Workbench | MySQL Installer from https://dev.mysql.com/downloads/installer/ -> choose *MySQL Server 8.x* and *MySQL Workbench*. Remember the root password. |
| `mysql` on PATH | Add `C:\Program Files\MySQL\MySQL Server 8.0\bin` to *Environment Variables > Path*. |
| Python 3 | https://www.python.org/downloads/ (tick "Add python.exe to PATH"). Used only to serve the frontend. |
| Maven (optional) | https://maven.apache.org/download.cgi, unzip, add `bin` to PATH. |
| Postman | https://www.postman.com/downloads/ |
| Spring Tool Suite | https://spring.io/tools (optional). |

## 3. Configure
1. Run `scripts\setup.bat` (or copy `jobguard-backend\application.properties.example` to `jobguard-backend\config\application.properties`).
2. Edit `config\application.properties`: MySQL password, a JWT secret of 32+ random characters (setup.bat makes one), admin email and password.
3. Make sure MySQL80 is running (`services.msc`).

## 4. Run
```powershell
cd JobGuard-Complete-Project\jobguard-backend
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```
In a second window:
```powershell
cd JobGuard-Complete-Project\jobguard-frontend
python -m http.server 5500
```
Or just run `scripts\start-project.bat`.

## 5. Verify
- `http://localhost:8089/api/health` -> `{"status":"UP",...}`
- `http://localhost:5500` -> home page
- Workbench: `USE jobguard_db; SHOW TABLES;` -> 10 tables

## 6. First walkthrough (checks the whole system)
1. Register a **recruiter** (with a company name). Register a **candidate** in a private window.
2. Log in as the **admin** (your configured email/password) -> *Recruiter Verification* -> Approve.
3. As the recruiter: *Post a Job*. As admin: *Job Approvals* -> Approve.
4. As the candidate: *Search Jobs* -> Apply. *Verify a Job* -> submit an advert with "registration fee" in the description and tick the fee box -> expect a HIGH result.
5. As the recruiter: *Applications* -> change status / schedule interview. The candidate sees a notification.

## Spring Tool Suite
*File > Import > Maven > Existing Maven Projects* -> `jobguard-backend`. Install Lombok into STS (see `jobguard-backend/README.md`). Right-click `JobguardApplication` -> *Run As > Spring Boot App*. Set the working directory to the project folder (default) so `config\application.properties` is found.
