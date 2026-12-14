# BugTrail: Issue Tracker Microservices
 
A backend issue tracking system built with Java 21 and Spring Boot microservices.
 
## Tech Stack
Java 21, Spring Boot 3, Spring Cloud (Gateway, Eureka), Spring Security with JWT, Spring Data JPA, JDBC, H2, MySQL (optional), Swagger/OpenAPI, JUnit 5, Mockito, Maven, GitHub Actions
 
## Architecture
```
Client -> API Gateway (8080) -+-> Issue Service (8081)
                              +-> Notification Service (8082)
Services register with Eureka (8761).
Issue Service -> Notification Service (internal call, protected by a shared key)
```
 
| Module | Responsibility |
|---|---|
| discovery-server | Eureka service registry |
| api-gateway | Single entry point and routing |
| issue-service | Authentication, user roles, issues and history |
| notification-service | Stores and lists notifications |
 
## Features
- Register and log in with JWT; passwords hashed with BCrypt
- Three roles: REPORTER, DEVELOPER, MANAGER
- Create, view and search issues with filters and pagination
- Managers assign issues to developers
- Workflow: OPEN -> IN_PROGRESS -> RESOLVED -> CLOSED (IN_PROGRESS can go back to OPEN, RESOLVED can go back to IN_PROGRESS)
- Due date set by priority: CRITICAL 1 day, HIGH 3, MEDIUM 7, LOW 14
- Change history for every issue
- Optimistic locking on status updates
 
## API (through the gateway, port 8080)
| Method | Path | Access |
|---|---|---|
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |
| POST | /api/issues | Logged in |
| GET | /api/issues?status=&priority=&q=&page=&size= | Logged in (reporters see their own) |
| GET | /api/issues/{id} | Logged in (reporters see their own) |
| GET | /api/issues/{id}/history | Logged in (reporters see their own) |
| PATCH | /api/issues/{id}/assignee | Manager |
| PATCH | /api/issues/{id}/status | Assignee or manager |
| PATCH | /api/users/{id}/role | Manager |
| GET | /api/notifications | Manager |
 
## How to Run
Requirements: JDK 21 and Maven.
 
1. Set the variables listed in `.env.example` in **every** terminal. The app does not read a `.env` file by itself. `JWT_SECRET` (32+ characters) must be the same for both services.
2. Start each module in its own terminal, from the project root, in this order:
```bash
mvn -pl discovery-server spring-boot:run
mvn -pl issue-service spring-boot:run
mvn -pl notification-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```
3. Register and log in, then send the token as `Authorization: Bearer <token>`.
 
Swagger UI for the Issue Service: http://localhost:8081/swagger-ui.html
 
H2 is used by default, so no database installation is needed. To use MySQL for the Issue Service, create a `bugtrail` database, set `DB_PASSWORD` (and `DB_USERNAME` if not `root`), and set `SPRING_PROFILES_ACTIVE=mysql` in that terminal.
 
## Tests
```bash
mvn verify
```
GitHub Actions runs the same command on every push and pull request.
 
## Author
Khushi Khete
 
