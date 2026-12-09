import api from "./api";

export interface GitCommit {
  id: number;
  commitHash: string;
  message: string;
  authorName: string | null;
  authorEmail: string | null;
  commitUrl: string;
  committedAt: string;
  projectId: number;
  issueId: number;
}

export const getProjectCommits = async (
  projectId: number
): Promise<GitCommit[]> => {
  const response = await api.get<GitCommit[]>(
    `/projects/${projectId}/commits`
  );

  return response.data;
};