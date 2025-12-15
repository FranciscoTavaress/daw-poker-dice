import React, { useEffect, useRef } from "react";
import { Link, Outlet, useNavigate, useLocation } from "react-router";
import { useAuth } from "../AuthContext";
import { useLobbySubscription } from "../Sse/LobbySubscriptionContext";
import "../styles/App.css";

export function Layout() {
  const { user, logout, isLoading } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const {
    lobbyId,
    lobby,
    isMatchStarting,
    closedByHost,
    navWarnActive,
    triggerNavWarn,

    startedMatchId,
    clearStartedMatchId,
    closeLobbyStream,
    resetFlags,
    resetAll,
    exitLobby,

    watchLobby,
  } = useLobbySubscription();

  const isOnLobbyRoom = location.pathname.startsWith("/lobby/");
  const isOnMatch = location.pathname.startsWith("/match/");

  // para detetar mudança false -> true (e não spammar warning)
  const prevClosedByHostRef = useRef(false);

  useEffect(() => {
    const prev = prevClosedByHostRef.current;

    // só dispara quando closedByHost muda de false -> true
    if (!prev && closedByHost && !isOnLobbyRoom && user) {
      triggerNavWarn();
    }

    prevClosedByHostRef.current = closedByHost;
  }, [closedByHost, isOnLobbyRoom, triggerNavWarn, user]);

  useEffect(() => {
    // espera /me acabar
    if (isLoading) return;
    if (!user) return;

    // durante transição para match, não mexer em SSE/redirects
    if (isMatchStarting || startedMatchId) return;

    // se o /me diz que estamos num lobby, garantir que estamos a ver esse lobby no context
    if (user.lobbyId && lobbyId !== user.lobbyId) {
      watchLobby(user.lobbyId);
    }

    // se o /me diz que NÃO estamos em lobby mas o context ainda tem lobbyId -> fechar SSE
    if (!user.lobbyId && lobbyId) {
      closeLobbyStream();
    }

    // anti-zombie: se estamos num match (e não estamos em lobby) -> ir para o match
    if (user.matchId && !isOnMatch && !user.lobbyId) {
      navigate(`/match/${user.matchId}/begin`, { replace: true });
    }
  }, [
    user,
    isLoading,
    lobbyId,
    watchLobby,
    closeLobbyStream,
    isMatchStarting,
    startedMatchId,
    isOnMatch,
    navigate,
  ]);

  useEffect(() => {
    if (!startedMatchId) return;

    // dá tempo para mostrar "Match starting..."
    const tid = window.setTimeout(() => {
      navigate(`/match/${startedMatchId}/begin`);

      // matar SSE do lobby (agora manda o match)
      closeLobbyStream();
      clearStartedMatchId();
      resetFlags();
    }, 5000);

    return () => window.clearTimeout(tid);
  }, [startedMatchId, navigate, closeLobbyStream, clearStartedMatchId, resetFlags]);

  const handleLogout = async () => {
    // evitar logout a meio da transição
    if (isMatchStarting) return;

    try {
      // se estava num lobby, sair primeiro
      if (lobbyId) await exitLobby();
    } finally {
      // limpar estados locais + token
      resetAll();
      await logout();
      navigate("/", { replace: true });
    }
  };

  const hasLobby = user != null && lobbyId !== null;
  const showLobbyButton = user != null && (hasLobby || navWarnActive);
  const lobbyIdToGo = lobbyId ?? user?.lobbyId;

  const isFull =
    lobby != null &&
    lobby.players != null &&
    lobby.players.length >= lobby.maxPlayers;

  let lobbyLinkClass = "layout-nav-link";
  if (hasLobby) lobbyLinkClass += " layout-nav-link-lobby-active";
  if (hasLobby && isFull) lobbyLinkClass += " layout-nav-link-lobby-full";
  if (hasLobby && isMatchStarting) lobbyLinkClass += " layout-nav-link-lobby-starting";
  if (navWarnActive) lobbyLinkClass += " layout-nav-link-lobby-warning";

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

            {showLobbyButton ? (
              <button
                type="button"
                className={lobbyLinkClass}
                disabled={navWarnActive}
                onClick={() => {
                  if (navWarnActive) return;
                  if (lobbyIdToGo) navigate(`/lobby/${lobbyIdToGo}`);
                }}
              >
                Lobby{navWarnActive ? " (!)" : ""}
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
              <button
                onClick={handleLogout}
                className="layout-logout-btn"
                disabled={isMatchStarting}
                title={isMatchStarting ? "Match starting..." : ""}
              >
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
