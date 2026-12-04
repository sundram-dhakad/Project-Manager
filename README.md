# DevTrack Lite

A simple sprint and task tracker with a Kanban board, built as a learning project to apply Spring Boot, SQL, design patterns, React, Docker, and microservices fundamentals.

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=flat&logo=springboot)
![React](https://img.shields.io/badge/React-18-61DAFB?style=flat&logo=react)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat&logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat&logo=docker)

## Features

- **Kanban Board** — Move tasks across To Do → In Progress → Done
- **Sprint Management** — Create sprints, assign tasks, track progress
- **Two Progress Strategies** — Simple percentage vs priority-weighted calculation (Strategy pattern)
- **Status History** — Every task status change is logged (Observer pattern)
- **JWT Authentication** — Register/login with secure token-based auth
- **Microservices** — Auth service + Task service with shared JWT validation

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

```
┌─────────────┐     /api/auth/*     ┌──────────────────┐
│   React UI  │◄───────────────────►│   Auth Service    │ :8081
│  (Vite)     │                     │   Spring Boot     │
│  :5173      │     /api/*          │   PostgreSQL      │
│             │◄───────────────────►│   (users table)   │
│             │   Bearer Token      └──────────────────┘
│             │                     
│             │     /api/*          ┌──────────────────┐
│             │◄───────────────────►│   Task Service    │ :8080
└─────────────┘   Bearer Token      │   Spring Boot     │
                                    │   PostgreSQL      │
                                    │   (sprint, task,  │
                                    │    task_history)   │
                                    └──────────────────┘
```

Both services share the same JWT signing secret — the task-service validates tokens independently without calling the auth-service.

## Design Patterns

### 1. Builder Pattern — `Task.java`

Task has optional fields with sensible defaults (status always starts as `TODO`, priority defaults to `MEDIUM`). The Builder keeps construction readable and enforces immutability after creation.

```java
Task task = new Task.Builder()
    .sprintId(1)
    .title("Fix login bug")
    .priority("HIGH")
    .build();
// task.status == "TODO" (default)
// No setters for title, description, priority after build
```

**Why**: Task objects have multiple optional fields. A constructor with 6+ parameters is unreadable. Builder makes construction self-documenting and lets us set defaults in one place.

### 2. Strategy Pattern — `SprintProgressStrategy`

Two interchangeable algorithms for calculating sprint progress:

- **SimplePercentageStrategy**: `(done tasks / total tasks) × 100`
- **PriorityWeightedStrategy**: HIGH=3×, MEDIUM=2×, LOW=1× weight, then `(completed weight / total weight) × 100`

```java
// SprintService picks the strategy at runtime based on query param
SprintProgressStrategy strategy = strategies.getOrDefault(strategyName, strategies.get("simple"));
double progress = strategy.calculateProgress(tasks);
```

**Why**: Lets us swap how progress is calculated without touching SprintService. Adding a new strategy = one new class, zero changes to existing code. Open/Closed Principle in action.

### 3. Observer Pattern — `StatusChangeListener`

When a task's status changes, `TaskService` notifies all `StatusChangeListener` implementations. Currently, `TaskHistoryLogger` logs every change to the `task_history` table.

```java
// In TaskService.updateStatus():
taskRepository.updateStatus(taskId, newStatus);
statusChangeListener.onStatusChanged(taskId, oldStatus, newStatus);
```

**Why**: Decouples the "something happened" event from "what to do about it." If we later want to send notifications or update metrics, we add another listener — TaskService doesn't change.

## Architecture Decisions (Q&A — Interview Prep)

**Why Spring JDBC instead of JPA/Hibernate?**
> Full control over SQL queries. No ORM abstraction to debug. Direct application of PL/SQL knowledge from Cognizant DN 5.0 training. Every query is visible and explainable — no magic behind `findBySprintIdOrderByCreatedAtAsc`.

**Why two microservices instead of a monolith?**
> Separation of concerns — authentication logic is isolated from business logic. Each service has its own database, can be deployed and scaled independently. The scope is small enough (2 services) to remain interview-defensible.

**How do the services communicate?**
> They don't need to call each other. Both share the same JWT signing secret. The auth-service issues tokens, and the task-service validates them independently using the shared secret. No inter-service HTTP calls needed.

**Why JWT over session-based auth?**
> Stateless — no server-side session storage needed. Works cleanly with microservices since each service can validate the token independently. The token contains the username, so we don't need a shared session store.

**Why no JPA for a project this simple?**
> JPA adds complexity (entity lifecycle, lazy loading, N+1 problems, merge vs persist) that would be hard to explain if asked. JdbcTemplate with hand-written SQL is transparent — I can explain every query and its execution plan.

**Why no unit tests?**
> Intentionally scoped out for this version. Would add JUnit 5 + Mockito as a next iteration, starting with service-layer tests.

## API Endpoints

### Auth Service (port 8081)

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | ❌ | Register new user (username + password) |
| POST | `/api/auth/login` | ❌ | Login, returns JWT token |

### Task Service (port 8080)

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/sprints` | ✅ | List all sprints |
| POST | `/api/sprints` | ✅ | Create a new sprint |
| GET | `/api/sprints/{id}/progress?strategy=simple\|weighted` | ✅ | Sprint progress (Strategy pattern) |
| GET | `/api/sprints/{id}/tasks` | ✅ | List tasks for a sprint (JOIN query) |
| POST | `/api/tasks` | ✅ | Create a task (Builder pattern) |
| PATCH | `/api/tasks/{id}/status` | ✅ | Update task status (Observer pattern → logs history) |
| GET | `/api/tasks/{id}/history` | ✅ | Get status change history |
| DELETE | `/api/tasks/{id}` | ✅ | Delete a task |

## Local Setup

### Prerequisites

- Docker Desktop for Windows, installed and running (includes Docker Compose)
- Node.js 20.19+ or 22.12+ and npm
- Java 17 and Maven only if running the backend without Docker

### Run locally on Windows

Open Command Prompt or PowerShell in the project directory.

#### 1. Start the backend and databases

In the first terminal, run:

```bat
cd /d "C:\Users\asus\Downloads\Project Manager App"
docker compose up --build
```

Keep this terminal open while using the app. Docker Desktop must be running. Compose starts the two PostgreSQL databases and the auth and task services.

#### 2. Start the frontend

Open a second terminal and run:

```bat
cd /d "C:\Users\asus\Downloads\Project Manager App\frontend"
npm ci
npm run dev
```

Run `npm ci` once after cloning or when dependencies change. For later runs, use `npm run dev`.

#### 3. Open and use the app

Open the URL printed by Vite, usually `http://localhost:5173`. Register an account and use the shared sprint board. Keep both terminals running while using the app.

#### Stop the app

Press `Ctrl+C` in each terminal. The databases persist between runs in Docker volumes.

### What happens on startup

1. Docker Compose starts 4 containers: `auth-db`, `task-db`, `auth-service`, and `task-service`
2. Both databases auto-create their tables via `schema.sql` (Spring Boot `sql.init.mode=always`)
3. Task database seeds 1 sample sprint + 5 sample tasks
4. Register a new user, login, and start using the Kanban board

### Test with curl

```bash
# Register a user
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","password":"password123"}'

# Login
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","password":"password123"}'
# Returns: {"token":"eyJhbG...","username":"demo"}

# Use the token for task-service requests
TOKEN="<paste token here>"

# List sprints
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/sprints

# Get tasks for sprint 1
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/sprints/1/tasks

# Get progress (simple strategy)
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/sprints/1/progress?strategy=simple

# Get progress (priority-weighted strategy)
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/sprints/1/progress?strategy=weighted

# Create a task
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"sprintId":1,"title":"New feature","description":"Build something cool","priority":"HIGH"}'

# Move task to IN_PROGRESS
curl -X PATCH http://localhost:8080/api/tasks/1/status \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"newStatus":"IN_PROGRESS"}'

# View task history
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/tasks/1/history
```

## Deployment

### Frontend → Vercel (Free)

1. Import GitHub repo into Vercel
2. Set root directory to `frontend/`
3. Set environment variables:
   - `VITE_AUTH_URL` = your deployed auth-service URL
   - `VITE_API_URL` = your deployed task-service URL
4. Deploy — Vercel auto-builds on every push to main

### Backend → Render (Free)

1. Create two free Web Services on Render (one for auth-service, one for task-service)
2. Connect the GitHub repo, set root directory to `auth-service/` and `task-service/` respectively
3. Render auto-builds using the Dockerfiles
4. Create two free Render PostgreSQL instances
5. Set environment variables:
   - `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
   - `JWT_SECRET` (must be the same for both services)
   - `CORS_ALLOWED_ORIGINS` = your Vercel frontend URL

## Project Structure

```
Dev-Track/
├── docker-compose.yml
├── README.md
├── .gitignore
├── auth-service/          ← Spring Boot (port 8081)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/devtrack/auth/
│       ├── config/        SecurityConfig, CorsConfig
│       ├── controller/    AuthController
│       ├── dto/           AuthRequest, AuthResponse
│       ├── exception/     GlobalExceptionHandler
│       ├── model/         AppUser
│       ├── repository/    UserRepository (JdbcTemplate)
│       ├── security/      JwtUtil, JwtAuthenticationFilter
│       └── service/       AuthService
├── task-service/          ← Spring Boot (port 8080)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/devtrack/task/
│       ├── config/        SecurityConfig, CorsConfig
│       ├── controller/    SprintController, TaskController
│       ├── dto/           CreateTaskRequest, UpdateTaskStatusRequest, SprintProgressResponse, CreateSprintRequest
│       ├── exception/     GlobalExceptionHandler
│       ├── listener/      StatusChangeListener (Observer), TaskHistoryLogger
│       ├── model/         Sprint, Task (Builder), TaskHistory
│       ├── repository/    SprintRepository, TaskRepository (JOIN), TaskHistoryRepository
│       ├── security/      JwtUtil, JwtAuthenticationFilter
│       └── service/       SprintService, TaskService, progress/
│           └── progress/  SprintProgressStrategy, SimplePercentageStrategy, PriorityWeightedStrategy
├── frontend/              ← React + Vite
│   └── src/
│       ├── api/           client.js (fetch wrapper with JWT)
│       ├── components/    KanbanBoard, TaskCard, AddTaskForm, SprintSelector, SprintProgressBar, LoginForm, RegisterForm, CreateSprintForm
│       ├── context/       AuthContext
│       └── styles/        index.css
└── .github/workflows/     build.yml (CI)
```

## License

MIT
