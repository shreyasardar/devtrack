import {
  initializeDatabase,
  saveProjects,
  getProjects,
  saveIssues,
  getIssues,
} from "./database";
import React, { useState } from "react";
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  ActivityIndicator,
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  FlatList,
  RefreshControl,
} from "react-native";
import * as SecureStore from "expo-secure-store";

const API_URL = "https://devtrack-api-38yz.onrender.com";

// TYPES

interface AuthResponse {
  token: string;
  tokenType: string;
  userId: number;
  name: string;
  email: string;
  role: string;
}

interface Project {
  id: number;
  name: string;
  description: string | null;
  createdAt: string;
  githubOwner: string | null;
  githubRepo: string | null;
  githubUrl: string | null;
  githubDefaultBranch: string | null;
}

type IssueStatus = "OPEN" | "IN_PROGRESS" | "DONE";
type IssuePriority = "LOW" | "MEDIUM" | "HIGH" | "CRITICAL";

interface Issue {
  id: number;
  title: string;
  description: string | null;
  status: IssueStatus;
  priority: IssuePriority;
  projectId: number;
  assigneeId: number | null;
  assigneeName: string | null;
  createdAt: string;
}

interface IssuePage {
  content: Issue[];
  totalPages: number;
  totalElements: number;
  number: number;
  size: number;
}

interface Comment {
  id: number;
  content: string;
  userId?: number;
  userName?: string;
  authorName?: string;
  createdAt?: string;
}

