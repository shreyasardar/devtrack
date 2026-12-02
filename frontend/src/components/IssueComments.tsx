
import { useEffect, useState } from "react";
import { MessageSquare, Send, Pencil, Trash2, X, Save } from "lucide-react";

import {
  getIssueComments,
  createComment,
  updateComment,
  deleteComment,
} from "../services/comment";

import type { Comment } from "../services/comment";
import { getCurrentUser } from "../services/auth";

interface IssueCommentsProps {
  projectId: number;
  issueId: number;
}

function IssueComments({ projectId, issueId }: IssueCommentsProps) {
  const [comments, setComments] = useState<Comment[]>([]);
  const [content, setContent] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  const [editingId, setEditingId] = useState<number | null>(null);
  const [editContent, setEditContent] = useState("");
  const [savingEdit, setSavingEdit] = useState(false);

  const user = getCurrentUser();

  const canManage = (comment: Comment) =>
    user?.role === "ADMIN" || comment.userId === user?.userId;

  const fetchComments = async () => {
    try {
      setError("");
      const data = await getIssueComments(projectId, issueId);
      setComments(data);
    } catch (err) {
      console.error("Failed to fetch comments:", err);
      setError("Unable to load comments.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchComments();
  }, [projectId, issueId]);

  const handleAddComment = async (
    event: React.FormEvent<HTMLFormElement>
  ) => {
    event.preventDefault();

    if (!content.trim()) return;

    try {
      setSubmitting(true);
      setError("");

      await createComment(projectId, issueId, {
        content: content.trim(),
      });

      setContent("");
      await fetchComments();
    } catch (err) {
      console.error("Failed to create comment:", err);
      setError("Unable to add comment.");
    } finally {
      setSubmitting(false);
    }
  };

  const handleEditComment = async (
    event: React.FormEvent<HTMLFormElement>
  ) => {
    event.preventDefault();

    if (editingId === null || !editContent.trim()) return;

    try {
      setSavingEdit(true);
      setError("");

      await updateComment(projectId, issueId, editingId, {
        content: editContent.trim(),
      });

      setEditingId(null);
      setEditContent("");
      await fetchComments();
    } catch (err) {
      console.error("Failed to update comment:", err);
      setError("Unable to update comment.");
    } finally {
      setSavingEdit(false);
    }
  };

  const handleDeleteComment = async (commentId: number) => {
    const confirmed = window.confirm(
      "Are you sure you want to delete this comment?"
    );

    if (!confirmed) return;

    try {
      setError("");
      await deleteComment(projectId, issueId, commentId);
      await fetchComments();
    } catch (err) {
      console.error("Failed to delete comment:", err);
      setError("Unable to delete comment.");
    }
  };

  return (
    <div
      style={{
        flexBasis: "100%",
        width: "100%",
        marginTop: "16px",
        padding: "16px",
        borderTop: "1px solid #303442",
      }}
    >
      <h4 style={{ marginBottom: "16px" }}>
        <MessageSquare
          size={16}
          style={{ verticalAlign: "middle", marginRight: "8px" }}
        />
        Comments ({comments.length})
      </h4>

      {error && (
        <p style={{ color: "#ff6b6b", marginBottom: "12px" }}>
          {error}
        </p>
      )}

      {loading ? (
        <p>Loading comments...</p>
      ) : comments.length === 0 ? (
        <p style={{ color: "#999", marginBottom: "16px" }}>
          No comments yet. Be the first to comment.
        </p>
      ) : (
        <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
          {comments.map((comment) => (
            <div
              key={comment.id}
              style={{
                background: "#202431",
                padding: "14px",
                borderRadius: "8px",
              }}
            >
              <div
                style={{
                  display: "flex",
                  justifyContent: "space-between",
                  gap: "12px",
                  flexWrap: "wrap",
                  marginBottom: "8px",
                }}
              >
                <strong>{comment.userName}</strong>
                <small style={{ color: "#999" }}>
                  {comment.createdAt
                    ? new Date(comment.createdAt).toLocaleString()
                    : ""}
                </small>
              </div>

              {editingId === comment.id ? (
                <form onSubmit={handleEditComment}>
                  <textarea
                    value={editContent}
                    onChange={(e) => setEditContent(e.target.value)}
                    maxLength={2000}
                    rows={3}
                    required
                    style={{ width: "100%", marginBottom: "10px" }}
                  />

                  <div style={{ display: "flex", gap: "8px" }}>
                    <button
                      type="submit"
                      className="create-button"
                      disabled={savingEdit}
                    >
                      <Save size={14} />
                      {savingEdit ? "Saving..." : "Save"}
                    </button>

                    <button
                      type="button"
                      className="create-button"
                      onClick={() => setEditingId(null)}
                      disabled={savingEdit}
                    >
                      <X size={14} />
                      Cancel
                    </button>
                  </div>
                </form>
              ) : (
                <p style={{ whiteSpace: "pre-wrap", marginBottom: "10px" }}>
                  {comment.content}
                </p>
              )}

              {canManage(comment) && editingId !== comment.id && (
                <div style={{ display: "flex", gap: "8px" }}>
                  <button
                    type="button"
                    className="create-button"
                    onClick={() => {
                      setEditingId(comment.id);
                      setEditContent(comment.content);
                    }}
                  >
                    <Pencil size={13} />
                    Edit
                  </button>

                  <button
                    type="button"
                    className="create-button"
                    style={{ background: "#b83245" }}
                    onClick={() => handleDeleteComment(comment.id)}
                  >
                    <Trash2 size={13} />
                    Delete
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      <form
        onSubmit={handleAddComment}
        style={{
          display: "flex",
          flexDirection: "column",
          gap: "10px",
          marginTop: "16px",
        }}
      >
        <textarea
          placeholder="Write a comment..."
          value={content}
          onChange={(e) => setContent(e.target.value)}
          maxLength={2000}
          rows={3}
          required
          style={{ width: "100%" }}
        />

        <button
          type="submit"
          className="create-button"
          disabled={submitting || !content.trim()}
          style={{ alignSelf: "flex-start" }}
        >
          <Send size={14} />
          {submitting ? "Posting..." : "Add Comment"}
        </button>
      </form>
    </div>
  );
}

export default IssueComments;
