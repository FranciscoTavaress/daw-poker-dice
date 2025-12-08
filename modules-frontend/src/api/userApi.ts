import { UserInput, UserCreateTokenInputModel,UserCreateTokenOutputModel} from "../types";
import { ApiError } from "../utils/apiErrors";
import { getErrorDescription } from "../utils/errorDescriptions";
import { fetchApi } from "./fetchApi";

const API_BASE_URL = "/chelas-poker-dice";


// ATENÇAO!!! -> por agora estamos apenas a criar superusers, ou seja, nao esta implementado o invitation
export function getAuthHeaders(): HeadersInit {
  const token = localStorage.getItem("token");
  return token ? { Authorization: `Bearer ${token}` } : {};
}

export const userApi = {
 async createUser(input: UserInput): Promise<string> {
    const response = await fetch(`${API_BASE_URL}/users`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        username: input.username,
        password: input.password,
        invitationCode: input.invitationCode
      }),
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



   async createInvitation(token: string): Promise<string> {
    const response = await fetch(`${API_BASE_URL}/users/invitation`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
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

    const data = await response.json();

    if (!data.invitationCode) {
      throw new ApiError(
        500,
        "Backend did not return an invitation code."
      );
    }

    return data.invitationCode;
  },



  async createToken(
    input: UserCreateTokenInputModel
  ): Promise<UserCreateTokenOutputModel> {
    return fetchApi<UserCreateTokenOutputModel>("/users/login", {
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
