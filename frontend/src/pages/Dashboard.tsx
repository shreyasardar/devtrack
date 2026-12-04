import "./Dashboard.css";
import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { FolderKanban, GitBranch, ArrowUpRight } from "lucide-react";

import { getProjects } from "../services/project";
import type { Project } from "../services/project";

function Dashboard() {
  const [projects, setProjects] = useState<Project[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchProjects = async () => {
      try {
        const data = await getProjects();
        setProjects(data);
      } catch (err) {
        console.error("Failed to fetch projects:", err);
        setError("Unable to load projects. Please try again.");
      } finally {
        setLoading(false);
      }
    };

    fetchProjects();
  }, []);

  return (
    <div className="dashboard">
      {/* Welcome section */}
      <div className="welcome-section dashboard-welcome">
        <div>
          <h1>Welcome back 👋</h1>
          <p>Here's what's happening with your workspace today.</p>
        </div>
      </div>

      {/* Projects section */}
      <section className="panel projects-panel dashboard-projects">
        <div className="panel-header">
          <div>
            <h3>Your Projects</h3>
            <p>Projects from your DevTrack workspace</p>
          </div>

          <span className="dashboard-project-count">
            {projects.length} {projects.length === 1 ? "Project" : "Projects"}
          </span>
        </div>

        {loading ? (
          <div className="dashboard-state">
            <p>Loading projects...</p>
          </div>
        ) : error ? (
          <div className="dashboard-state dashboard-error">
            <p>{error}</p>
          </div>
        ) : projects.length === 0 ? (
          <div className="dashboard-state">
            <FolderKanban size={30} />
            <h4>No projects yet</h4>
            <p>Create your first project to get started.</p>
          </div>
        ) : (
          <div className="project-list dashboard-project-list">
            {projects.map((project) => (
              <div className="project-item dashboard-project-item" key={project.id}>
                <div className="project-symbol purple">
                  {project.name.charAt(0).toUpperCase()}
                </div>

                <div className="project-details">
                  <h4>{project.name}</h4>
                  <p>
                    {project.description || "No description available"}
                  </p>

                  {project.githubUrl && (
                    <a
                      href={project.githubUrl}
                      target="_blank"
                      rel="noreferrer"
                      className="project-link"
                    >
                      <GitBranch size={13} />
                      View GitHub repository
                    </a>
                  )}
                </div>

                <div className="project-progress dashboard-project-id">
                  <strong>#{project.id}</strong>
                  <span>Project ID</span>
                </div>

                <Link
                  to={`/projects/${project.id}`}
                  className="dashboard-project-link"
                  aria-label={`View ${project.name}`}
                >
                  <ArrowUpRight size={18} />
                </Link>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}

export default Dashboard;
