const errorMap: Record<string, string> = {
  // --- User / Auth Errors ---
  "USER_ALREADY_EXISTS": "This username is already taken.",
  "INSECURE_PASSWORD": "Password is too weak. It must be at least 8 characters.",
  "INVALID_INVITATION_CODE": "The invitation code provided is invalid.",
  "INVITATION_CODE_ALREADY_USED": "This invitation code has already been used.",
  "INVITATION_CODE_EXPIRED": "This invitation code has expired.",
  "USER_OR_PASSWORD_INVALID": "Invalid username or password.",
  "TOKEN_NOT_FOUND": "Session expired or invalid.",
  "USER_NOT_FOUND": "User not found.",

  // --- Lobby Errors ---
  "LOBBY_ALREADY_EXISTS": "A lobby with this ID already exists.",
  "LOBBY_NAME_ALREADY_EXISTS": "A lobby with this name already exists.",
  "LOBBY_IS_FULL": "This lobby is currently full.",
  "LOBBY_NOT_FOUND": "Lobby not found.",
  "USER_ALREADY_IN_LOBBY": "You are already in a lobby.",
  "CANNOT_LEAVE_DURING_MATCH": "You cannot leave the lobby while a match is ongoing.",

  // --- Match Errors ---
  "NOT_PLAYER_TURN": "It is not your turn to play.",
  "ALREADY_ROLLED_DICE": "You have already rolled the dice.",
  "MATCH_ALREADY_FINISHED": "The match has already finished.",
  "NO_ACTIVE_ROUND": "There is no active round currently.",
  
  // --- Defaults ---
  "default": "An unexpected error occurred. Please try again."
};

export function getErrorDescription(errorCode: string): string {
  return errorMap[errorCode] || errorMap["default"];
}

export class ApiError extends Error {
    constructor(public status: number, message: string) {
        super(message);
    }
}

