# DevTrack – Project & Issue Tracking Platform

DevTrack is a full-stack project and issue tracking platform designed to help teams organize projects, manage tasks, track bugs, and collaborate efficiently. It integrates with GitHub to synchronize repository activity and track commits.

## Features

- **Authentication & Authorization:** Secure user authentication using Spring Security and JWT.
- **Project Management:** Create, update, view, and manage projects.
- **Issue Tracking:** Create and manage issues with status and priority tracking.
- **Comments:** Collaborate through comments on issues.
- **Labels:** Categorize and organize issues using labels.
- **Activity Logs:** Track important actions and changes across projects.
- **Notifications:** Keep track of relevant project and issue updates.
- **GitHub Integration:** Connect repositories, synchronize commits, and process GitHub webhook events.

## Tech Stack

| Category | Technologies |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot |
| Security | Spring Security, JWT |
| Database | SQLite |
| ORM | Spring Data JPA, Hibernate |
| Build Tool | Maven |
| Version Control | Git, GitHub |

## Architecture

The application follows a layered backend architecture:

- **Controller Layer:** Handles HTTP requests and API responses.
- **Service Layer:** Contains application business logic.
- **Repository Layer:** Manages database operations using Spring Data JPA.
- **Entity Layer:** Represents database entities.
- **Security Layer:** Handles authentication and authorization.

## Testing & Code Quality

- Unit and integration testing using JUnit and Mockito.
- Code coverage measurement using JaCoCo.
- Approximately **89.4% line coverage** in the latest reported coverage run.

## Getting Started

### Prerequisites

- Java 21
- Git
- Maven (or the included Maven Wrapper)

### Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd devtrack
```

### Run the application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On Linux/macOS:

```bash
./mvnw spring-boot:run
```

The backend starts at:

```text
http://localhost:8080
```

### Run tests

Windows:

```powershell
.\mvnw.cmd test
```

Linux/macOS:

```bash
./mvnw test
```

### Generate code coverage report

```bash
./mvnw clean verify
```

The JaCoCo HTML report is generated under:

```text
target/site/jacoco/index.html
```

## GitHub Integration

DevTrack integrates with GitHub to:

- Connect GitHub repositories with projects.
- Synchronize repository commits.
- Receive webhook events.
- Track repository activity within the application.

## Future Improvements

- Cloud deployment and production hosting.
- Improved analytics and project dashboards.
- Enhanced team collaboration features.

## Author

**Shreya Sardar**

B.Tech – Artificial Intelligence and Data Science

GitHub: [Your GitHub Profile](https://github.com/)

---

*DevTrack – Organize projects. Track issues. Collaborate better.*
