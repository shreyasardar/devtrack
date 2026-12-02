
import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import {
  ArrowLeft,
  FolderKanban,
  GitBranch,
  AlertCircle,
  Plus,
  X,
  Pencil,
  Save,
  Trash2,
} from "lucide-react";

import { getProject } from "../services/project";
import type { Project } from "../services/project";

import {
  getProjectIssues,
  createIssue,
  updateIssueStatus,
  updateIssue,
  deleteIssue,
} from "../services/issue";
import type { Issue } from "../services/issue";

import { getCurrentUser } from "../services/auth";
import IssueComments from "../components/IssueComments";

type IssueStatus = "OPEN" | "IN_PROGRESS" | "DONE";
type IssuePriority = "LOW" | "MEDIUM" | "HIGH" | "CRITICAL";

function ProjectDetails() {
  const { projectId } = useParams<{ projectId: string }>();

  const user = getCurrentUser();
  const canDelete =
    user?.role === "ADMIN" || user?.role === "MANAGER";

  const [project, setProject] = useState<Project | null>(null);
  const [issues, setIssues] = useState<Issue[]>([]);

  const [loading, setLoading] = useState(true);
  const [issuesLoading, setIssuesLoading] = useState(true);

  const [error, setError] = useState("");
  const [issuesError, setIssuesError] = useState("");

  // Create issue state
  const [showForm, setShowForm] = useState(false);
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [priority, setPriority] = useState<IssuePriority>("MEDIUM");
  const [creating, setCreating] = useState(false);
  const [createError, setCreateError] = useState("");

  // Edit issue state
  const [editingIssueId, setEditingIssueId] = useState<number | null>(null);
  const [editTitle, setEditTitle] = useState("");
  const [editDescription, setEditDescription] = useState("");
  const [editPriority, setEditPriority] = useState<IssuePriority>("MEDIUM");
  const [savingEdit, setSavingEdit] = useState(false);
  const [editError, setEditError] = useState("");

  // Status and deletion state
  const [updatingIssueId, setUpdatingIssueId] = useState<number | null>(null);
  const [deletingIssueId, setDeletingIssueId] = useState<number | null>(null);

  // Fetch issues
  const fetchIssues = async () => {
    if (!projectId) return;

    try {
      setIssuesError("");
      setIssuesLoading(true);

      const data = await getProjectIssues(Number(projectId));
      setIssues(data);
    } catch (err) {
      console.error("Failed to fetch issues:", err);
      setIssuesError("Unable to load project issues.");
    } finally {
      setIssuesLoading(false);
    }
  };

  // Fetch project details
  useEffect(() => {
    const fetchProject = async () => {
      try {
        if (!projectId) {
          setError("Invalid project ID.");
          return;
        }

        const data = await getProject(Number(projectId));
        setProject(data);
      } catch (err) {
        console.error("Failed to fetch project:", err);
        setError("Unable to load project details.");
      } finally {
        setLoading(false);
      }
    };

    fetchProject();
  }, [projectId]);

  // Fetch issues when project changes
  useEffect(() => {
    fetchIssues();
  }, [projectId]);

  // Create issue
  const handleCreateIssue = async (
    event: React.FormEvent<HTMLFormElement>
  ) => {
    event.preventDefault();

    if (!projectId || !title.trim()) {
      setCreateError("Issue title is required.");
      return;
    }

    try {
      setCreating(true);
      setCreateError("");

      await createIssue(Number(projectId), {
        title: title.trim(),
        description: description.trim(),
        priority,
      });

      setTitle("");
      setDescription("");
      setPriority("MEDIUM");
      setShowForm(false);

      await fetchIssues();
    } catch (err) {
      console.error("Failed to create issue:", err);
      setCreateError("Unable to create issue. Please try again.");
    } finally {
      setCreating(false);
    }
  };

  // Update issue status
  const handleStatusChange = async (
    issueId: number,
    newStatus: IssueStatus
  ) => {
    if (!projectId) return;

    try {
      setUpdatingIssueId(issueId);
      setIssuesError("");

      await updateIssueStatus(Number(projectId), issueId, newStatus);
      await fetchIssues();
    } catch (err) {
      console.error("Failed to update issue status:", err);
      setIssuesError("Unable to update issue status.");
    } finally {
      setUpdatingIssueId(null);
    }
  };

  // Open edit form
  const startEditing = (issue: Issue) => {
    setEditingIssueId(issue.id);
    setEditTitle(issue.title);
    setEditDescription(issue.description || "");
    setEditPriority(issue.priority);
    setEditError("");
  };

  // Save edited issue
  const handleUpdateIssue = async (
    event: React.FormEvent<HTMLFormElement>
  ) => {
    event.preventDefault();

    if (!projectId || editingIssueId === null || !editTitle.trim()) {
      setEditError("Issue title is required.");
      return;
    }

    try {
      setSavingEdit(true);
      setEditError("");

      await updateIssue(Number(projectId), editingIssueId, {
        title: editTitle.trim(),
        description: editDescription.trim(),
        priority: editPriority,
      });

      setEditingIssueId(null);
      await fetchIssues();
    } catch (err) {
      console.error("Failed to update issue:", err);
      setEditError("Unable to save changes. Please try again.");
    } finally {
      setSavingEdit(false);
    }
  };

  // Delete issue
  const handleDeleteIssue = async (issueId: number) => {
    if (!projectId) return;

    const confirmed = window.confirm(
      "Are you sure you want to delete this issue? This action cannot be undone."
    );

    if (!confirmed) return;

    try {
      setDeletingIssueId(issueId);
      setIssuesError("");

      await deleteIssue(Number(projectId), issueId);

      if (editingIssueId === issueId) {
        setEditingIssueId(null);
      }

      await fetchIssues();
    } catch (err) {
      console.error("Failed to delete issue:", err);
      setIssuesError(
        "Unable to delete issue. Please check your permissions or whether related records prevent deletion."
      );
    } finally {
      setDeletingIssueId(null);
    }
  };

  const getStatusClass = (status: string) => {
    switch (status) {
      case "OPEN":
        return "status-open";
      case "IN_PROGRESS":
        return "status-progress";
      case "DONE":
        return "status-done";
      default:
        return "";
    }
  };

  const getPriorityClass = (value: string) =>
    `priority-${value.toLowerCase()}`;

  if (loading) {
    return (
      <div className="dashboard">
        <p>Loading project...</p>
      </div>
    );
  }

  if (error || !project) {
    return (
      <div className="dashboard">
        <p>{error || "Project not found."}</p>
        <Link to="/projects">Back to Projects</Link>
      </div>
    );
  }

  return (
    <div className="dashboard">
      {/* Back navigation */}
      <Link
        to="/projects"
        style={{
          display: "inline-flex",
          alignItems: "center",
          gap: "8px",
          color: "#a995ff",
          textDecoration: "none",
          marginBottom: "24px",
        }}
      >
        <ArrowLeft size={16} />
        Back to Projects
      </Link>

      {/* Project heading */}
      <div className="welcome-section">
        <div>
          <h1>{project.name}</h1>
          <p>
            {project.description || "No project description available."}
          </p>
        </div>

        <FolderKanban size={32} color="#a995ff" />
      </div>

      {/* Project information */}
      <div className="panel">
        <div className="panel-header">
          <h3>Project Information</h3>
        </div>

        <p><strong>Project ID:</strong> #{project.id}</p>
        <p><strong>Name:</strong> {project.name}</p>
        <p>
          <strong>Description:</strong>{" "}
          {project.description || "Not provided"}
        </p>
        <p>
          <strong>Created:</strong>{" "}
          {project.createdAt
            ? new Date(project.createdAt).toLocaleDateString()
            : "Not available"}
        </p>

        {project.githubUrl && (
          <a
            href={project.githubUrl}
            target="_blank"
            rel="noreferrer"
            className="project-link"
          >
            <GitBranch size={15} />
            View GitHub repository
          </a>
        )}
      </div>

      {/* Issues section */}
      <div className="panel" style={{ marginTop: "24px" }}>
        <div className="panel-header">
          <div>
            <h3>Project Issues</h3>
            <p>{issues.length} issues in this project</p>
          </div>

          <button
            className="create-button"
            onClick={() => {
              setShowForm(!showForm);
              setCreateError("");
            }}
          >
            {showForm ? <X size={16} /> : <Plus size={16} />}
            {showForm ? "Close" : "Create Issue"}
          </button>
        </div>

        {/* Create issue form */}
        {showForm && (
          <form onSubmit={handleCreateIssue} style={{ marginBottom: "24px" }}>
            <div style={{ marginBottom: "16px" }}>
              <label>Issue Title</label>
              <input
                type="text"
                placeholder="Enter issue title"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                maxLength={200}
                required
              />
            </div>

            <div style={{ marginBottom: "16px" }}>
              <label>Description</label>
              <textarea
                placeholder="Describe the issue"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                maxLength={2000}
                rows={3}
              />
            </div>

            <div style={{ marginBottom: "16px" }}>
              <label>Priority</label>
              <select
                value={priority}
                onChange={(e) =>
                  setPriority(e.target.value as IssuePriority)
                }
              >
                <option value="LOW">Low</option>
                <option value="MEDIUM">Medium</option>
                <option value="HIGH">High</option>
                <option value="CRITICAL">Critical</option>
              </select>
            </div>

            {createError && (
              <p style={{ color: "#ff6b6b" }}>{createError}</p>
            )}

            <button
              className="create-button"
              type="submit"
              disabled={creating}
            >
              <Plus size={16} />
              {creating ? "Creating..." : "Submit Issue"}
            </button>
          </form>
        )}

        {/* Issue list */}
        {issuesLoading ? (
          <p>Loading issues...</p>
        ) : issuesError ? (
          <p style={{ color: "#ff6b6b" }}>{issuesError}</p>
        ) : issues.length === 0 ? (
          <p>No issues found for this project.</p>
        ) : (
          <div className="project-list">
            {issues.map((issue) => (
              <div className="project-item" key={issue.id}>
                <div className="project-symbol purple">
                  <AlertCircle size={20} />
                </div>

                <div className="project-details">
                  <h4>#{issue.id} {issue.title}</h4>
                  <p>{issue.description || "No description"}</p>
                  <p>Assignee: {issue.assigneeName || "Unassigned"}</p>

                  {/* Edit and Delete buttons */}
                  <div
                    style={{
                      display: "flex",
                      gap: "8px",
                      flexWrap: "wrap",
                      marginTop: "10px",
                    }}
                  >
                    <button
                      type="button"
                      className="create-button"
                      onClick={() => startEditing(issue)}
                      style={{ padding: "7px 12px" }}
                    >
                      <Pencil size={14} />
                      Edit Issue
                    </button>

                    {canDelete && (
                      <button
                        type="button"
                        className="create-button"
                        onClick={() => handleDeleteIssue(issue.id)}
                        disabled={deletingIssueId === issue.id}
                        style={{
                          padding: "7px 12px",
                          background: "#b83245",
                        }}
                      >
                        <Trash2 size={14} />
                        {deletingIssueId === issue.id
                          ? "Deleting..."
                          : "Delete"}
                      </button>
                    )}
                  </div>
                </div>

                {/* Status and priority */}
                <div className="project-progress">
                  <select
                    value={issue.status}
                    className={getStatusClass(issue.status)}
                    disabled={updatingIssueId === issue.id}
                    onChange={(e) =>
                      handleStatusChange(
                        issue.id,
                        e.target.value as IssueStatus
                      )
                    }
                  >
                    <option value="OPEN">Open</option>
                    <option value="IN_PROGRESS">In Progress</option>
                    <option value="DONE">Done</option>
                  </select>

                  <span className={getPriorityClass(issue.priority)}>
                    {issue.priority}
                  </span>
                </div>

                {/* Edit issue form */}
                {editingIssueId === issue.id && (
                  <form
                    onSubmit={handleUpdateIssue}
                    style={{
                      flexBasis: "100%",
                      width: "100%",
                      marginTop: "16px",
                      padding: "16px",
                      borderTop: "1px solid #303442",
                    }}
                  >
                    <h4 style={{ marginBottom: "16px" }}>
                      Edit Issue #{issue.id}
                    </h4>

                    <div style={{ marginBottom: "12px" }}>
                      <label>Issue Title</label>
                      <input
                        type="text"
                        value={editTitle}
                        onChange={(e) => setEditTitle(e.target.value)}
                        maxLength={200}
                        required
                      />
                    </div>

                    <div style={{ marginBottom: "12px" }}>
                      <label>Description</label>
                      <textarea
                        value={editDescription}
                        onChange={(e) => setEditDescription(e.target.value)}
                        maxLength={2000}
                        rows={3}
                      />
                    </div>

                    <div style={{ marginBottom: "12px" }}>
                      <label>Priority</label>
                      <select
                        value={editPriority}
                        onChange={(e) =>
                          setEditPriority(e.target.value as IssuePriority)
                        }
                      >
                        <option value="LOW">Low</option>
                        <option value="MEDIUM">Medium</option>
                        <option value="HIGH">High</option>
                        <option value="CRITICAL">Critical</option>
                      </select>
                    </div>

                    {editError && (
                      <p style={{ color: "#ff6b6b" }}>{editError}</p>
                    )}

                    <div style={{ display: "flex", gap: "10px" }}>
                      <button
                        type="submit"
                        className="create-button"
                        disabled={savingEdit}
                      >
                        <Save size={15} />
                        {savingEdit ? "Saving..." : "Save Changes"}
                      </button>

                      <button
                        type="button"
                        className="create-button"
                        onClick={() => {
                          setEditingIssueId(null);
                          setEditError("");
                        }}
                        disabled={savingEdit}
                      >
                        <X size={15} />
                        Cancel
                      </button>
                    </div>
                  </form>
                )}

                {/* Issue Comments */}
                <div
                  style={{
                    flexBasis: "100%",
                    width: "100%",
                    marginTop: "16px",
                    paddingTop: "16px",
                    borderTop: "1px solid #303442",
                  }}
                >
                  <IssueComments
                    projectId={Number(projectId)}
                    issueId={issue.id}
                  />
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

export default ProjectDetails;
