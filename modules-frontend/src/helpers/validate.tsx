export function validate(username: string, password: string): string | null {
  if (!username || username.trim() === "") return "Username cannot be empty."
  const firstChar = username.charAt(0);
  if (firstChar !== firstChar.toUpperCase() || !/[a-zA-Z]/.test(firstChar)) {
    return "Username must start with a Capital letter.";
  }
  if (/\d/.test(username)) {
    return "Numbers are not allowed on a username.";
  }
  if (!/^[a-zA-Z]+$/.test(username)) {
    return "Only alphabet letters allowed on a username.";
  }
  if (!password || password.trim() === "") {
    return "Password cannot be empty.";
  }
  if (password.length < 4) {
    return "Password must be at least 4 characters.";
  }
  if (!/[A-Z]/.test(password)) {
    return "Password must have at least one Capital letter.";
  }
  if (!/\d/.test(password)) {
    return "Password must have at least one Number.";
  }
  if (username.trim().length <= 3) return "Username must have at least 3 characters."
  if (password.length < 5) return "Password must have at least 5 characters."
  return null;
}