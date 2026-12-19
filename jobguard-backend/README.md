# jobguard-backend

Spring Boot 3.3.5 / Java 17 REST API for JobGuard.

```powershell
.\mvnw.cmd clean install      # build + run tests
.\mvnw.cmd spring-boot:run    # start on http://localhost:8089
```
Configuration: copy `application.properties.example` to `config\application.properties` and fill in your values (git-ignored). Spring Boot reads `./config/application.properties` automatically when started from this folder. Environment variables (`DB_PASSWORD`, `JWT_SECRET`, ...) also work.

Run from Spring Tool Suite: *File > Import > Maven > Existing Maven Projects* -> select this folder -> right-click `JobguardApplication.java` -> *Run As > Spring Boot App*. Install Lombok into STS first (run `lombok.jar` from your Maven repository `~\.m2\repository\org\projectlombok\lombok\...` and point it at STS), then *Maven > Update Project*.

Package layout: `config`, `controller`, `entity`, `repository`, `service`, `dto/request|response`, `enums`, `security`, `exception`, `util`.
Services are concrete classes (no interface/impl pairs) to keep the project small; the risk engine (`util/RiskCalculator`) is framework-free for easy unit testing.
