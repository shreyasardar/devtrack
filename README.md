# DevTrack – Full-Stack Project & Issue Tracking Platform

A full-stack project and issue tracking platform built with Spring Boot, React, TypeScript and PostgreSQL. DevTrack helps teams manage projects, track issues, collaborate through comments, monitor activity and integrate GitHub repository updates.

## 🚀 Live Demo

- **Frontend:** [DevTrack](https://devtrack-bv1.pages.dev)
- **Backend:** [DevTrack API](https://devtrack-api-38yz.onrender.com)
- **Database:** PostgreSQL hosted on Neon

## ✨ Features

- **Authentication & Authorization:** Secure authentication using Spring Security and JWT.
- **Project Management:** Create, update, view and manage projects.
- **Issue Tracking:** Create and manage issues with status, priority and assignment tracking.
- **Comments:** Collaborate through comments on issues.
- **Labels:** Categorize and organize issues using labels.
- **Activity Logs:** Track important actions and changes across projects.
- **Notifications:** Keep track of relevant project and issue updates.
- **GitHub Integration:** Connect repositories, synchronize commits and process GitHub webhook events.

## 🛠️ Tech Stack

| Category | Technologies |
|---|---|
| Languages | Java 21, TypeScript |
| Backend | Spring Boot |
| Security | Spring Security, JWT |
| Frontend | React, TypeScript |
| Database | SQLite (local), PostgreSQL (production) |
| ORM | Spring Data JPA, Hibernate |
| Build Tool | Maven |
| Containerization | Docker, Docker Compose |
| CI/CD | GitHub Actions |
| Cloud Deployment | Render, Cloudflare Pages |
| Container Orchestration | Kubernetes (kind) |
| Version Control | Git, GitHub |

## 🏗️ Architecture

The backend follows a layered architecture:

- **Controller Layer:** Handles HTTP requests and API responses.
- **Service Layer:** Contains application business logic.
- **Repository Layer:** Manages database operations using Spring Data JPA.
- **Entity Layer:** Represents database entities.
- **Security Layer:** Handles authentication and authorization.

The backend exposes 38 REST API handler mappings across its controllers.

## 🐳 Docker

DevTrack uses a multi-stage Dockerfile to build and package the Spring Boot application.

Build the Docker image:

```bash
docker build -t devtrack:latest .
```

Run the container:

```bash
docker run -p 8080:8080 devtrack:latest
```

Configure the required database connection and application environment variables before running the container.

## ⚙️ CI/CD Pipeline

GitHub Actions automates the continuous integration process.

The pipeline:

1. Checks out the source code.
2. Sets up Java 21.
3. Runs Maven tests and verification.
4. Builds the Docker image.

Render is configured for automatic deployment following successful CI checks.

## ☁️ Cloud Deployment

The application uses the following deployment setup:

- **Frontend:** Deployed on Cloudflare Pages.
- **Backend:** Spring Boot application deployed on Render.
- **Database:** PostgreSQL hosted on Neon.
- **Configuration:** Production settings managed through environment-based configuration.
- **Secrets:** Database credentials and application secrets supplied through environment variables.

## ☸️ Kubernetes Deployment

DevTrack has also been deployed locally using Kubernetes with kind.

The Kubernetes setup includes:

- A local Kubernetes cluster created using kind.
- PostgreSQL deployed inside the cluster.
- Persistent storage using a PersistentVolumeClaim.
- Spring Boot backend deployed using a Kubernetes Deployment.
- Kubernetes Service for backend access.
- Two backend replicas for horizontal scaling.
- Kubernetes Secrets for sensitive configuration.
- Readiness and liveness probes for application health checks.

### Kubernetes Features Demonstrated

**Horizontal Scaling**

Configured the backend Deployment to run two replicas:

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

Access the application locally:

```text
http://localhost:8080/


## 📸 Screenshots

### Dashboard
![DevTrack Dashboard](frontend/public/screenshots/dashboard.png)
```

## 🧪 Testing & Code Quality

- Automated testing using JUnit and Mockito.
- Code coverage measurement using JaCoCo.
- **163 automated tests passed** in the latest verification run.
- **89% line coverage**, **88% instruction coverage** and **75% branch coverage** in the latest JaCoCo report.

Run tests and verification:

**Windows:**

```powershell
.\mvnw.cmd clean verify
```

**Linux/macOS:**

```bash
./mvnw clean verify
```

Generate and view the JaCoCo report:

```text
target/site/jacoco/index.html
```

## 🚀 Getting Started

### Prerequisites

- Java 21
- Git
- Maven (or the included Maven Wrapper)
- Docker (optional, for containerization)

### Clone the Repository

```bash
git clone https://github.com/shreyasardar/devtrack.git
cd devtrack
```

### Run the Backend

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

The backend starts at:

```text
http://localhost:8080
```

Make sure the required database and environment variables are configured before starting the application.

### Run Tests

**Windows:**

```powershell
.\mvnw.cmd clean verify
```

**Linux/macOS:**

```bash
./mvnw clean verify

```

### Mobile Application
- React Native
- Expo
- TypeScript
- Expo SecureStore
- Expo SQLite


### Mobile Application Features
- JWT-based user authentication
- Project listing and navigation
- Issue tracking and filtering by status and priority
- Issue details and comments
- Secure token storage
- SQLite database setup for local data storage

## 🔗 GitHub Integration

DevTrack integrates with GitHub to:

- Connect GitHub repositories with projects.
- Synchronize repository commits.
- Receive webhook events.
- Verify webhook signatures using HMAC-SHA256.
- Track repository activity within the application.

## 🔮 Future Improvements

- Publish Docker images to GitHub Container Registry (GHCR).
- Implement cloud-based Kubernetes deployment.
- Improve analytics and project dashboards.
- Enhance team collaboration features.

## 👩‍💻 Author

**Shreya Sardar**

B.Tech – Artificial Intelligence and Data Science

[GitHub Profile](https://github.com/shreyasardar)

---

*DevTrack – Organize projects. Track issues. Collaborate better.*