export default function App() {
  // AUTHENTICATION
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [user, setUser] = useState<AuthResponse | null>(null);
  const [token, setToken] = useState("");

  // PROJECTS
  const [projects, setProjects] = useState<Project[]>([]);
  const [selectedProject, setSelectedProject] =
    useState<Project | null>(null);

  // ISSUES
  const [issues, setIssues] = useState<Issue[]>([]);
  const [selectedIssue, setSelectedIssue] =
    useState<Issue | null>(null);

  const [statusFilter, setStatusFilter] = useState("ALL");
  const [priorityFilter, setPriorityFilter] = useState("ALL");

  // COMMENTS
  const [comments, setComments] = useState<Comment[]>([]);
  const [newComment, setNewComment] = useState("");
  const [commentsLoading, setCommentsLoading] = useState(false);
  const [commentSubmitting, setCommentSubmitting] = useState(false);
  const [commentError, setCommentError] = useState("");

  // LOADING AND ERRORS
  const [loading, setLoading] = useState(false);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState("");
  const [projectError, setProjectError] = useState("");
  const [issueError, setIssueError] = useState("");
  const [detailError, setDetailError] = useState("");

  // FETCH PROJECTS
  const fetchProjects = async (jwt: string) => {
    try {
      setLoading(true);
      setProjectError("");

      const response = await fetch(`${API_URL}/api/projects`, {
        headers: {
          Authorization: `Bearer ${jwt}`,
          Accept: "application/json",
        },
      });

      if (!response.ok) {
        throw new Error(`Unable to load projects (${response.status})`);
      }

      const data: Project[] = await response.json();
      setProjects(data);
    } catch (err) {
      setProjectError(
        err instanceof Error ? err.message : "Unable to load projects."
      );
    } finally {
      setLoading(false);
    }
  };

  // FETCH ISSUES
  const fetchIssues = async (
    projectId: number,
    jwt: string,
    refresh = false,
    status = statusFilter,
    priority = priorityFilter
  ) => {
    try {
      if (refresh) {
        setRefreshing(true);
      } else {
        setLoading(true);
      }

      setIssueError("");

      const params = new URLSearchParams({
        page: "0",
        size: "50",
        sortBy: "createdAt",
        direction: "desc",
      });

      if (status !== "ALL") params.append("status", status);
      if (priority !== "ALL") params.append("priority", priority);

      const response = await fetch(
        `${API_URL}/api/projects/${projectId}/issues?${params.toString()}`,
        {
          headers: {
            Authorization: `Bearer ${jwt}`,
            Accept: "application/json",
          },
        }
      );

      if (!response.ok) {
        throw new Error(`Unable to load issues (${response.status})`);
      }

      const data: IssuePage = await response.json();
      setIssues(data.content ?? []);
    } catch (err) {
      setIssueError(
        err instanceof Error ? err.message : "Unable to load issues."
      );
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  // FETCH INDIVIDUAL ISSUE
  const fetchIssueDetails = async (
    projectId: number,
    issueId: number
  ) => {
    try {
      setDetailError("");

      const response = await fetch(
        `${API_URL}/api/projects/${projectId}/issues/${issueId}`,
        {
          headers: {
            Authorization: `Bearer ${token}`,
            Accept: "application/json",
          },
        }
      );

      if (!response.ok) {
        throw new Error(`Unable to load issue (${response.status})`);
      }

      const data: Issue = await response.json();
      setSelectedIssue(data);
    } catch (err) {
      setDetailError(
        err instanceof Error ? err.message : "Unable to load issue details."
      );
    }
  };

  // FETCH COMMENTS
  const fetchComments = async (
    projectId: number,
    issueId: number
  ) => {
    try {
      setCommentsLoading(true);
      setCommentError("");

      const response = await fetch(
        `${API_URL}/api/projects/${projectId}/issues/${issueId}/comments`,
        {
          headers: {
            Authorization: `Bearer ${token}`,
            Accept: "application/json",
          },
        }
      );

      if (!response.ok) {
        throw new Error(`Unable to load comments (${response.status})`);
      }

      const data = await response.json();

      if (Array.isArray(data)) {
        setComments(data);
      } else if (Array.isArray(data.content)) {
        setComments(data.content);
      } else {
        setComments([]);
      }
    } catch (err) {
      setCommentError(
        err instanceof Error ? err.message : "Unable to load comments."
      );
    } finally {
      setCommentsLoading(false);
    }
  };

  // OPEN PROJECT
  const openProject = async (project: Project) => {
    setSelectedProject(project);
    setSelectedIssue(null);
    setStatusFilter("ALL");
    setPriorityFilter("ALL");
    setIssues([]);

    await fetchIssues(project.id, token, false, "ALL", "ALL");
  };

  // OPEN ISSUE
  const openIssue = async (issue: Issue) => {
    if (!selectedProject) return;

    setSelectedIssue(issue);
    setComments([]);
    setNewComment("");
    setDetailError("");
    setCommentError("");

    await Promise.all([
      fetchIssueDetails(selectedProject.id, issue.id),
      fetchComments(selectedProject.id, issue.id),
    ]);
  };

  // FILTER ISSUES
  const applyFilters = async (
    status: string,
    priority: string
  ) => {
    if (!selectedProject) return;

    setStatusFilter(status);
    setPriorityFilter(priority);

    await fetchIssues(
      selectedProject.id,
      token,
      false,
      status,
      priority
    );
  };

  // ADD COMMENT
  const handleAddComment = async () => {
    if (!selectedProject || !selectedIssue) return;

    const content = newComment.trim();

    if (!content) {
      setCommentError("Please enter a comment.");
      return;
    }

    try {
      setCommentSubmitting(true);
      setCommentError("");

      const response = await fetch(
        `${API_URL}/api/projects/${selectedProject.id}/issues/${selectedIssue.id}/comments`,
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
            Accept: "application/json",
          },
          body: JSON.stringify({ content }),
        }
      );

      if (!response.ok) {
        throw new Error(`Unable to add comment (${response.status})`);
      }

      setNewComment("");

      // Reload comments from the server so the displayed list
      // reflects the actual saved backend data.
      await fetchComments(selectedProject.id, selectedIssue.id);
    } catch (err) {
      setCommentError(
        err instanceof Error ? err.message : "Unable to add comment."
      );
    } finally {
      setCommentSubmitting(false);
    }
  };

  // LOGIN
  const handleLogin = async () => {
    setError("");

    if (!email.trim() || !password) {
      setError("Please enter your email and password.");
      return;
    }

    try {
      setLoading(true);

      const response = await fetch(`${API_URL}/api/auth/login`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          email: email.trim().toLowerCase(),
          password,
        }),
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(
          data.message || data.error || "Invalid email or password."
        );
      }

      const authData: AuthResponse = data;

      if (!authData.token) {
        throw new Error("Authentication token was not returned.");
      }

      await SecureStore.setItemAsync("devtrack_token", authData.token);

      setToken(authData.token);
      setUser(authData);
      setPassword("");

      await fetchProjects(authData.token);
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Unable to connect."
      );
      setLoading(false);
    }
  };

  // LOGOUT
  const handleLogout = async () => {
    await SecureStore.deleteItemAsync("devtrack_token");

    setToken("");
    setUser(null);
    setProjects([]);
    setIssues([]);
    setSelectedProject(null);
    setSelectedIssue(null);
    setComments([]);
    setEmail("");
    setPassword("");
  };

  // COLORS
  const statusColor = (status: IssueStatus) => {
    if (status === "OPEN") return "#E7A744";
    if (status === "IN_PROGRESS") return "#629BF0";
    return "#50C98A";
  };

  const priorityColor = (priority: IssuePriority) => {
    if (priority === "CRITICAL") return "#FF626E";
    if (priority === "HIGH") return "#E88C55";
    if (priority === "MEDIUM") return "#E7B94E";
    return "#50C98A";
  };

  // PROJECT CARD
  const renderProject = ({ item }: { item: Project }) => (
    <TouchableOpacity
      style={styles.projectCard}
      activeOpacity={0.75}
      onPress={() => openProject(item)}
    >
      <View style={styles.projectHeader}>
        <View style={styles.projectIcon}>
          <Text style={styles.projectIconText}>
            {item.name.charAt(0).toUpperCase()}
          </Text>
        </View>

        <View style={styles.projectInfo}>
          <Text style={styles.projectName}>{item.name}</Text>
          <Text style={styles.projectDescription}>
            {item.description || "No description available"}
          </Text>
        </View>

        <Text style={styles.projectId}>#{item.id} ›</Text>
      </View>

      {item.githubUrl ? (
        <Text style={styles.githubText}>
          GitHub: {item.githubOwner}/{item.githubRepo}
        </Text>
      ) : null}

      <Text style={styles.dateText}>
        Created: {item.createdAt?.split("T")[0] || "N/A"}
      </Text>
    </TouchableOpacity>
  );

  // CLICKABLE ISSUE CARD
  const renderIssue = ({ item }: { item: Issue }) => (
    <TouchableOpacity
      style={styles.projectCard}
      activeOpacity={0.75}
      onPress={() => openIssue(item)}
    >
      <Text style={styles.issueTitle}>
        #{item.id} {item.title}
      </Text>

      <Text style={styles.projectDescription}>
        {item.description || "No description available"}
      </Text>

      <View style={styles.tagRow}>
        <View
          style={[
            styles.tag,
            { backgroundColor: statusColor(item.status) + "25" },
          ]}
        >
          <Text style={{ color: statusColor(item.status), fontSize: 11 }}>
            {item.status.replace("_", " ")}
          </Text>
        </View>

        <View
          style={[
            styles.tag,
            { backgroundColor: priorityColor(item.priority) + "25" },
          ]}
        >
          <Text style={{ color: priorityColor(item.priority), fontSize: 11 }}>
            {item.priority}
          </Text>
        </View>
      </View>

      <Text style={styles.dateText}>
        Assignee: {item.assigneeName || "Unassigned"}
      </Text>

      <Text style={styles.openDetailsText}>
        Tap to view issue details →
      </Text>
    </TouchableOpacity>
  );

  // LOGIN SCREEN
  if (!user) {
    return (
      <KeyboardAvoidingView
        style={styles.container}
        behavior={Platform.OS === "ios" ? "padding" : "height"}
        keyboardVerticalOffset={Platform.OS === "android" ? 25 : 0}
      >
        <ScrollView contentContainerStyle={styles.loginContent}>
          <View style={styles.logo}>
            <Text style={styles.logoText}>D</Text>
          </View>

          <Text style={styles.brandCentered}>DevTrack</Text>
          <Text style={styles.heading}>Welcome back 👋</Text>
          <Text style={styles.subtitle}>
            Sign in to manage your projects and issues.
          </Text>

          <Text style={styles.label}>Email address</Text>
          <TextInput
            style={styles.input}
            placeholder="Enter your email"
            placeholderTextColor="#77778A"
            value={email}
            onChangeText={setEmail}
            keyboardType="email-address"
            autoCapitalize="none"
          />

          <Text style={styles.label}>Password</Text>
          <TextInput
            style={styles.input}
            placeholder="Enter your password"
            placeholderTextColor="#77778A"
            value={password}
            onChangeText={setPassword}
            secureTextEntry
          />

          {error ? <Text style={styles.error}>{error}</Text> : null}

          <TouchableOpacity
            style={styles.button}
            onPress={handleLogin}
            disabled={loading}
          >
            {loading ? (
              <ActivityIndicator color="#FFFFFF" />
            ) : (
              <Text style={styles.buttonText}>Sign In</Text>
            )}
          </TouchableOpacity>
        </ScrollView>
      </KeyboardAvoidingView>
    );
  }

  // ISSUE DETAILS SCREEN
  if (selectedProject && selectedIssue) {
    return (
      <KeyboardAvoidingView
        style={styles.container}
        behavior={Platform.OS === "ios" ? "padding" : undefined}
      >
        <View style={styles.header}>
          <TouchableOpacity
            onPress={() => {
              setSelectedIssue(null);
              setComments([]);
              setCommentError("");
              setDetailError("");
            }}
          >
            <Text style={styles.backText}>‹ Issues</Text>
          </TouchableOpacity>

          <TouchableOpacity onPress={handleLogout}>
            <Text style={styles.logoutText}>Logout</Text>
          </TouchableOpacity>
        </View>

        <ScrollView
          contentContainerStyle={styles.detailContent}
          keyboardShouldPersistTaps="handled"
        >
          <Text style={styles.subtitle}>
            {selectedProject.name} / Issue #{selectedIssue.id}
          </Text>

          {detailError ? (
            <Text style={styles.error}>{detailError}</Text>
          ) : null}

          <Text style={styles.detailTitle}>
            {selectedIssue.title}
          </Text>

          <Text style={styles.detailDescription}>
            {selectedIssue.description || "No description available."}
          </Text>

          <View style={styles.detailCard}>
            <Text style={styles.detailLabel}>Issue ID</Text>
            <Text style={styles.detailValue}>#{selectedIssue.id}</Text>

            <Text style={styles.detailLabel}>Status</Text>
            <Text
              style={[
                styles.detailStatus,
                { color: statusColor(selectedIssue.status) },
              ]}
            >
              {selectedIssue.status.replace("_", " ")}
            </Text>

            <Text style={styles.detailLabel}>Priority</Text>
            <Text
              style={[
                styles.detailStatus,
                { color: priorityColor(selectedIssue.priority) },
              ]}
            >
              {selectedIssue.priority}
            </Text>

            <Text style={styles.detailLabel}>Assignee</Text>
            <Text style={styles.detailValue}>
              {selectedIssue.assigneeName || "Unassigned"}
            </Text>

            <Text style={styles.detailLabel}>Created</Text>
            <Text style={styles.detailValue}>
              {selectedIssue.createdAt?.replace("T", " ").slice(0, 16) || "N/A"}
            </Text>
          </View>

          <View style={styles.commentHeader}>
            <Text style={styles.sectionTitle}>
              Comments ({comments.length})
            </Text>

            <TouchableOpacity
              onPress={() =>
                fetchComments(selectedProject.id, selectedIssue.id)
              }
            >
              <Text style={styles.refreshText}>Refresh</Text>
            </TouchableOpacity>
          </View>

          {commentsLoading ? (
            <ActivityIndicator color="#865CF0" size="large" />
          ) : comments.length === 0 ? (
            <Text style={styles.emptyComments}>
              No comments yet. Be the first to comment!
            </Text>
          ) : (
            comments.map((comment) => (
              <View key={comment.id} style={styles.commentCard}>
                <Text style={styles.commentAuthor}>
                  {comment.userName ||
                    comment.authorName ||
                    "User"}
                </Text>

                <Text style={styles.commentContent}>
                  {comment.content}
                </Text>

                {comment.createdAt ? (
                  <Text style={styles.commentDate}>
                    {comment.createdAt.replace("T", " ").slice(0, 16)}
                  </Text>
                ) : null}
              </View>
            ))
          )}

          {commentError ? (
            <Text style={styles.error}>{commentError}</Text>
          ) : null}

          <Text style={styles.detailLabel}>Add a comment</Text>

          <TextInput
            style={styles.commentInput}
            placeholder="Write your comment..."
            placeholderTextColor="#77778A"
            value={newComment}
            onChangeText={setNewComment}
            multiline
            maxLength={2000}
          />

          <TouchableOpacity
            style={styles.button}
            onPress={handleAddComment}
            disabled={commentSubmitting}
          >
            {commentSubmitting ? (
              <ActivityIndicator color="#FFFFFF" />
            ) : (
              <Text style={styles.buttonText}>Post Comment</Text>
            )}
          </TouchableOpacity>
        </ScrollView>
      </KeyboardAvoidingView>
    );
  }

  // PROJECT ISSUES SCREEN
  if (selectedProject) {
    return (
      <View style={styles.container}>
        <View style={styles.header}>
          <TouchableOpacity
            onPress={() => {
              setSelectedProject(null);
              setSelectedIssue(null);
              setIssues([]);
            }}
          >
            <Text style={styles.backText}>‹ Projects</Text>
          </TouchableOpacity>

          <TouchableOpacity onPress={handleLogout}>
            <Text style={styles.logoutText}>Logout</Text>
          </TouchableOpacity>
        </View>

        <View style={styles.welcomeSection}>
          <Text style={styles.heading}>{selectedProject.name}</Text>
          <Text style={styles.subtitle}>Project issues</Text>
        </View>

        <Text style={styles.filterHeading}>Filter by status</Text>

        <ScrollView
          horizontal
          showsHorizontalScrollIndicator={false}
          contentContainerStyle={styles.filterRow}
        >
          {["ALL", "OPEN", "IN_PROGRESS", "DONE"].map((value) => (
            <TouchableOpacity
              key={value}
              style={[
                styles.filterChip,
                statusFilter === value && styles.activeFilter,
              ]}
              onPress={() => applyFilters(value, priorityFilter)}
            >
              <Text style={styles.filterText}>
                {value.replace("_", " ")}
              </Text>
            </TouchableOpacity>
          ))}
        </ScrollView>

        <Text style={styles.filterHeading}>Filter by priority</Text>

        <ScrollView
          horizontal
          showsHorizontalScrollIndicator={false}
          contentContainerStyle={styles.filterRow}
        >
          {["ALL", "LOW", "MEDIUM", "HIGH", "CRITICAL"].map((value) => (
            <TouchableOpacity
              key={value}
              style={[
                styles.filterChip,
                priorityFilter === value && styles.activeFilter,
              ]}
              onPress={() => applyFilters(statusFilter, value)}
            >
              <Text style={styles.filterText}>{value}</Text>
            </TouchableOpacity>
          ))}
        </ScrollView>

        {loading && issues.length === 0 ? (
          <View style={styles.center}>
            <ActivityIndicator color="#865CF0" size="large" />
            <Text style={styles.loadingText}>Loading issues...</Text>
          </View>
        ) : issueError && issues.length === 0 ? (
          <View style={styles.center}>
            <Text style={styles.error}>{issueError}</Text>
            <TouchableOpacity
              style={styles.button}
              onPress={() => fetchIssues(selectedProject.id, token)}
            >
              <Text style={styles.buttonText}>Try Again</Text>
            </TouchableOpacity>
          </View>
        ) : (
          <FlatList
            data={issues}
            keyExtractor={(item) => item.id.toString()}
            renderItem={renderIssue}
            contentContainerStyle={styles.listContent}
            refreshControl={
              <RefreshControl
                refreshing={refreshing}
                onRefresh={() =>
                  fetchIssues(selectedProject.id, token, true)
                }
                tintColor="#865CF0"
              />
            }
            ListEmptyComponent={
              <View style={styles.center}>
                <Text style={styles.emptyTitle}>No issues found</Text>
                <Text style={styles.subtitle}>
                  There are no issues matching these filters.
                </Text>
              </View>
            }
          />
        )}
      </View>
    );
  }

  // PROJECTS SCREEN
  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <View>
          <Text style={styles.brand}>DevTrack</Text>
          <Text style={styles.headerSubtitle}>Workspace</Text>
        </View>

        <TouchableOpacity onPress={handleLogout}>
          <Text style={styles.logoutText}>Logout</Text>
        </TouchableOpacity>
      </View>

      <View style={styles.welcomeSection}>
        <Text style={styles.heading}>
          Welcome back, {user.name.split(" ")[0]} 👋
        </Text>
        <Text style={styles.subtitle}>
          Manage your projects and track progress.
        </Text>
      </View>

      <View style={styles.sectionHeader}>
        <Text style={styles.sectionTitle}>Your Projects</Text>
        <View style={styles.countBadge}>
          <Text style={styles.countText}>
            {projects.length} Projects
          </Text>
        </View>
      </View>

      {projectError && projects.length === 0 ? (
        <View style={styles.center}>
          <Text style={styles.error}>{projectError}</Text>
          <TouchableOpacity
            style={styles.button}
            onPress={() => fetchProjects(token)}
          >
            <Text style={styles.buttonText}>Try Again</Text>
          </TouchableOpacity>
        </View>
      ) : loading && projects.length === 0 ? (
        <View style={styles.center}>
          <ActivityIndicator size="large" color="#865CF0" />
        </View>
      ) : (
        <FlatList
          data={projects}
          keyExtractor={(item) => item.id.toString()}
          renderItem={renderProject}
          contentContainerStyle={styles.listContent}
          ListEmptyComponent={
            <View style={styles.center}>
              <Text style={styles.emptyTitle}>No projects found</Text>
            </View>
          }
        />
      )}
    </View>
  );
}

