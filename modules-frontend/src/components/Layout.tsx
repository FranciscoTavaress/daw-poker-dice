import { Link, Outlet, useNavigate } from "react-router";
import { useAuth } from "../AuthContext";
import "../styles/App.css";

export function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async() => {
    await logout();
    navigate("/");
  };

  return (
    <div className="layout-container">
      <nav className="layout-nav">
        <div className="layout-nav-left">
          <Link to="/" className="layout-logo">
            <span className="layout-logo-dice">🎲</span>
            <span className="layout-logo-text">Chelas Poker Dice</span>
          </Link>
          <div className="layout-nav-links">
            <Link to="/lobbies" className="layout-nav-link">
              Lobbies
            </Link>
            <Link to="/create-lobby" className="layout-nav-link">
              Create Lobby
            </Link>
            <Link to="/invitation" className="layout-nav-link">
              Invitation
            </Link>
          </div>
        </div>
        <div className="layout-nav-right">
          {user ? (
            <>
              <Link to="/me" className="layout-nav-link">
                {user.username}
              </Link>
              <button onClick={handleLogout} className="layout-logout-btn">
                Logout
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="layout-nav-link">
                Login
              </Link>
              <Link to="/register" className="layout-nav-link">
                Register
              </Link>
            </>
          )}
        </div>
      </nav>
      <main className="layout-main">
        <Outlet />
      </main>
    </div>
  );
}
