import "./Projects.css";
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

  // Fetch projects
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

  // Create project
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
      setError(
        "Unable to create project. Please check your permissions and try again."
      );
    } finally {
      setCreating(false);
    }
  };

  // Open project details
  const openProject = (projectId: number) => {
    navigate(`/projects/${projectId}`);
  };

  return (
    <div className="dashboard projects-page">

      {/* Page heading */}
      <div className="welcome-section projects-welcome">
        <div>
          <h1>Projects</h1>
          <p>Manage your projects and track their progress.</p>
        </div>

        {/* Page actions */}
        <div className="projects-actions">
          <button
            type="button"
            className="create-button"
            onClick={fetchProjects}
            disabled={loading}
          >
            <RefreshCw size={16} />
            Refresh
          </button>

          {canCreate && (
            <button
              type="button"
              className="create-button"
              onClick={() => setShowForm(!showForm)}
            >
              {showForm ? <X size={16} /> : <Plus size={16} />}
              {showForm ? "Close" : "New Project"}
            </button>
          )}
        </div>
      </div>

      {/* Create project form */}
      {showForm && (
        <div className="panel projects-form-panel">
          <div className="panel-header">
            <h3>Create New Project</h3>

            <button
              className="icon-button"
              onClick={() => setShowForm(false)}
              type="button"
              aria-label="Close project form"
            >
              <X size={18} />
            </button>
          </div>

          <form onSubmit={handleCreateProject}>
            <div className="projects-form-field">
              <label htmlFor="project-name">Project Name</label>

              <input
                id="project-name"
                type="text"
                placeholder="Enter project name"
                value={name}
                onChange={(e) => setName(e.target.value)}
                maxLength={150}
                required
              />
            </div>

            <div className="projects-form-field">
              <label htmlFor="project-description">Description</label>

              <textarea
                id="project-description"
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

      {/* Error message */}
      {error && (
        <p className="projects-error">
          {error}
        </p>
      )}

      {/* All projects */}
      <div className="panel projects-list-panel">
        <div className="panel-header">
          <div>
            <h3>All Projects</h3>
            <p>
              {projects.length} projects in your workspace
            </p>
          </div>

          <FolderKanban size={22} color="#a995ff" />
        </div>

        {loading ? (
          <div className="projects-state">
            <p>Loading projects...</p>
          </div>
        ) : error ? (
          <div className="projects-state">
            <p>Unable to display projects.</p>
          </div>
        ) : projects.length === 0 ? (
          <div className="projects-state">
            <FolderKanban size={30} />
            <h4>No projects found</h4>
            <p>Create your first project to get started.</p>
          </div>
        ) : (
          <div className="project-list projects-list">

            {projects.map((project) => (
              <div
                className="project-item clickable-project"
                key={project.id}
                role="button"
                tabIndex={0}
                aria-label={`Open project ${project.name}`}
                onClick={() => openProject(project.id)}
                onKeyDown={(event) => {
                  if (event.key === "Enter" || event.key === " ") {
                    event.preventDefault();
                    openProject(project.id);
                  }
                }}
              >
                <div className="project-symbol purple">
                  {project.name.charAt(0).toUpperCase()}
                </div>

                <div className="project-details">
                  <h4>{project.name}</h4>

                  <p>
                    {project.description || "No description"}
                  </p>

                  {project.githubUrl && (
                    <a
                      href={project.githubUrl}
                      target="_blank"
                      rel="noreferrer"
                      className="project-link"
                      onClick={(event) => event.stopPropagation()}
                      onKeyDown={(event) => event.stopPropagation()}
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
