
# DevTrack Lite

A simple sprint and task tracker with a Kanban board, built as a learning project to apply Spring Boot, SQL, design patterns, React, Docker, and microservices fundamentals.

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=flat&logo=springboot)
![React](https://img.shields.io/badge/React-18-61DAFB?style=flat&logo=react)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat&logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat&logo=docker)

## Features

- **Kanban Board** — Move tasks across To Do → In Progress → Done.
- **Sprint Management** — Create sprints, assign tasks, and track progress.
- **Task Due Dates** — Assign optional due dates to tasks and view deadlines directly on Kanban cards.
- **Two Progress Strategies** — Simple percentage vs priority-weighted calculation (Strategy pattern).
- **Status History** — Every task status change is logged (Observer pattern).
- **JWT Authentication** — Register/login with secure token-based authentication.
- **Microservices** — Auth service + Task service with shared JWT validation.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Backend** | Java 17, Spring Boot 3.3, Spring Security 6, Spring JDBC (`JdbcTemplate`) |
| **Database** | PostgreSQL 16 (no ORM — hand-written SQL only) |
| **Frontend** | React 18, Vite |
| **Auth** | JWT (jjwt 0.12.6), BCrypt password hashing |
| **Containerization** | Docker + Docker Compose |
| **CI** | GitHub Actions (build-only pipeline) |
| **Deployment** | Vercel (frontend), Render (backend + DB) |

## Architecture

```text
┌─────────────┐     /api/auth/*     ┌──────────────────┐
│   React UI  │◄───────────────────►│   Auth Service    │ :8081
│  (Vite)     │                     │   Spring Boot     │
│  :5173      │     /api/*          │   PostgreSQL      │
│             │◄───────────────────►│   (users table)   │
│             │   Bearer Token      └──────────────────┘
│             │
│             │     /api/*          ┌──────────────────┐
│             │◄───────────────────►│   Task Service    │
└─────────────┘   Bearer Token      │   Spring Boot     │ :8080
                                    │   PostgreSQL      │
                                    │   (sprint, task,  │
                                    │    task_history)   │
                                    └──────────────────┘
```

Both services share the same JWT signing secret. The task-service validates tokens independently without calling the auth-service.

## Design Patterns

### 1. Builder Pattern — `Task.java`

Task has optional fields with sensible defaults (status always starts as `TODO`, priority defaults to `MEDIUM`). The Builder keeps construction readable and enforces immutability after creation.

```java
Task task = new Task.Builder()
    .sprintId(1)
    .title("Fix login bug")
    .priority("HIGH")
    .build();
```

**Why:** Task objects have multiple optional fields. A constructor with 6+ parameters is difficult to read. Builder makes construction self-documenting and lets us set defaults in one place.

### 2. Strategy Pattern — `SprintProgressStrategy`

Two interchangeable algorithms for calculating sprint progress:

- **SimplePercentageStrategy:** `(done tasks / total tasks) × 100`
- **PriorityWeightedStrategy:** HIGH=3×, MEDIUM=2×, LOW=1× weight, then `(completed weight / total weight) × 100`

```java
SprintProgressStrategy strategy =
    strategies.getOrDefault(strategyName, strategies.get("simple"));

double progress = strategy.calculateProgress(tasks);
```

**Why:** Lets us swap how progress is calculated without changing SprintService. Adding a new strategy requires one new class.

### 3. Observer Pattern — `StatusChangeListener`

When a task's status changes, `TaskService` notifies all `StatusChangeListener` implementations. Currently, `TaskHistoryLogger` logs every change to the `task_history` table.

```java
taskRepository.updateStatus(taskId, newStatus);
statusChangeListener.onStatusChanged(taskId, oldStatus, newStatus);
```

**Why:** Decouples the event from what happens afterward. Additional listeners can be added for notifications or metrics without changing TaskService.

## Additional Feature: Task Due Dates

Tasks can optionally have a due date to help users manage deadlines and organize sprint work.

### How it works

- Users can select a due date while creating a task.
- Due dates are optional, so tasks can still be created without deadlines.
- The selected due date is stored in PostgreSQL using the `DATE` data type.
- The due date is returned through the task API.
- The Kanban task card displays the assigned due date.

### Example

```json
{
  "sprintId": 1,
  "title": "Fix login bug",
  "description": "Resolve authentication issue",
  "priority": "HIGH",
  "dueDate": "2026-12-10"
}
```

A task without a deadline can still be created:

```json
{
  "sprintId": 1,
  "title": "Update documentation",
  "description": "Improve project documentation",
  "priority": "MEDIUM"
}
```

The `dueDate` field is optional and defaults to `null`.

## Architecture Decisions (Interview Preparation)

**Why Spring JDBC instead of JPA/Hibernate?**

Full control over SQL queries. No ORM abstraction to debug. Every query is visible and explainable.

**Why two microservices instead of a monolith?**

Separation of concerns. Authentication logic is isolated from business logic. Each service can be deployed and scaled independently.

**How do the services communicate?**

They don't need to call each other. Both share the same JWT signing secret. The auth-service issues tokens, and the task-service validates them independently.

**Why JWT over session-based authentication?**

JWT is stateless and avoids server-side session storage. Each service can validate tokens independently.

**Why no JPA?**

JdbcTemplate with hand-written SQL provides transparency and full control over database operations.

**Why no unit tests?**

Intentionally scoped out for this version. JUnit 5 and Mockito can be added in a future iteration, starting with service-layer tests.

## API Endpoints

### Auth Service (port 8081)

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | No | Register new user |
| POST | `/api/auth/login` | No | Login and receive JWT token |

### Task Service (port 8080)

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/sprints` | Yes | List all sprints |
| POST | `/api/sprints` | Yes | Create a new sprint |
| GET | `/api/sprints/{id}/progress?strategy=simple` | Yes | Calculate sprint progress |
| GET | `/api/sprints/{id}/tasks` | Yes | List tasks for a sprint |
| POST | `/api/tasks` | Yes | Create a task (supports optional dueDate) |
| PATCH | `/api/tasks/{id}/status` | Yes | Update task status |
| GET | `/api/tasks/{id}/history` | Yes | Get task status history |
| DELETE | `/api/tasks/{id}` | Yes | Delete a task |

## Local Setup

### Prerequisites

- Docker Desktop for Windows
- Node.js 20.19+ or 22.12+ and npm
- Java 17 and Maven (only if running backend without Docker)

### 1. Start Backend and Databases

Open PowerShell or Command Prompt:

```bat
docker compose up --build
```

Docker Compose starts:

- auth-db
- task-db
- auth-service
- task-service

### 2. Start Frontend

Open another terminal:

```bat
cd frontend
npm ci
npm run dev
```

### 3. Open the Application

Open:

```text
http://localhost:5173
```

Register an account, log in, and start managing your sprints and tasks.

### Stop the Application

Press `Ctrl+C` in both terminals.

Database data persists in Docker volumes.

## Test with curl

### Register

```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","password":"password123"}'
```

### Login

```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","password":"password123"}'
```

### List Sprints

```bash
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/sprints
```

### Create a Task with Due Date

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "sprintId": 1,
    "title": "Complete documentation",
    "description": "Update project README",
    "priority": "HIGH",
    "dueDate": "2026-12-10"
  }'
```

### Create a Task without Due Date

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "sprintId": 1,
    "title": "Review code",
    "description": "Review pull requests",
    "priority": "MEDIUM"
  }'
