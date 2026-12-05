# BugTrail Microservices

BugTrail provides JWT-authenticated issue tracking and notifications. All client API requests go through the gateway at `http://localhost:8080`.

## Run locally

Requirements: JDK 21 and Maven. From the project root, build the services:

```powershell
mvn clean package
```

Open four PowerShell windows in the project root and start the services in this order. Wait for Eureka before starting the other services.

1. Eureka registry:

   ```powershell
   java -jar discovery-server\target\discovery-server-0.0.1-SNAPSHOT.jar
   ```

2. Notification service. Set the shared secrets in this window; use the same values for `issue-service`:

   ```powershell
   $env:JWT_SECRET = 'replace-with-at-least-32-characters'
   $env:INTERNAL_KEY = 'replace-with-a-private-value'
   java -jar notification-service\target\notification-service-0.0.1-SNAPSHOT.jar
   ```

3. Issue service. Set the same shared secrets and the initial manager credentials:

   ```powershell
   $env:JWT_SECRET = 'replace-with-at-least-32-characters'
   $env:INTERNAL_KEY = 'replace-with-a-private-value'
   $env:MANAGER_EMAIL = 'manager@example.com'
   $env:MANAGER_PASSWORD = 'choose-a-password'
   java -jar issue-service\target\issue-service-0.0.1-SNAPSHOT.jar
   ```

4. Gateway:

   ```powershell
   java -jar api-gateway\target\api-gateway-0.0.1-SNAPSHOT.jar
   ```

`JWT_SECRET` must be at least 32 characters and match in both application services. `INTERNAL_KEY` must also match. Eureka is at `http://localhost:8761`; start only one gateway process, which registers there as `API-GATEWAY`.

## API endpoints

Use the gateway base URL `http://localhost:8080`. Send the JWT from `/api/auth/login` as `Authorization: Bearer <token>` for protected endpoints.

| Method | Path | Access |
|---|---|---|
| `POST` | `/api/auth/register` | Public; creates a reporter |
| `POST` | `/api/auth/login` | Public; returns a JWT |
| `PATCH` | `/api/users/{id}/role` | Manager |
| `POST` | `/api/issues` | Authenticated |
| `GET` | `/api/issues?status=&priority=&q=&page=&size=` | Authenticated; reporters see their own issues |
| `GET` | `/api/issues/{id}` | Authenticated |
| `PATCH` | `/api/issues/{id}/assignee` | Manager |
| `PATCH` | `/api/issues/{id}/status` | Assignee or manager |
| `GET` | `/api/issues/{id}/history` | Authenticated |
| `GET` | `/api/notifications` | Manager |
| `POST` | `/internal/notifications` | Internal service call only; use `http://localhost:8082` with `X-Internal-Key`, not routed by the gateway |

Swagger UI for the issue API is at `http://localhost:8081/swagger-ui.html`.
