
import api from "./api";
import type { Label } from "./label";

export interface Issue {
  id: number;
  title: string;
  description: string;
  status: "OPEN" | "IN_PROGRESS" | "DONE";
  priority: "LOW" | "MEDIUM" | "HIGH" | "CRITICAL";
  projectId: number;
  assigneeId?: number | null;
  assigneeName?: string | null;
  createdAt: string;
  labels: Label[];
}

export interface CreateIssueRequest {
  title: string;
  description: string;
  priority: "LOW" | "MEDIUM" | "HIGH" | "CRITICAL";
}

export interface UpdateIssueRequest {
  title: string;
  description: string;
  priority: "LOW" | "MEDIUM" | "HIGH" | "CRITICAL";
}

interface IssuePage {
  content: Issue[];
}

// Fetch all issues belonging to a project
export const getProjectIssues = async (
  projectId: number
): Promise<Issue[]> => {
  const response = await api.get<Issue[] | IssuePage>(
    `/projects/${projectId}/issues`
  );

  const data = response.data;
  return Array.isArray(data) ? data : data.content ?? [];
};

// Create a new issue
export const createIssue = async (
  projectId: number,
  issue: CreateIssueRequest
): Promise<Issue> => {
  const response = await api.post<Issue>(
    `/projects/${projectId}/issues`,
    issue
  );

  return response.data;
};

// Update issue status
export const updateIssueStatus = async (
  projectId: number,
  issueId: number,
  status: "OPEN" | "IN_PROGRESS" | "DONE"
): Promise<Issue> => {
  const response = await api.patch<Issue>(
    `/projects/${projectId}/issues/${issueId}/status`,
    { status }
  );

  return response.data;
};

// Update issue details
export const updateIssue = async (
  projectId: number,
  issueId: number,
  issue: UpdateIssueRequest
): Promise<Issue> => {
  const response = await api.put<Issue>(
    `/projects/${projectId}/issues/${issueId}`,
    issue
  );

  return response.data;
};


export const deleteIssue = async (
  projectId: number,
  issueId: number
): Promise<void> => {
  await api.delete(
    `/projects/${projectId}/issues/${issueId}`
  );
};

