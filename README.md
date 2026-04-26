# Collaborative Task Tracking System (Backend)

A Spring Boot REST backend for team task management with JWT authentication, projects, task assignment, comments, and file attachments.

## Features

- User registration, login, logout, and profile update
- JWT-based stateless authentication
- Project creation and project membership management
- Task CRUD, assignment, status updates, filtering, sorting, and search
- Task comments
- Task attachments (local file storage)
- Validation + global API error handling
- Optional AI helper endpoint for generating task descriptions
- OpenAPI/Swagger UI

## Tech Stack

- Java 17+
- Spring Boot
- Spring Security + JWT (`jjwt`)
- Spring Data JPA
- H2 (default local) and PostgreSQL profile
- Maven Wrapper (`mvnw.cmd`)

## Project Structure

- `src/main/java/com/collaborative_task_tracking_system/controller` - REST endpoints
- `src/main/java/com/collaborative_task_tracking_system/service` - business logic
- `src/main/java/com/collaborative_task_tracking_system/entity` - JPA entities
- `src/main/java/com/collaborative_task_tracking_system/repository` - data access
- `src/main/java/com/collaborative_task_tracking_system/security` - JWT and auth infra
- `src/main/java/com/collaborative_task_tracking_system/exception` - API exception handling

## Quick Start

### 1) Run tests

```powershell
cd "C:\Users\User\Documents\GitHub\Collaborative Task Tracking System"
.\mvnw.cmd test
```

### 2) Run application (H2 default)

```powershell
cd "C:\Users\User\Documents\GitHub\Collaborative Task Tracking System"
.\mvnw.cmd spring-boot:run
```

### 3) Run with PostgreSQL profile

Update `src/main/resources/application-postgres.properties` then run:

```powershell
cd "C:\Users\User\Documents\GitHub\Collaborative Task Tracking System"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

## API Documentation

After startup:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Main Endpoints

- Auth
  - `POST /api/auth/register`
  - `POST /api/auth/login`
  - `POST /api/auth/logout`
- User
  - `GET /api/users/me`
  - `PUT /api/users/me`
- Projects
  - `POST /api/projects`
  - `GET /api/projects`
  - `POST /api/projects/{projectId}/members/{userId}`
- Tasks
  - `POST /api/tasks`
  - `GET /api/tasks/{taskId}`
  - `GET /api/tasks`
  - `PUT /api/tasks/{taskId}`
  - `PATCH /api/tasks/{taskId}/status`
  - `PATCH /api/tasks/{taskId}/assign/{userId}`
  - `DELETE /api/tasks/{taskId}`
- Comments
  - `POST /api/tasks/{taskId}/comments`
  - `GET /api/tasks/{taskId}/comments`
- Attachments
  - `POST /api/tasks/{taskId}/attachments`
  - `GET /api/tasks/{taskId}/attachments`
  - `GET /api/attachments/{attachmentId}/download`
- Optional AI helper
  - `POST /api/ai/task-summary`

## Authentication Flow (Example)

1. Register user via `/api/auth/register`
2. Login via `/api/auth/login` and copy `token`
3. Send header for protected endpoints:
   - `Authorization: Bearer <token>`

## Notes

- Default storage for uploads: `uploads/`
- Default local DB is in-memory H2 for fast development
- For production, switch to PostgreSQL and set a strong `app.jwt.secret`


Review by Airtribe

## Submission Checklist

- [ ] Push code to a **public** GitHub repository
- [ ] Replace this line with your repository link: `https://github.com/<your-username>/<your-repo>`
- [ ] Ensure `README.md` reflects your final config
- [ ] Verify tests pass before submitting

