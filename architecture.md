# PulseTrack - Software Architecture Document

This document outlines the architectural blueprint for **PulseTrack** (API Monitoring & Uptime Platform). The design prioritizes modularity, scalability, and maintainability for a production-grade application serving thousands of users.

---

## 1. Folder Structure (Feature-Based)

The codebase is organized by business feature (domain) rather than technical layers, promoting high cohesion and low coupling.

```text
com.pulsetrack
├── auth/                 # Authentication & Authorization (Login, Registration, JWT)
├── monitor/              # API Monitor Management (CRUD for Monitors)
├── health/               # Health Check execution and logging
├── incident/             # Incident management (Downtime events, resolutions)
├── dashboard/            # Aggregated statistics for UI
├── notification/         # Notification channels (Email, Slack, SMS)
├── security/             # Security configs, JWT filters, Custom user details
├── config/               # Global configs (Swagger, WebClient, Async, Schedulers)
├── common/               # Shared entities, enums, constants
└── exception/            # Global exception handling and custom exceptions
```

---

## 2. Entity Diagram

```mermaid
erDiagram
    USER ||--o{ MONITOR : manages
    MONITOR ||--o{ HEALTH_CHECK_LOG : generates
    MONITOR ||--o{ INCIDENT : triggers
    INCIDENT ||--o{ NOTIFICATION_LOG : triggers
    
    USER {
        Long id PK
        String email
        String password
        String role
        Boolean isVerified
        LocalDateTime createdAt
    }
    
    MONITOR {
        Long id PK
        Long userId FK
        String name
        String url
        String method
        Integer checkIntervalMinutes
        Integer timeoutSeconds
        String status
        LocalDateTime lastCheckedAt
        LocalDateTime createdAt
    }
    
    HEALTH_CHECK_LOG {
        Long id PK
        Long monitorId FK
        Integer statusCode
        Long responseTimeMs
        Boolean isSuccess
        String errorDetails
        LocalDateTime checkedAt
    }
    
    INCIDENT {
        Long id PK
        Long monitorId FK
        String status
        String cause
        LocalDateTime startedAt
        LocalDateTime resolvedAt
    }
    
    NOTIFICATION_LOG {
        Long id PK
        Long incidentId FK
        Long userId FK
        String channel
        String status
        LocalDateTime sentAt
    }
```

---

## 3. Database Schema

The database chosen is **MySQL 8**. Below is the logical schema representation:

- **users**: `id` (PK), `email` (UNIQUE, INDEX), `password`, `role`, `is_verified`, `created_at`, `updated_at`
- **monitors**: `id` (PK), `user_id` (FK, INDEX), `name`, `url`, `method`, `check_interval_minutes`, `timeout_seconds`, `status` (UP, DOWN, PAUSED), `last_checked_at`, `created_at`, `updated_at`
- **health_check_logs**: `id` (PK), `monitor_id` (FK, INDEX), `status_code`, `response_time_ms`, `is_success`, `error_details`, `checked_at` (INDEX)
- **incidents**: `id` (PK), `monitor_id` (FK), `status` (OPEN, RESOLVED), `cause`, `started_at`, `resolved_at`
- **notification_logs**: `id` (PK), `incident_id` (FK), `user_id` (FK), `channel`, `status`, `sent_at`

*Note: Critical indices are placed on `user_id`, `monitor_id`, and `checked_at` to ensure fast read times for the dashboard.*

---

## 4. DTOs

Data Transfer Objects separate API representations from internal database models.

- **Auth**: `LoginRequest`, `RegisterRequest`, `AuthResponse` (contains JWT)
- **Monitor**: `MonitorCreateRequest`, `MonitorUpdateRequest`, `MonitorResponse`, `MonitorListResponse`
- **Health**: `HealthCheckResultDTO`
- **Incident**: `IncidentResponse`
- **Dashboard**: `DashboardStatsResponse`, `UptimeStatsDTO`, `ResponseTimeGraphDTO`

---

## 5. Repository Layer