// STYLES

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: "#0F1016",
    paddingTop: Platform.OS === "android" ? 35 : 55,
  },

  loginContent: {
    flexGrow: 1,
    justifyContent: "center",
    paddingHorizontal: 28,
    paddingVertical: 40,
  },

  logo: {
    width: 62,
    height: 62,
    borderRadius: 18,
    backgroundColor: "#7652E8",
    justifyContent: "center",
    alignItems: "center",
    alignSelf: "center",
    marginBottom: 15,
  },

  logoText: {
    color: "#FFFFFF",
    fontSize: 32,
    fontWeight: "bold",
  },

  brand: {
    color: "#FFFFFF",
    fontSize: 25,
    fontWeight: "bold",
  },

  brandCentered: {
    color: "#FFFFFF",
    fontSize: 25,
    fontWeight: "bold",
    textAlign: "center",
    marginBottom: 35,
  },

  header: {
    paddingHorizontal: 22,
    paddingVertical: 18,
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    borderBottomWidth: 1,
    borderBottomColor: "#292A35",
  },

  headerSubtitle: {
    color: "#9999AA",
    marginTop: 4,
    fontSize: 13,
  },

  logoutText: {
    color: "#C0A9FF",
    fontWeight: "600",
  },

  backText: {
    color: "#C0A9FF",
    fontWeight: "600",
    fontSize: 15,
  },

  welcomeSection: {
    paddingHorizontal: 22,
    paddingTop: 28,
    paddingBottom: 20,
  },

  heading: {
    color: "#FFFFFF",
    fontSize: 25,
    fontWeight: "bold",
    marginBottom: 10,
  },

  subtitle: {
    color: "#9999AA",
    fontSize: 14,
    lineHeight: 21,
  },

  label: {
    color: "#E5E5EE",
    fontSize: 14,
    fontWeight: "600",
    marginBottom: 9,
    marginTop: 18,
  },

  input: {
    backgroundColor: "#191A24",
    borderWidth: 1,
    borderColor: "#30313D",
    borderRadius: 12,
    padding: 16,
    color: "#FFFFFF",
    fontSize: 15,
  },

  button: {
    backgroundColor: "#7652E8",
    padding: 17,
    borderRadius: 12,
    alignItems: "center",
    marginTop: 25,
  },

  buttonText: {
    color: "#FFFFFF",
    fontSize: 16,
    fontWeight: "bold",
  },

  sectionHeader: {
    paddingHorizontal: 22,
    paddingVertical: 15,
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
  },

  sectionTitle: {
    color: "#FFFFFF",
    fontSize: 19,
    fontWeight: "bold",
  },

  countBadge: {
    backgroundColor: "#30234D",
    borderRadius: 20,
    paddingHorizontal: 12,
    paddingVertical: 7,
  },

  countText: {
    color: "#C0A9FF",
    fontSize: 12,
    fontWeight: "600",
  },

  listContent: {
    paddingHorizontal: 18,
    paddingBottom: 35,
  },

  projectCard: {
    backgroundColor: "#191A24",
    borderWidth: 1,
    borderColor: "#30313D",
    borderRadius: 15,
    padding: 17,
    marginBottom: 14,
  },

  projectHeader: {
    flexDirection: "row",
    alignItems: "center",
  },

  projectIcon: {
    width: 43,
    height: 43,
    borderRadius: 13,
    backgroundColor: "#30234D",
    alignItems: "center",
    justifyContent: "center",
    marginRight: 12,
  },

  projectIconText: {
    color: "#C0A9FF",
    fontSize: 20,
    fontWeight: "bold",
  },

  projectInfo: {
    flex: 1,
  },

  projectName: {
    color: "#FFFFFF",
    fontSize: 16,
    fontWeight: "bold",
  },

  projectDescription: {
    color: "#9999AA",
    fontSize: 12,
    marginTop: 5,
  },

  projectId: {
    color: "#C0A9FF",
    fontWeight: "bold",
    marginLeft: 8,
  },

  githubText: {
    color: "#A98BFF",
    fontSize: 12,
    marginTop: 15,
  },

  dateText: {
    color: "#77778A",
    fontSize: 11,
    marginTop: 12,
  },

  center: {
    flex: 1,
    justifyContent: "center",
    alignItems: "center",
    paddingHorizontal: 25,
  },

  loadingText: {
    color: "#9999AA",
    marginTop: 15,
  },

  emptyTitle: {
    color: "#FFFFFF",
    fontSize: 18,
    fontWeight: "bold",
    marginBottom: 10,
  },

  error: {
    color: "#FF7777",
    padding: 15,
    textAlign: "center",
  },

  issueTitle: {
    color: "#FFFFFF",
    fontSize: 16,
    fontWeight: "bold",
    marginBottom: 8,
  },

  tagRow: {
    flexDirection: "row",
    gap: 9,
    marginTop: 15,
  },

  tag: {
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 8,
  },

  openDetailsText: {
    color: "#C0A9FF",
    fontSize: 12,
    fontWeight: "600",
    marginTop: 15,
  },

  filterHeading: {
    color: "#FFFFFF",
    fontSize: 13,
    fontWeight: "600",
    paddingHorizontal: 22,
    marginTop: 8,
    marginBottom: 8,
  },

  filterRow: {
    paddingHorizontal: 18,
    paddingBottom: 10,
    gap: 8,
  },

  filterChip: {
    backgroundColor: "#191A24",
    borderWidth: 1,
    borderColor: "#30313D",
    borderRadius: 20,
    paddingHorizontal: 13,
    paddingVertical: 9,
  },

  activeFilter: {
    backgroundColor: "#49317B",
    borderColor: "#865CF0",
  },

  filterText: {
    color: "#E5E5EE",
    fontSize: 11,
    fontWeight: "600",
  },

  // ISSUE DETAILS

 detailContent: {
  paddingHorizontal: 22,
  paddingTop: 25,
  paddingBottom: 120,
  flexGrow: 1,
},

  detailTitle: {
    color: "#FFFFFF",
    fontSize: 25,
    fontWeight: "bold",
    marginTop: 18,
    marginBottom: 12,
  },

  detailDescription: {
    color: "#B0B0C0",
    fontSize: 15,
    lineHeight: 24,
    marginBottom: 22,
  },

  detailCard: {
    backgroundColor: "#191A24",
    borderWidth: 1,
    borderColor: "#30313D",
    borderRadius: 15,
    padding: 20,
    marginBottom: 25,
  },

  detailLabel: {
    color: "#9999AA",
    fontSize: 13,
    marginTop: 15,
    marginBottom: 7,
  },

  detailValue: {
    color: "#FFFFFF",
    fontSize: 15,
  },

  detailStatus: {
    fontSize: 16,
    fontWeight: "bold",
  },

  commentHeader: {
    flexDirection: "row",
    justifyContent: "space-between",
    alignItems: "center",
    marginBottom: 15,
  },

  refreshText: {
    color: "#C0A9FF",
    fontSize: 13,
  },

  emptyComments: {
    color: "#9999AA",
    fontSize: 14,
    paddingVertical: 20,
  },

  commentCard: {
    backgroundColor: "#191A24",
    borderWidth: 1,
    borderColor: "#30313D",
    borderRadius: 12,
    padding: 15,
    marginBottom: 12,
  },

  commentAuthor: {
    color: "#C0A9FF",
    fontWeight: "bold",
    fontSize: 14,
    marginBottom: 8,
  },

  commentContent: {
    color: "#FFFFFF",
    fontSize: 14,
    lineHeight: 21,
  },

  commentDate: {
    color: "#77778A",
    fontSize: 11,
    marginTop: 10,
  },

commentInput: {
  backgroundColor: "#191A24",
  borderWidth: 1,
  borderColor: "#30313D",
  borderRadius: 12,
  padding: 15,
  minHeight: 110,
  color: "#FFFFFF",
  fontSize: 14,
  textAlignVertical: "top",
  marginBottom: 10,
},
});
