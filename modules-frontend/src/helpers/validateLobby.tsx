
// Constantes definidas no backend
export const MIN_PLAYERS = 2;
export const MAX_PLAYERS = 6;
export const MAX_ROUNDS = 60;
export const MAX_NAME_LENGTH = 20;
export const MAX_DESC_LENGTH = 50;

export function validateLobbyName(name: string): string | null {
  if (!name || name.trim() === "") {
    return "Lobby Name cannot be empty or blank.";
  }
  
  // Kotlin: !input.first().isUpperCase()
  const firstChar = name.charAt(0);
  if (firstChar !== firstChar.toUpperCase() || !/[a-zA-Z]/.test(firstChar)) {
    return "Lobby name mMust start with a Capital letter.";
  }

  // Kotlin: input.length > 20
  if (name.length > MAX_NAME_LENGTH) {
    return `Lobby Name must be ${MAX_NAME_LENGTH} characters or fewer.`;
  }

  return null;
}

export function validateLobbyDescription(description: string): string | null {
  if (!description || description.trim() === "") {
    return "Description cannot be empty.";
  }

  // Kotlin: !input.first().isUpperCase()
  const firstChar = description.charAt(0);
  if (firstChar !== firstChar.toUpperCase() || !/[a-zA-Z]/.test(firstChar)) {
    return "Description must start with a Capital letter.";
  }

  // Kotlin: input.length > 50
  if (description.length > MAX_DESC_LENGTH) {
    return `Description is too long (max ${MAX_DESC_LENGTH} chars).`;
  }

  return null;
}

export function validateGameRules(
  expectedPlayers: number,
  rounds: number,
  initialBalance: number,
  ante: number
): string | null {
  
  // --- Expected Players ---
  if (!Number.isInteger(expectedPlayers)) return "Players must be an integer.";
  if (expectedPlayers < MIN_PLAYERS || expectedPlayers > MAX_PLAYERS) {
    return `Expected players must be between ${MIN_PLAYERS} and ${MAX_PLAYERS}.`;
  }

  // --- Rounds ---
  if (!Number.isInteger(rounds)) return "Rounds must be an integer.";
  if (rounds <= 0) return "Rounds must be positive.";
  if (rounds > MAX_ROUNDS) return `Max rounds is ${MAX_ROUNDS}.`;
  
  // Regra crítica do Kotlin: rounds % playerCount != 0
  if (rounds % expectedPlayers !== 0) {
    return `Rounds (${rounds}) must be a multiple of the player count (${expectedPlayers}).`;
  }

  // --- Ante ---
  if (ante <= 0) return "Ante must be greater than 0.";

  // --- Initial Balance ---
  if (initialBalance <= 0) return "Initial balance must be greater than 0.";
  
  // Regra lógica (Balance vs Ante) - Geralmente o balance deve cobrir pelo menos uma aposta
  if (initialBalance < ante) {
    return "Initial balance cannot be less than the Ante.";
  }

  return null;
}