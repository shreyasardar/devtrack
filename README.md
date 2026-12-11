# DevTrack – Full-Stack Project & Issue Tracking Platform

DevTrack is a full-stack project and issue tracking platform designed to help teams organize projects, manage tasks, track bugs, and collaborate efficiently. It integrates with GitHub to synchronize repository activity and track commits.

## Features

- **Authentication & Authorization:** Secure authentication using Spring Security and JWT.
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
| Database | SQLite (local), PostgreSQL (production) |
| ORM | Spring Data JPA, Hibernate |
| Build Tool | Maven |
| Containerization | Docker |
| CI/CD | GitHub Actions |
| Cloud Deployment | Render |
| Container Orchestration | Kubernetes (kind) |
| Version Control | Git, GitHub |

## Architecture

The application follows a layered backend architecture:

- **Controller Layer:** Handles HTTP requests and API responses.
- **Service Layer:** Contains application business logic.
- **Repository Layer:** Manages database operations using Spring Data JPA.
- **Entity Layer:** Represents database entities.
- **Security Layer:** Handles authentication and authorization.

## Docker

DevTrack uses a multi-stage Dockerfile to build and package the Spring Boot application.

Build the Docker image:

```bash
docker build -t devtrack:latest .
```

Run the container:

```bash
docker run -p 8080:8080 devtrack:latest
```

## CI/CD Pipeline

GitHub Actions automates the continuous integration process.

The pipeline:

1. Checks out the source code.
2. Sets up Java 21.
3. Runs Maven tests and verification.
4. Builds the Docker image.

Render is configured to deploy automatically after CI checks pass.

## Cloud Deployment

The backend is deployed on Render.

- Production database: PostgreSQL.
- Production configuration: `application-prod.properties`.
- Environment-based configuration for database credentials and application secrets.
- Automatic deployment after successful CI checks.

## Kubernetes Deployment

DevTrack has also been deployed locally using Kubernetes with kind.

The Kubernetes setup includes:

- A local Kubernetes cluster created using kind.
- PostgreSQL deployed inside the cluster.
- Persistent storage using a PersistentVolumeClaim.
- Spring Boot backend deployed using a Kubernetes Deployment.
- Kubernetes Service for backend access.
- Two backend replicas for horizontal scaling.

### Kubernetes Features Demonstrated

**Horizontal Scaling**

Scaled the backend Deployment from one to two replicas:

```bash
kubectl scale deployment devtrack-backend --replicas=2
```

**Self-Healing**

Deleted a backend Pod manually and verified that Kubernetes automatically created a replacement Pod to maintain the desired replica count.

**Useful Kubernetes Commands**

```bash
kubectl get nodes
kubectl get pods
kubectl get deployments
kubectl get services
kubectl get pvc
kubectl get all
```

### Access the Local Kubernetes Deployment

Forward the backend Service port:

```bash
kubectl port-forward service/devtrack-backend-service 8080:8080
```

Open:

```text
http://localhost:8080/
```

## Testing & Code Quality

- Unit and integration testing using JUnit and Mockito.
- Code coverage measurement using JaCoCo.
- Approximately **89.4% line coverage** in the latest reported coverage run.

Run tests:

```bash
./mvnw clean verify
```

Generate the JaCoCo report:

```text
target/site/jacoco/index.html
```

## Getting Started

### Prerequisites

- Java 21
- Git
- Maven (or the included Maven Wrapper)
- Docker (optional, for containerization)

### Clone the Repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd devtrack-api
```

### Run the Application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

The backend starts at:

```text
http://localhost:8080
```

### Run Tests

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux/macOS:

```bash
./mvnw clean verify
```

## GitHub Integration

DevTrack integrates with GitHub to:

- Connect GitHub repositories with projects.
- Synchronize repository commits.
- Receive webhook events.
- Track repository activity within the application.

## Future Improvements

- Publish Docker images to GitHub Container Registry (GHCR).
- Implement cloud-based Kubernetes deployment.
- Improve analytics and project dashboards.
- Enhance team collaboration features.

## Author

**Shreya Sardar**

B.Tech – Artificial Intelligence and Data Science

GitHub: [Your GitHub Profile](https://github.com/)

---

*DevTrack – Organize projects. Track issues. Collaborate better.*
