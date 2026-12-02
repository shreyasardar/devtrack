
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  FolderKanban,
  GitBranch,
  Plus,
  RefreshCw,
  X,
} from "lucide-react";
import {
  getProjects,
  createProject,
} from "../services/project";
import type { Project } from "../services/project";
import { getCurrentUser } from "../services/auth";

function Projects() {
  const navigate = useNavigate();
  const [projects, setProjects] = useState<Project[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [showForm, setShowForm] = useState(false);
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [creating, setCreating] = useState(false);

  const user = getCurrentUser();
  const canCreate =
    user?.role === "ADMIN" || user?.role === "MANAGER";

  const fetchProjects = async () => {
    try {
      setError("");
      setLoading(true);
      const data = await getProjects();
      setProjects(data);
    } catch (err) {
      console.error("Failed to fetch projects:", err);
      setError("Unable to load projects. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchProjects();
  }, []);

  const handleCreateProject = async (
    event: React.FormEvent<HTMLFormElement>
  ) => {
    event.preventDefault();

    if (!name.trim()) {
      setError("Project name is required.");
      return;
    }

    try {
      setCreating(true);
      setError("");

      await createProject({
        name: name.trim(),
        description: description.trim(),
      });

      setName("");
      setDescription("");
      setShowForm(false);

      await fetchProjects();
    } catch (err) {
      console.error("Failed to create project:", err);
      setError("Unable to create project. Please check your permissions and try again.");
    } finally {
      setCreating(false);
    }
  };

  return (
    <div className="dashboard">
      <div className="welcome-section">
        <div>
          <h1>Projects</h1>
          <p>Manage your projects and track their progress.</p>
        </div>

        <div style={{ display: "flex", gap: "10px" }}>
          <button className="create-button" onClick={fetchProjects}>
            <RefreshCw size={16} />
            Refresh
          </button>

          {canCreate && (
            <button
              className="create-button"
              onClick={() => setShowForm(!showForm)}
            >
              <Plus size={16} />
              New Project
            </button>
          )}
        </div>
      </div>

      {showForm && (
        <div className="panel" style={{ marginBottom: "24px" }}>
          <div className="panel-header">
            <h3>Create New Project</h3>
            <button
              className="icon-button"
              onClick={() => setShowForm(false)}
              type="button"
            >
              <X size={18} />
            </button>
          </div>

          <form onSubmit={handleCreateProject}>
            <div style={{ marginBottom: "16px" }}>
              <label>Project Name</label>
              <input
                type="text"
                placeholder="Enter project name"
                value={name}
                onChange={(e) => setName(e.target.value)}
                required
              />
            </div>

            <div style={{ marginBottom: "16px" }}>
              <label>Description</label>
              <textarea
                placeholder="Describe your project"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                rows={3}
              />
            </div>

            <button
              className="create-button"
              type="submit"
              disabled={creating}
            >
              <Plus size={16} />
              {creating ? "Creating..." : "Create Project"}
            </button>
          </form>
        </div>
      )}

      {error && <p style={{ color: "#ff6b6b" }}>{error}</p>}

      <div className="panel">
        <div className="panel-header">
          <div>
            <h3>All Projects</h3>
            <p>{projects.length} projects in your workspace</p>
          </div>

          <FolderKanban size={22} color="#a995ff" />
        </div>

        {loading ? (
          <p>Loading projects...</p>
        ) : projects.length === 0 ? (
          <p>No projects found.</p>
        ) : (
          <div className="project-list">
            {projects.map((project) => (
              <div
  className="project-item clickable-project"
  key={project.id}
  onClick={() => navigate(`/projects/${project.id}`)}
>
                <div className="project-symbol purple">
                  {project.name.charAt(0).toUpperCase()}
                </div>

                <div className="project-details">
                  <h4>{project.name}</h4>
                  <p>{project.description || "No description"}</p>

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

                <div className="project-progress">
                  <strong>#{project.id}</strong>
                  <span>Project ID</span>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

export default Projects;
