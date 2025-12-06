// API Types
export interface User {
  id: number;
  username: string;
  password: string;
}

export interface Lobby {
  id: number;
  title: string;
  description: string;
  organizer: User;
  selectionType: "SINGLE" | "MULTIPLE";
}

export interface TimeSlot {
  id: number;
  eventId: number;
  startTime: string;
  durationInMinutes: number;
  owner?: User | null;
}

export interface Participant {
  id: number;
  user: User;
  slot: TimeSlot;
}

export interface UserInput {
  username: string;
  password: string;
}

export interface LobbyInput {
  title: string;
  description: string;
  selectionType: "SINGLE" | "MULTIPLE";
}

export interface TimeSlotInput {
  startTime: string;
  durationInMinutes: number;
}

export interface UserCreateTokenInputModel {
  email: string;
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

export interface EventDetails {
  event: Event;
  timeSlots: TimeSlot[];
  participantsBySlot: { [key: number]: Participant[] };
}