Utilizes Spring Data JPA `JpaRepository` for data access.

- `UserRepository`: Custom method `Optional<User> findByEmail(String email)`
- `MonitorRepository`: Custom methods `List<Monitor> findByUserId(Long userId)`, `List<Monitor> findMonitorsDueForCheck(LocalDateTime threshold)`
- `HealthCheckLogRepository`: `List<HealthCheckLog> findTop10ByMonitorIdOrderByCheckedAtDesc(Long monitorId)`
- `IncidentRepository`: `Optional<Incident> findByMonitorIdAndStatus(Long monitorId, IncidentStatus status)`

---

## 6. Service Layer

Encapsulates all business logic, strictly adhering to transaction management (`@Transactional`).

- `AuthService`: Handles password hashing (BCrypt) and JWT generation.
- `MonitorService`: Validates monitor configurations, ensures user isolation.
- `HealthCheckExecutorService`: Uses `WebClient` to perform non-blocking HTTP requests.
- `IncidentManagerService`: Evaluates rules (e.g., "Alert if 2 consecutive failures") to open/close incidents.
- `NotificationService`: Dispatches alerts asynchronously.
- `DashboardService`: Aggregates metrics to produce uptime percentages and average response times.

---

## 7. Controllers

Exposes REST APIs, mapping standard HTTP verbs to service calls. Validates incoming requests using `@Valid`.

- `AuthController`: User onboarding and login.
- `MonitorController`: Resource management for monitors.
- `IncidentController`: Retrieving incident history.
- `DashboardController`: Fetching aggregated statistics for the UI frontend.

---

## 8. Scheduler Architecture

- Uses **Spring `@Scheduled`** for the MVP.
- A core `MonitorScheduler` runs a cron job every minute: `@Scheduled(cron = "0 * * * * *")`.
- **Query Strategy**: It fetches only monitors where `lastCheckedAt + checkIntervalMinutes <= currentTime`.
- **Execution**: Dispatches each required check to an asynchronous thread pool via `HealthCheckExecutorService` to prevent a slow URL from blocking the scheduler.
- **Future-proofing**: Designed so that `@Scheduler` can easily be replaced by Quartz or integrated with ShedLock for distributed, multi-instance environments.

---

## 9. Security Architecture

- **Stateless JWT Authentication**: No HTTP sessions.
- **SecurityFilterChain**: Configures CORS (for cross-origin web apps) and disables CSRF (safe due to statelessness).
- **Public Endpoints**: Allowlist for `/api/v1/auth/**`, `/v3/api-docs/**`, and `/swagger-ui/**`.
- **Protected Endpoints**: Require authorization header `Bearer {token}`.
- **Filter**: `JwtAuthenticationFilter` intercepts requests, parses the JWT, and builds the `SecurityContextHolder`.
- **Authorization**: `@PreAuthorize("hasRole('USER')")` used dynamically. Additionally, ownership logic ensures User A cannot edit User B's monitor.

---

## 10. Exception Handling

Centralized exception handling via `@RestControllerAdvice`.

- Captures: `ResourceNotFoundException`, `UnauthorizedException`, `IllegalArgumentException`, `MethodArgumentNotValidException`.
- **Standardized Error Payload**:
  ```json
  {
    "timestamp": "2026-07-10T12:00:00Z",
    "status": 400,
    "error": "Bad Request",
    "message": "Validation failed",
    "details": {
      "url": "Must be a valid HTTP/HTTPS URL"
    },
    "path": "/api/v1/monitors"
  }
  ```

---

## 11. API Endpoints

| Method | Endpoint | Description | Secure |
|--------|----------|-------------|--------|
| POST | `/api/v1/auth/register` | Register new user | No |
| POST | `/api/v1/auth/login` | Authenticate user & get JWT | No |
| GET | `/api/v1/monitors` | List user's monitors | Yes |
| POST | `/api/v1/monitors` | Create a monitor | Yes |
| GET | `/api/v1/monitors/{id}` | Get monitor details | Yes |
| PUT | `/api/v1/monitors/{id}` | Update a monitor | Yes |
| DELETE | `/api/v1/monitors/{id}` | Delete a monitor | Yes |
| GET | `/api/v1/monitors/{id}/logs`| Get recent health checks | Yes |
| GET | `/api/v1/incidents` | List user's past incidents | Yes |
| GET | `/api/v1/dashboard/stats` | Dashboard aggregates | Yes |

