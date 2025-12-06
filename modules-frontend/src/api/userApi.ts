import { UserInput, UserCreateTokenInputModel,UserCreateTokenOutputModel} from "../types";
import { ApiError } from "../utils/apiErrors";
import { getErrorDescription } from "../utils/errorDescriptions";
import { fetchApi } from "./fetchApi";

const API_BASE_URL = "/chelas-poker-dice";

export function getAuthHeaders(): HeadersInit {
  const token = localStorage.getItem("token");
  return token ? { Authorization: `Bearer ${token}` } : {};
}

export const userApi = {
 async createUser(input: UserInput): Promise<string> {
    const response = await fetch(`${API_BASE_URL}/users`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(input),
    });

    if (!response.ok) {
      const error = await response
        .json()
        .catch(() => ({ title: "Unknown error" }));
      const errorMessage = error.title
        ? getErrorDescription(error.title)
        : response.statusText;
      throw new ApiError(response.status, errorMessage);
    }

    return response.headers.get("Location") || "";
  },

  async createToken(
    input: UserCreateTokenInputModel
  ): Promise<UserCreateTokenOutputModel> {
    return fetchApi<UserCreateTokenOutputModel>("/users/token", {
      method: "POST",
      body: JSON.stringify(input),
    });
  },

  async logout(): Promise<void> {
    return fetchApi<void>("/logout", {
      method: "POST",
      headers: getAuthHeaders(),
    });
  },

  async getMe(): Promise<any> {
    return fetchApi<any>("/me", {
      headers: getAuthHeaders(),
    });
  }
}
