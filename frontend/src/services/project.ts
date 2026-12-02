
import api from "./api";

export interface Project {
  id: number;
  name: string;
  description: string;
  createdAt: string;
  githubOwner?: string;
  githubRepo?: string;
  githubUrl?: string;
  githubDefaultBranch?: string;
}

export interface CreateProjectRequest {
  name: string;
  description: string;
}

export const getProjects = async (): Promise<Project[]> => {
  const response = await api.get<Project[]>("/projects");
  return response.data;
};

export const getProject = async (projectId: number): Promise<Project> => {
  const response = await api.get<Project>(`/projects/${projectId}`);
  return response.data;
};

export const createProject = async (
  project: CreateProjectRequest
): Promise<Project> => {
  const response = await api.post<Project>("/projects", project);
  return response.data;
};
