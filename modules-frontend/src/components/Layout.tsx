// Layout.tsx
import { Link, Outlet, useNavigate } from "react-router";
import { useAuth } from "../AuthContext";
import { useLobbySubscription } from "../LobbySubscriptionContext";
import "../styles/App.css";

export function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const { currentLobbyId, lobby, isMatchStarting, leaveLobbyAndUnsubscribe } = useLobbySubscription();

  const handleLogout = async () => {
    try {
      await leaveLobbyAndUnsubscribe() // se nao estiver em lobby nenhum, a funçao retorna logo
    } catch (e) {
      console.error("Error leaving lobby", e);
    } finally {
      await logout();
      navigate("/");
    }
  };

  const hasLobby = currentLobbyId !== null;
  const isFull =
    lobby && lobby.players && lobby.players.length >= lobby.maxPlayers;

  let lobbyLinkClass = "layout-nav-link";
  if (hasLobby) lobbyLinkClass += " layout-nav-link-lobby-active";
  if (hasLobby && isFull) lobbyLinkClass += " layout-nav-link-lobby-full";
  if (hasLobby && isMatchStarting)
    lobbyLinkClass += " layout-nav-link-lobby-starting";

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

            {hasLobby ? (
              <button
                type="button"
                onClick={() => navigate(`/lobby/${currentLobbyId}`)}
                className={lobbyLinkClass}
              >
                Lobby
              </button>
            ) : (
              <Link to="/create-lobby" className="layout-nav-link">
                Create Lobby
              </Link>
            )}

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