---

## 12. Request/Response Models

All API responses (excluding errors) will be wrapped in a uniform response structure:

```java
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
}
```

---

## 13. Configuration Classes

- `SecurityConfig`: Registers custom filters and endpoint rules.
- `JwtConfig`: Loads secrets and expiration settings from `application.yml`.
- `WebClientConfig`: Configures reactive `WebClient` with custom read/connect timeouts.
- `AsyncConfig`: Defines a `ThreadPoolTaskExecutor` customized for I/O bound tasks (health checks).
- `SwaggerConfig`: Initializes SpringDoc OpenAPI for API documentation and UI testing.

---

## 14. Utility Classes

- `JwtUtils`: Houses token generation, signature validation, and claims extraction.
- `UrlValidator`: Utility to strictly validate and sanitize domains and URLs.
- `DateUtils`: Guarantees UTC representation across the system to prevent timezone anomalies.

---

## 15. Docker Architecture

- **Dockerfile**: Implements a multi-stage build.
  - *Stage 1 (Build)*: Uses `maven:3.9-eclipse-temurin-21` to compile and package.
  - *Stage 2 (Run)*: Uses `eclipse-temurin:21-jre-alpine` for a lightweight, secure runtime environment.
- **docker-compose.yml**:
  - `pulsetrack-api`: The Spring Boot app container.
  - `pulsetrack-db`: MySQL 8 container with persistent volume mounts.
  - Internal Docker network bridging `api` and `db` ensuring database ports aren't exposed publicly.

---

## 16. Monitoring Workflow

1. `MonitorScheduler` triggers every 1 minute.
2. Queries the DB for active monitors due for a check.
3. Submits tasks to the `AsyncConfig` thread pool.
4. `HealthCheckExecutor` pings the target URL using `WebClient`.
5. Records `responseTimeMs`, `statusCode`, and `isSuccess`.
6. Saves the result to `HealthCheckLog`.
7. Synchronously passes the result to `IncidentManagerService` to evaluate for alerting.

---

## 17. Email Workflow

Uses an Event-Driven architecture to keep main workflows performant.
1. `IncidentManagerService` detects a monitor transition (UP -> DOWN or DOWN -> UP).
2. It persists an `Incident` record in the database.
3. Publishes a Spring `ApplicationEvent` (e.g., `IncidentTriggeredEvent`).
4. An `@Async` `EmailNotificationListener` catches the event.
5. Uses Thymeleaf templates to generate an HTML email.
6. Sends the payload via `JavaMailSender` (using SMTP).
7. Logs the outcome into `NotificationLog`.

---

## 18. Dashboard Calculations

- **Uptime Percentage**: `(Total Successful Checks / Total Checks) * 100`. (Optimized via batch aggregation to avoid scanning millions of rows on the fly).
- **Average Response Time**: An average derived from recent logs (e.g., last 24 hours).
- **Active Incidents**: Direct count of `Incident` records with `status = OPEN`.

---

## 19. Future Extensibility

The architecture is built to easily swap out components as load increases:
- **Message Broker (Kafka/RabbitMQ)**: Replace Spring `ApplicationEvent` with Kafka to decouple and scale the notification engine independently.
- **Time-Series Database**: Move `health_check_logs` from MySQL to a TSDB (like InfluxDB or TimescaleDB) to handle hundreds of millions of checks efficiently.
- **Distributed Health Checkers**: Extract the `health` package into a standalone Microservice that can be deployed to multiple global regions (US, EU, Asia) for geographically distributed pinging.
- **Caching (Redis)**: Introduce Redis to cache JWT blacklists and expensive dashboard aggregation queries.
