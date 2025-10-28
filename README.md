# AI Interview

A full-stack Java Spring Boot application that provides interview session management and AI-powered question generation, answer analysis, feedback, and scoring. The project integrates with a PostgreSQL database and the Hugging Face Inference API (or a local mock) for AI features.

## Table of contents

- [Project overview](#project-overview)
- [Tech stack](#tech-stack)
- [Repository structure](#repository-structure)
- [Prerequisites](#prerequisites)
- [Configuration and environment variables](#configuration-and-environment-variables)
- [Database setup (PostgreSQL)](#database-setup-postgresql)
- [Running the application (dev)](#running-the-application-dev)
- [API endpoints (summary and examples)](#api-endpoints-summary-and-examples)
- [Using Swagger UI](#using-swagger-ui)
- [Postman / testing notes](#postman--testing-notes)
- [Hugging Face integration and mock mode](#hugging-face-integration-and-mock-mode)
- [Logging and troubleshooting](#logging-and-troubleshooting)
- [Development notes & recommended next steps](#development-notes--recommended-next-steps)
- [Contributing](#contributing)
- [License](#license)

## Project overview

This application helps create and manage interview sessions and questions. Key capabilities:

- Create, read, update, and delete interview sessions
- Persist interview questions and answers in a PostgreSQL database
- Generate interview questions automatically via Hugging Face Inference API
- Analyze answers, generate feedback, and produce scores using model-based analysis
- Swagger UI (OpenAPI) for interactive exploration

The application is built to run in `dev` profile by default and can be configured to use PostgreSQL or an in-memory database for quick testing.

## Tech stack

- Java 21
- Spring Boot 3.5.x (Spring MVC, Spring Data JPA, Spring Security)
- Hibernate ORM
- PostgreSQL (production / intended DB)
- H2 (in-memory, sometimes used for fast dev runs)
- Maven wrapper for builds
- REST APIs + OpenAPI (springdoc)

## Repository structure (important files/directories)
 # AI Interview

A modern, extensible Java Spring Boot application for managing interview sessions and using AI to generate questions, analyze answers, and provide feedback.

This README provides a concise developer-focused reference with a clear application structure, configuration, deployment, and troubleshooting guidance.

---

## Quick links

- Base API: `http://localhost:8080/api`

## Key features

- Interview session CRUD
- Persisted questions and answers (JPA)
- AI-powered question generation, answer analysis, feedback and scoring (Hugging Face or mock)
- JWT-based authentication and role management

## Tech stack

- Java 21
- Spring Boot 3.5.x (MVC, Data JPA, Security)
- Hibernate ORM
- PostgreSQL (recommended) / H2 for quick testing
- Maven (wrapper included)
- OpenAPI (springdoc)

---

## Application structure

Top-level layout (important files and directories):

```
ai-interview/
├── pom.xml                         # Maven build
├── README.md
├── .gitignore
├── src/
│   ├── main/
│   │   ├── java/com/ai_interview/
│   │   │   ├── AiInterviewApplication.java    # Main application
│   │   │   ├── annotation/                    # Custom annotations (CurrentUser, RateLimited)
│   │   │   ├── config/                        # Spring configuration classes
│   │   │   ├── controller/                    # REST controllers
│   │   │   ├── dto/                           # Request/response DTOs and mappers
│   │   │   ├── exception/                     # Custom exceptions and handlers
│   │   │   ├── model/                         # JPA entities (Question, InterviewSession, User)
│   │   │   ├── repository/                    # Spring Data JPA repositories
│   │   │   ├── security/                      # Security (JWT, filters)
│   │   │   └── service/                       # Business logic and HF client
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── db/V1_intial_schema.sql       # SQL schema to run on PostgreSQL
│   └── test/
├── logs/                               # Application logs
└── target/                              # Build output (ignored)
```

Notes:
- Controllers expose REST endpoints under `/api` context path.
- Services contain business logic and integrate with external APIs (Hugging Face).
- The schema in `db/V1_intial_schema.sql` contains views and triggers; Hibernate auto-DDL is disabled to avoid accidental destructive changes.

---

## Configuration

Primary config files: `src/main/resources/application.yml` and `application-dev.yml`.

Important properties to set (prefer environment variables for secrets):

- `spring.datasource.*` — JDBC URL, username, password for Postgres
- `app.jwt.secret` — JWT signing secret
- `app.huggingface.api-key` — Hugging Face inference API key (env: `HUGGINGFACE_API_KEY`)
- `app.huggingface.base-url` — model URL or inference root
- `app.huggingface.mock` — `true` to use canned questions instead of HF (dev convenience)

Example PowerShell environment overrides:

```powershell
$env:HUGGINGFACE_API_KEY = 'hf_...'
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://localhost:5432/ai_interview'
$env:SPRING_DATASOURCE_USERNAME = 'postgres'
$env:SPRING_DATASOURCE_PASSWORD = 'secret'
```

---

## Run (development)

Build:

```powershell
.\mvnw.cmd -DskipTests package
```

Run with Spring Boot plugin:

```powershell
.\mvnw.cmd spring-boot:run
```

Or run the jar:

```powershell
java -jar target\ai-interview-0.0.1-SNAPSHOT.jar
```

The server listens on port `8080` with context path `/api` by default.

---

## API overview (high level)

All endpoints are rooted at `/api`.

- Auth
  - `POST /auth/signup` — register
  - `POST /auth/login` — get JWT

- Interviews (authenticated)
  - `POST /interviews` — create session
  - `GET /interviews` — list user's sessions
  - `GET /interviews/{id}` — session detail
  - `PUT /interviews/{id}` — update
  - `DELETE /interviews/{id}` — delete
  - `GET /interviews/questions?specialization=...` — fetch saved questions

- AI features
  - `POST /interviews/generate` — generate + persist questions
  - `POST /interviews/analyze` — analyze an answer, return analysis/feedback/score

See Swagger UI (`/api/swagger-ui.html`) for full request/response models and to try requests.

---

## Database

The project targets PostgreSQL in non-transient environments. Apply the SQL in `src/main/resources/db/V1_intial_schema.sql` to provision the schema before pointing the app at the database.

For development and quick tests, H2 may be used but behavior can differ from Postgres (especially with views/triggers).

---

## Hugging Face integration

- The HF client is implemented in `service/impl/HuggingFaceServiceImpl`.
- The service supports two modes:
  1. Real HF inference using `app.huggingface.api-key` and `app.huggingface.base-url`.
  2. `mock` mode (`app.huggingface.mock=true`) that returns canned questions so you can test flows without network calls.

If you see 404 from HF, confirm the `base-url` points to a valid model and that the model supports inference.

---

## Troubleshooting & logs

- Log file: `logs/ai-interview.log` (path in `application.yml`).
- Common issues:
  - Database connection problems: verify JDBC URL and credentials, ensure schema applied.
  - HF errors: check the log for HTTP status and HF response body to determine cause.

---

## Developer notes

- Generated questions are persisted as `Question` entities; duplicate checks are not implemented yet.
- The project currently assigns `DifficultyLevel.MEDIUM` to generated questions; consider adding inference or a UI option.
- Recommended next tasks: deduplication, DTO responses (instead of returning JPA entities), and unit/integration tests.

---

## Contributing

1. Fork the repository
2. Create a branch per feature or fix
3. Run tests locally
4. Open a pull request with a clear description
