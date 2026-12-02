
import api from "./api";

export interface Comment {
  id: number;
  content: string;
  issueId: number;
  userId: number;
  userName: string;
  createdAt: string;
}

export interface CommentRequest {
  content: string;
}

export const getIssueComments = async (
  projectId: number,
  issueId: number
): Promise<Comment[]> => {
  const response = await api.get<Comment[]>(
    `/projects/${projectId}/issues/${issueId}/comments`
  );
  return response.data;
};

export const createComment = async (
  projectId: number,
  issueId: number,
  request: CommentRequest
): Promise<Comment> => {
  const response = await api.post<Comment>(
    `/projects/${projectId}/issues/${issueId}/comments`,
    request
  );
  return response.data;
};

export const updateComment = async (
  projectId: number,
  issueId: number,
  commentId: number,
  request: CommentRequest
): Promise<Comment> => {
  const response = await api.put<Comment>(
    `/projects/${projectId}/issues/${issueId}/comments/${commentId}`,
    request
  );
  return response.data;
};

export const deleteComment = async (
  projectId: number,
  issueId: number,
  commentId: number
): Promise<void> => {
  await api.delete(
    `/projects/${projectId}/issues/${issueId}/comments/${commentId}`
  );
};
