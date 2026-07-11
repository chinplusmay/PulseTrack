# PulseTrack 📈

PulseTrack is a robust API Monitoring and Uptime tracking platform built with Spring Boot. It allows users to continuously monitor the health of their HTTP endpoints, track downtime incidents, and visualize aggregated statistics through a dashboard.

## 🚀 Features

- **Uptime Monitoring**: Schedule automated health checks for any HTTP/HTTPS endpoint.
- **Incident Tracking**: Automatically detect API failures, create downtime incidents, and track resolution times.
- **Email Notifications**: Asynchronous email alerts powered by Mailtrap to notify you when a monitor goes down or recovers.
- **Aggregated Dashboards**: Real-time statistics including Overall Uptime %, Average Response Time, and Daily Incident counts.
- **Multi-Tenant Security**: JWT-based Bearer Authentication ensuring users can only manage and view their own monitors.
- **Interactive API Docs**: Fully documented OpenAPI 3 (Swagger) interface.

## 🛠️ Tech Stack

- **Backend**: Java 17, Spring Boot 3.4.0
- **Database**: MySQL 8.0, Spring Data JPA / Hibernate
- **Security**: Spring Security, JWT (JSON Web Tokens)
- **Email**: Spring Mail (JavaMailSender)
- **Documentation**: SpringDoc OpenAPI (Swagger UI)
- **Containerization**: Docker, Docker Compose (Multi-stage builds)

## 📦 Prerequisites

To run this project, you will need:
- [Docker](https://www.docker.com/products/docker-desktop/) and Docker Compose
- (Optional) Java 17 and Maven 3.9+ if running natively

## 🐳 Getting Started (Docker)

The easiest way to run PulseTrack is using the provided Docker Compose configuration, which automatically orchestrates the application and the MySQL database.

1. **Clone the repository** (if you haven't already).
2. **Start the application**:
   ```bash
   docker compose up --build
   ```
3. **Wait for initialization**:
   Docker will provision MySQL, wait for it to become healthy, and then boot up the Spring Boot application.
4. **Access the Application**:
   Once the logs indicate the application has started, the API will be available on port `8080`.

## 📚 API Documentation

PulseTrack includes a fully interactive Swagger UI for testing endpoints.

1. Navigate to: `http://localhost:8080/swagger-ui.html`
2. **Create a User**: Use the `POST /api/v1/auth/register` endpoint to create an account.
3. **Log In**: Use the `POST /api/v1/auth/login` endpoint to receive your JWT token.
4. **Authorize**: Click the padlock **Authorize** button at the top of the Swagger page and paste your token. You can now securely interact with all other endpoints!

## ⚙️ Environment Variables

The application can be configured using the following environment variables (which are automatically handled in the Docker Compose setup):

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | Database host address | `localhost` |
| `DB_PORT` | Database port | `3306` |
| `DB_NAME` | Database name | `pulsetrack` |
| `DB_USER` | Database user | `root` |
| `DB_PASS` | Database password | `Chinu123` |
| `JWT_SECRET` | Secret key for JWT signing | `(Long secure string)`|
| `JWT_EXPIRATION` | JWT expiration time in ms | `86400000` (24 hours) |

## 🏗️ Project Structure

- `auth/`: JWT Security, User authentication, and authorization.
- `monitor/`: CRUD operations for configuring API endpoints to watch.
- `health/`: The core execution engine that pings URLs and records history.
- `incident/`: Downtime detection, logging, and resolution tracking.
- `notification/`: Asynchronous email alerts.
- `dashboard/`: Aggregated statistics and metric calculations.
- `scheduler/`: Cron jobs that trigger the health checks.

## 📄 License

This project is licensed under the Apache 2.0 License.
