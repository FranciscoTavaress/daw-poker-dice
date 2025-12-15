// API Types
export interface User {
  id: number;
  username: string;
  lobbyId: string | null
  matchId: string | null
}

export interface LobbyCreateInput {
  name: string;
  description: string;
  expectedPlayers: number;
  rounds: number;
  initialBalance: number;
  ante: number;
}

export interface LobbySummary {
  id: string;
  name: string;
  hostName: string;
  maxRounds: number;
}

export interface UserInput {
  username: string;
  password: string;
  invitationCode: string;
}

export interface TimeSlotInput {
  startTime: string;
  durationInMinutes: number;
}

export interface UserCreateTokenInputModel {
  username: string;
  password: string;
}

export interface UserCreateTokenOutputModel {
  token: string;
}

export interface Problem {
  type: string;
  title: string;
  status: number;
  detail: string;
}

