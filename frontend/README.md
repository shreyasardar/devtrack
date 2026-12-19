# DevTrack – Frontend

A modern, responsive project management and issue tracking interface built with React and TypeScript. The frontend communicates with a Spring Boot REST API to provide project management, issue tracking, authentication and collaboration features.

## 🚀 Live Demo

**Frontend:** https://devtrack-bv1.pages.dev

**Backend API:** https://devtrack-api-38yz.onrender.com

**Backend Health Check:** https://devtrack-api-38yz.onrender.com/api/health

## ✨ Features

- **Authentication:** Login and user registration with JWT-based authentication.
- **Dashboard:** View and navigate projects in your workspace.
- **Project Management:** Create, view and manage projects.
- **Issue Tracking:** Create, edit, assign and manage issues with status and priority.
- **Labels:** Organize issues using customizable labels.
- **Comments:** Collaborate through issue-level discussions.
- **Notifications:** View relevant project and issue updates.
- **GitHub Integration:** Access connected repository information and commit activity.
- **Responsive UI:** Mobile-friendly interface with responsive navigation.

## 🛠️ Tech Stack

| Category | Technologies |
|---|---|
| Framework | React |
| Language | TypeScript |
| Build Tool | Vite |
| Styling | CSS |
| API Communication | REST API |
| Authentication | JWT |
| Code Quality | Oxlint |
| Deployment | Cloudflare Pages |
| Version Control | Git, GitHub |

## 📸 Screenshots

### Dashboard

![DevTrack Dashboard](public/screenshots/dashboard.png)

### Projects

![DevTrack Projects](public/screenshots/projects.png)

### Project Details

![DevTrack Project Details](public/screenshots/project-details.png)

### Mobile View

![DevTrack Mobile View](public/screenshots/mobile.png)

## 🏗️ Project Structure

```text
frontend/
├── public/
│   └── screenshots/
│       ├── dashboard.png
│       ├── projects.png
│       ├── project-details.png
│       └── mobile.png
├── src/
│   ├── components/
│   ├── pages/
│   ├── services/
│   └── ...
├── package.json
├── package-lock.json
├── vite.config.ts
└── index.html
```

*The structure above is illustrative; your actual source folders may contain additional files.*

## ⚙️ Getting Started

### Prerequisites

- Node.js
- npm
- Git

### Clone the Repository

```bash
git clone https://github.com/shreyasardar/devtrack.git
cd devtrack/frontend
```

### Install Dependencies

```bash
npm install
```

### Configure Environment Variables

Configure the backend API base URL using the environment variable expected by your frontend API service.

For example, if your application uses `VITE_API_URL`, create a `.env` file:

```env
VITE_API_URL=https://devtrack-api-38yz.onrender.com
```

Use the actual variable name defined in your source code if it differs.

### Run Development Server

```bash
npm run dev
```

Open the local development URL displayed in your terminal.

### Build for Production

```bash
npm run build
```

Vite generates the production build in the `dist/` directory.

## 🌐 Deployment

The frontend is deployed using Cloudflare Pages.

Production URL:

https://devtrack-bv1.pages.dev

The frontend communicates with the Spring Boot backend hosted on Render, which uses PostgreSQL hosted on Neon for production persistence.

## 🔗 Related Repository

[DevTrack – Full-Stack Project & Issue Tracking Platform](https://github.com/shreyasardar/devtrack)

## 👩‍💻 Author

**Shreya Sardar**

B.Tech – Artificial Intelligence and Data Science

[GitHub Profile](https://github.com/shreyasardar)

---

*DevTrack – Organize projects. Track issues. Collaborate better.*