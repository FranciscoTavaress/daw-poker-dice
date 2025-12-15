import { fetchApi } from "./fetchApi";
import { getAuthHeaders } from "./userApi";

export type MatchDto = {
    matchId: string;
}

export type MatchInfo = {
    matchId: string,
    matchStatus: string,    // "started" | "completed"
    matchIsStarted: boolean,
    matchIsCompleted: boolean,

    lobbyId: string,
    lobbyName: string,

    ante: number,
    totalRounds: number,

    currRound: number | null,
    roundBet: number | null,

    players: Array<{
        name: string,
        hand: string | null,
        rank: string | null,
        balance: number,
        state: string,       // "turn" | "waiting_turn" | "already_played" | ...
        rerollsLeft: number,
    }> | null,

    message?: string | null,
}

export type ReRollInputModel = {
    holdDices: number[],
}

export const matchApi = {
   
  async startMatch(lobbyId: string): Promise<MatchDto> {
    return fetchApi<MatchDto>(`/match/lobby/${lobbyId}`, {
      method: "POST",
      headers: getAuthHeaders(),
    });
  },

  
  async startRound(matchId: string): Promise<any> {
    return fetchApi<any>(`/match/round/begin/${matchId}`, {
      method: "POST",
      headers: getAuthHeaders(),
    });
  },

  
  async completeRound(matchId: string): Promise<any> {
    return fetchApi<any>(`/match/round/complete/${matchId}`, {
      method: "POST",
      headers: getAuthHeaders(),
    });
  },

  // (roll inicial)
  async rollDice(matchId: string): Promise<any> {
    return fetchApi<any>(`/match/play/${matchId}`, {
      method: "POST",
      headers: getAuthHeaders(),
    });
  },

  // (reroll)
  async rollAgain(matchId: string, holdDices: number[]): Promise<any> {
    const body: ReRollInputModel = { holdDices };
    return fetchApi<any>(`/match/play/again/${matchId}`, {
      method: "POST",
      headers: {
        ...getAuthHeaders(),
        "Content-Type": "application/json",
      },
      body: JSON.stringify(body),
    });
  },

  // (finaliza jogada)
  async holdDices(matchId: string): Promise<any> {
    return fetchApi<any>(`/match/hold/${matchId}`, {
      method: "POST",
      headers: getAuthHeaders(),
    });
  },

  
  async getMatchInfo(matchId: string): Promise<MatchInfo> {
    return fetchApi<MatchInfo>(`/match/info/${matchId}`, {
      headers: getAuthHeaders(),
    });
  },

  // SSE URL 
  getSseUrl(matchId: string): string {
    return `/match/${matchId}/events/subscribe`;
  }
}

