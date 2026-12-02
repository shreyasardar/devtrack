
import { useEffect, useState } from "react";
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
      <div className="welcome-section">
        <div>
          <h1>Welcome back 👋</h1>
          <p>Here's what's happening with your workspace today.</p>
        </div>
      </div>

      <section className="panel projects-panel">
        <div className="panel-header">
          <div>
            <h3>Your Projects</h3>
            <p>Projects from your DevTrack workspace</p>
          </div>
        </div>

        {loading ? (
          <p>Loading projects...</p>
        ) : error ? (
          <p>{error}</p>
        ) : projects.length === 0 ? (
          <p>No projects found.</p>
        ) : (
          <div className="project-list">
            {projects.map((project) => (
              <div className="project-item" key={project.id}>
                <div className="project-symbol purple">
                  {project.name.charAt(0).toUpperCase()}
                </div>

                <div className="project-details">
                  <h4>{project.name}</h4>
                  <p>{project.description || "No description available"}</p>

                  {project.githubUrl && (
                    <a
                      href={project.githubUrl}
                      target="_blank"
                      rel="noreferrer"
                      className="project-link"
                    >
                      View GitHub repository
                    </a>
                  )}
                </div>

                <div className="project-progress">
                  <strong>#{project.id}</strong>
                  <span>Project ID</span>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}

export default Dashboard;
