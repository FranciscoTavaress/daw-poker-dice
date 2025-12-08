
import { LobbyCreateInput } from "../types";
import { fetchApi } from "./fetchApi";
import { getAuthHeaders } from "./userApi";

type LobbyCreateOutput = {
    lobbyId: string;
}



export const lobbyApi = {
    async getAllLobbies(): Promise<any[]> {
        return fetchApi<any[]>("/events");
    },

    async getLobbyDetails(eventId: number): Promise<any> {
        return fetchApi<any>(`/events/${eventId}/details`);
    },

    async createLobby(input: LobbyCreateInput): Promise<string> {
        const result = await fetchApi<LobbyCreateOutput>("/create", {
            method: "POST",
            headers: getAuthHeaders(),
            body: JSON.stringify(input),
        });

        return result.lobbyId;
    }
}