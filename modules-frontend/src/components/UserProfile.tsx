import { useAuth } from "../AuthContext";
import "../styles/userProfile.css";

export function UserProfile() {
  const { user, isLoading } = useAuth()

  if (isLoading) {
    return (
      <div className="user-profile-container">
        <div className="user-profile-loading">Loading profile…</div>
      </div>
    );
  }

  const initial = user?.username.charAt(0).toUpperCase();

  
  return (
    <div className="user-profile-container">
      <div className="user-profile-card">
        <div className="user-profile-header">
          <div className="user-avatar-glow">
            <span>{initial}</span>
          </div>
          <div>
            <h2 className="user-profile-title">My Profile</h2>
            <p className="user-profile-subtitle">
              Welcome back, <span className="user-highlight">{user?.username}</span>!
            </p>
          </div>
        </div>

        <div className="user-profile-divider" />

        <div className="user-profile-grid">
          <div className="user-profile-field">
            <span className="field-label">Player ID</span>
            <span className="field-value">#{user?.id}</span>
          </div>

          <div className="user-profile-field">
            <span className="field-label">Username</span>
            <span className="field-value">{user?.username}</span>
          </div>
        </div>

        <p className="user-profile-hint">
          Soon: wins, losses, biggest pot and other spicy stats.
        </p>
      </div>
    </div>
  );
}