```

### Update Task Status

```bash
curl -X PATCH http://localhost:8080/api/tasks/1/status \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"newStatus":"IN_PROGRESS"}'
```

### View Task History

```bash
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/tasks/1/history
```

## Deployment

### Frontend — Vercel

1. Import the GitHub repository into Vercel.
2. Set root directory to `frontend/`.
3. Configure environment variables:
   - `VITE_AUTH_URL`
   - `VITE_API_URL`
4. Deploy.

### Backend — Render

1. Create two Web Services on Render.
2. Connect the GitHub repository.
3. Configure root directories for auth-service and task-service.
4. Create two PostgreSQL databases.
5. Configure environment variables:
   - `SPRING_DATASOURCE_URL`
   - `SPRING_DATASOURCE_USERNAME`
   - `SPRING_DATASOURCE_PASSWORD`
   - `JWT_SECRET`
   - `CORS_ALLOWED_ORIGINS`

Both services must use the same JWT secret.

## Project Structure

```text
Dev-Track/
├── docker-compose.yml
├── README.md
├── .gitignore
├── auth-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/devtrack/auth/
│       ├── config/
│       ├── controller/
│       ├── dto/
│       ├── exception/
│       ├── model/
│       ├── repository/
│       ├── security/
│       └── service/
├── task-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/devtrack/task/
│       ├── config/
│       ├── controller/
│       ├── dto/
│       ├── exception/
│       ├── listener/
│       ├── model/
│       ├── repository/
│       ├── security/
│       └── service/
│           └── progress/
├── frontend/
│   └── src/
│       ├── api/
│       ├── components/
│       ├── context/
│       └── styles/
└── .github/
    └── workflows/
        └── build.yml
```

## Future Improvements

- Unit and integration testing using JUnit 5 and Mockito.
- Task due-date reminders and overdue task indicators.
- Task assignment to individual users.
- Sprint reports and analytics.
- Role-based authorization.
- Improved CI/CD pipeline.

## License

MIT
