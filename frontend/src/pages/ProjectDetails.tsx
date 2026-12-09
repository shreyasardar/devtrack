
import "./ProjectDetails.css";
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
  Tag,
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

import {
  getProjectLabels,
  createLabel,
  deleteLabel,
  assignLabel,
  removeLabel,
} from "../services/label";
import type { Label } from "../services/label";

import { getCurrentUser } from "../services/auth";
import IssueComments from "../components/IssueComments";
import { getProjectCommits } from "../services/gitCommit";
import type { GitCommit } from "../services/gitCommit";
type IssueStatus = "OPEN" | "IN_PROGRESS" | "DONE";
type IssuePriority = "LOW" | "MEDIUM" | "HIGH" | "CRITICAL";

function ProjectDetails() {
  const { projectId } = useParams<{ projectId: string }>();

  const user = getCurrentUser();

  const isAdmin = user?.role === "ADMIN";
  const canDeleteIssue =
    isAdmin || user?.role === "MANAGER";

  const [project, setProject] = useState<Project | null>(null);
  const [issues, setIssues] = useState<Issue[]>([]);
  const [labels, setLabels] = useState<Label[]>([]);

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

  // Label state
  const [showLabelForm, setShowLabelForm] = useState(false);
  const [labelName, setLabelName] = useState("");
  const [labelDescription, setLabelDescription] = useState("");
  const [labelColor, setLabelColor] = useState("#8B5CF6");
  const [labelError, setLabelError] = useState("");
  const [selectedLabels, setSelectedLabels] = useState<Record<number, string>>({});
  const [labelActionIssueId, setLabelActionIssueId] = useState<number | null>(null);
  const [commits, setCommits] = useState<GitCommit[]>([]);
const [commitsLoading, setCommitsLoading] = useState(true);
const [commitsError, setCommitsError] = useState("");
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

  // Fetch project labels
  const fetchLabels = async () => {
    if (!projectId) return;

    try {
      setLabelError("");
      const data = await getProjectLabels(Number(projectId));
      setLabels(data);
    } catch (err) {
      console.error("Failed to fetch labels:", err);
      setLabelError("Unable to load project labels.");
    }
  };


  // Fetch project GitHub commits
const fetchCommits = async () => {
  if (!projectId) return;

  try {
    setCommitsLoading(true);
    setCommitsError("");

    const data = await getProjectCommits(Number(projectId));
    setCommits(data);
  } catch (err) {
    console.error("Failed to fetch GitHub commits:", err);
    setCommitsError("Unable to load GitHub commits.");
  } finally {
    setCommitsLoading(false);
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

  // Fetch issues and labels when project changes
 useEffect(() => {
  fetchIssues();
  fetchLabels();
  fetchCommits();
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

  // Create project label - ADMIN only
  const handleCreateLabel = async (
    event: React.FormEvent<HTMLFormElement>
  ) => {
    event.preventDefault();

    if (!projectId || !labelName.trim()) return;

    try {
      setLabelError("");

      await createLabel(Number(projectId), {
        name: labelName.trim(),
        description: labelDescription.trim(),
        color: labelColor,
      });

      setLabelName("");
      setLabelDescription("");
      setLabelColor("#8B5CF6");
      setShowLabelForm(false);

      await fetchLabels();
    } catch (err) {
      console.error("Failed to create label:", err);
      setLabelError("Unable to create label. It may already exist.");
    }
  };

  // Delete project label - ADMIN only
  const handleDeleteLabel = async (labelId: number) => {
    if (!projectId || !isAdmin) return;

    const confirmed = window.confirm(
      "Are you sure you want to delete this label?"
    );

    if (!confirmed) return;

    try {
      setLabelError("");
      await deleteLabel(Number(projectId), labelId);
      await fetchLabels();
      await fetchIssues();
    } catch (err) {
      console.error("Failed to delete label:", err);
      setLabelError("Unable to delete label.");
    }
  };

  // Assign label to issue
  const handleAssignLabel = async (issueId: number) => {
    if (!projectId) return;

    const labelId = Number(selectedLabels[issueId]);

    if (!labelId) {
      setLabelError("Please select a label first.");
      return;
    }

    try {
      setLabelError("");
      setLabelActionIssueId(issueId);

      await assignLabel(Number(projectId), issueId, labelId);

      setSelectedLabels((previous) => ({
        ...previous,
        [issueId]: "",
      }));

      await fetchIssues();
    } catch (err) {
      console.error("Failed to assign label:", err);
      setLabelError("Unable to assign label.");
    } finally {
      setLabelActionIssueId(null);
    }
  };

  // Remove label from issue
  const handleRemoveLabel = async (
    issueId: number,
    labelId: number
  ) => {
    if (!projectId) return;

    try {
      setLabelError("");
      setLabelActionIssueId(issueId);

      await removeLabel(Number(projectId), issueId, labelId);
      await fetchIssues();
    } catch (err) {
      console.error("Failed to remove label:", err);
      setLabelError("Unable to remove label.");
    } finally {
      setLabelActionIssueId(null);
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
          <p>{project.description || "No project description available."}</p>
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

      {/* Project labels management */}
      <div className="panel" style={{ marginTop: "24px" }}>
        <div className="panel-header">
          <div>
            <h3>
              <Tag size={17} style={{ verticalAlign: "middle" }} /> Project Labels
            </h3>
            <p>{labels.length} labels available</p>
          </div>

          {isAdmin && (
            <button
              type="button"
              className="create-button"
              onClick={() => {
                setShowLabelForm(!showLabelForm);
                setLabelError("");
              }}
            >
              {showLabelForm ? <X size={16} /> : <Plus size={16} />}
              {showLabelForm ? "Close" : "Create Label"}
            </button>
          )}
        </div>

        {labelError && (
          <p style={{ color: "#ff6b6b", marginBottom: "12px" }}>
            {labelError}
          </p>
        )}

        {isAdmin && showLabelForm && (
          <form onSubmit={handleCreateLabel} style={{ marginBottom: "20px" }}>
            <div style={{ marginBottom: "12px" }}>
              <label>Label Name</label>
              <input
                value={labelName}
                onChange={(e) => setLabelName(e.target.value)}
                placeholder="e.g. Bug, Feature, Backend"
                maxLength={50}
                required
              />
            </div>

            <div style={{ marginBottom: "12px" }}>
              <label>Description</label>
              <input
                value={labelDescription}
                onChange={(e) => setLabelDescription(e.target.value)}
                placeholder="Optional description"
                maxLength={200}
              />
            </div>

            <div style={{ marginBottom: "12px" }}>
              <label>Label Color</label>
              <input
                type="color"
                value={labelColor}
                onChange={(e) => setLabelColor(e.target.value)}
                style={{ width: "70px", height: "40px" }}
              />
            </div>

            <button type="submit" className="create-button">
              <Plus size={15} />
              Save Label
            </button>
          </form>
        )}

        {labels.length === 0 ? (
          <p style={{ color: "#999" }}>No labels created yet.</p>
        ) : (
          <div style={{ display: "flex", flexWrap: "wrap", gap: "10px" }}>
            {labels.map((label) => (
              <div
                key={label.id}
                style={{
                  display: "flex",
                  alignItems: "center",
                  gap: "8px",
                  padding: "7px 10px",
                  borderRadius: "8px",
                  background: "#202431",
                  border: `1px solid ${label.color}`,
                }}
              >
                <span
                  style={{
                    width: "10px",
                    height: "10px",
                    borderRadius: "50%",
                    background: label.color,
                  }}
                />
                <span>{label.name}</span>

                {isAdmin && (
                  <button
                    type="button"
                    title="Delete label"
                    onClick={() => handleDeleteLabel(label.id)}
                    style={{
                      background: "transparent",
                      border: "none",
                      color: "#ff6b6b",
                      cursor: "pointer",
                      padding: "2px",
                    }}
                  >
                    <Trash2 size={14} />
                  </button>
                )}
              </div>
            ))}
          </div>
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
            type="button"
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
              <div className="project-item issue-item" key={issue.id}>
                <div className="project-symbol purple">
                  <AlertCircle size={20} />
                </div>

                <div className="project-details">
                  <h4>#{issue.id} {issue.title}</h4>
                  <p>{issue.description || "No description"}</p>
                  <p>Assignee: {issue.assigneeName || "Unassigned"}</p>

                  {/* Display assigned labels */}
                  <div
                    style={{
                      display: "flex",
                      flexWrap: "wrap",
                      gap: "7px",
                      marginTop: "10px",
                    }}
                  >
                    {(issue.labels || []).map((label) => (
                      <span
                        key={label.id}
                        style={{
                          background: label.color,
                          color: "#fff",
                          padding: "4px 9px",
                          borderRadius: "12px",
                          fontSize: "12px",
                          display: "inline-flex",
                          alignItems: "center",
                          gap: "6px",
                        }}
                      >
                        {label.name}
                        <button
                          type="button"
                          title="Remove label"
                          disabled={labelActionIssueId === issue.id}
                          onClick={() =>
                            handleRemoveLabel(issue.id, label.id)
                          }
                          style={{
                            background: "transparent",
                            border: "none",
                            color: "#fff",
                            cursor: "pointer",
                            padding: 0,
                            lineHeight: 1,
                          }}
                        >
                          <X size={12} />
                        </button>
                      </span>
                    ))}
                  </div>

                  {/* Assign label */}
                  {labels.length > 0 && (
                    <div
                      style={{
                        display: "flex",
                        gap: "8px",
                        flexWrap: "wrap",
                        marginTop: "12px",
                      }}
                    >
                      <select
                        aria-label={`Select label for issue ${issue.id}`}
                        value={selectedLabels[issue.id] || ""}
                        onChange={(e) =>
                          setSelectedLabels((previous) => ({
                            ...previous,
                            [issue.id]: e.target.value,
                          }))
                        }
                      >
                        <option value="">Select a label</option>
                        {labels
                          .filter(
                            (label) =>
                              !(issue.labels || []).some(
                                (assigned) => assigned.id === label.id
                              )
                          )
                          .map((label) => (
                            <option key={label.id} value={label.id}>
                              {label.name}
                            </option>
                          ))}
                      </select>

                      <button
                        type="button"
                        className="create-button"
                        disabled={
                          !selectedLabels[issue.id] ||
                          labelActionIssueId === issue.id
                        }
                        onClick={() => handleAssignLabel(issue.id)}
                        style={{ padding: "7px 12px" }}
                      >
                        <Tag size={14} />
                        {labelActionIssueId === issue.id
                          ? "Updating..."
                          : "Assign Label"}
                      </button>
                    </div>
                  )}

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

                    {canDeleteIssue && (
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

                    <div
                      style={{
                        display: "flex",
                        gap: "10px",
                        flexWrap: "wrap",
                      }}
                    >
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
                <div className="issue-comments-wrapper">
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
            {/* GitHub Commits Section */}
      <div className="panel" style={{ marginTop: "24px" }}>
        <div className="panel-header">
          <div>
            <h3>
              <GitBranch
                size={18}
                style={{ verticalAlign: "middle", marginRight: "8px" }}
              />
              GitHub Commits
            </h3>
            <p>{commits.length} linked commits</p>
          </div>

          <button
            type="button"
            className="create-button"
            onClick={fetchCommits}
            disabled={commitsLoading}
          >
            {commitsLoading ? "Refreshing..." : "Refresh"}
          </button>
        </div>

        {commitsLoading ? (
          <p>Loading GitHub commits...</p>
        ) : commitsError ? (
          <p style={{ color: "#ff6b6b" }}>{commitsError}</p>
        ) : commits.length === 0 ? (
          <p style={{ color: "#999" }}>
            No linked commits found. Include an issue reference such as #4
            in your Git commit message to link it automatically.
          </p>
        ) : (
          <div className="project-list">
            {commits.map((commit) => {
              const linkedIssue = issues.find(
                (issue) => issue.id === commit.issueId
              );

              return (
                <div className="project-item" key={commit.id}>
                  <div className="project-symbol purple">
                    <GitBranch size={20} />
                  </div>

                  <div className="project-details">
                    <h4>{commit.message}</h4>

                    <p>
                      Author: {commit.authorName || "Unknown"}
                      {commit.authorEmail
                        ? ` (${commit.authorEmail})`
                        : ""}
                    </p>

                    <p>
                      Commit date:{" "}
                      {commit.committedAt
                        ? new Date(commit.committedAt).toLocaleString()
                        : "Not available"}
                    </p>

                    <p>
                      Linked issue:{" "}
                      {linkedIssue
                        ? `#${linkedIssue.id} ${linkedIssue.title}`
                        : `#${commit.issueId}`}
                    </p>

                    <p>
                      Commit:{" "}
                      <code>
                        {commit.commitHash.slice(0, 7)}
                      </code>
                    </p>

                    <a
                      href={commit.commitUrl}
                      target="_blank"
                      rel="noreferrer"
                      className="project-link"
                    >
                      View on GitHub
                    </a>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}

export default ProjectDetails;
