
import api from "./api";

export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  userId: number;
  name: string;
  email: string;
  role: string;
}

export const login = async (
  credentials: LoginRequest
): Promise<AuthResponse> => {
  const response = await api.post<AuthResponse>(
    "/auth/login",
    credentials
  );

  const authData = response.data;

  sessionStorage.setItem("token", authData.token);
  sessionStorage.setItem("user", JSON.stringify({
    userId: authData.userId,
    name: authData.name,
    email: authData.email,
    role: authData.role,
  }));

  return authData;
};

export const logout = () => {
  sessionStorage.removeItem("token");
  sessionStorage.removeItem("user");
};

export const getCurrentUser = () => {
  const user = sessionStorage.getItem("user");

  return user ? JSON.parse(user) : null;
};
