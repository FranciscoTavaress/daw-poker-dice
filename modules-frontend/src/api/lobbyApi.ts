
import { LobbyInput } from "../types";
import { fetchApi } from "./fetchApi";
import { getAuthHeaders } from "./userApi";

export const lobbyApi = {
    async getAllLobbies(): Promise<any[]> {
        return fetchApi<any[]>("/events");
    },

    async getLobbyDetails(eventId: number): Promise<any> {
        return fetchApi<any>(`/events/${eventId}/details`);
    },

    async createLobby(input: LobbyInput): Promise<number> {
        return fetchApi<number>("/events", {
            method: "POST",
            headers: getAuthHeaders(),
            body: JSON.stringify(input),
        });
    }
}