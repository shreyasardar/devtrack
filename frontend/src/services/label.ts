
import api from "./api";

export interface Label {
  id: number;
  name: string;
  description: string | null;
  color: string;
}

export interface CreateLabelRequest {
  name: string;
  description?: string;
  color?: string;
}

// Fetch all labels belonging to a project
export const getProjectLabels = async (
  projectId: number
): Promise<Label[]> => {
  const response = await api.get<Label[]>(
    `/projects/${projectId}/labels`
  );

  return response.data;
};

// Create a new label
export const createLabel = async (
  projectId: number,
  label: CreateLabelRequest
): Promise<Label> => {
  const response = await api.post<Label>(
    `/projects/${projectId}/labels`,
    label
  );

  return response.data;
};

// Delete a label
export const deleteLabel = async (
  projectId: number,
  labelId: number
): Promise<void> => {
  await api.delete(
    `/projects/${projectId}/labels/${labelId}`
  );
};

// Assign a label to an issue
export const assignLabel = async (
  projectId: number,
  issueId: number,
  labelId: number
): Promise<void> => {
  await api.post(
    `/projects/${projectId}/issues/${issueId}/labels/${labelId}`
  );
};

// Remove a label from an issue
export const removeLabel = async (
  projectId: number,
  issueId: number,
  labelId: number
): Promise<void> => {
  await api.delete(
    `/projects/${projectId}/issues/${issueId}/labels/${labelId}`
  );
};
