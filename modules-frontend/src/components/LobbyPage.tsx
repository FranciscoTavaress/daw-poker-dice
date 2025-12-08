import { useEffect, useReducer, useState } from "react";
import { useNavigate, useParams } from "react-router";
import { LobbyDetails } from "../types";
import { lobbyApi } from "../api/lobbyApi";
import { useAuth } from "../AuthContext";
import { ApiError } from "../utils/apiErrors";
import "../styles/lobby.css";

type LobbyViewState = {
  lobby: LobbyDetails | null;
  loading: boolean;
  error?: string;
};

type LobbyViewAction =
  | { type: "load-start" }
  | { type: "load-success"; lobby: LobbyDetails }
  | { type: "load-error"; message: string };

function lobbyViewReducer(
  state: LobbyViewState,
  action: LobbyViewAction,
): LobbyViewState {
  switch (action.type) {
    case "load-start":
      return { ...state, loading: true, error: undefined };
    case "load-success":
      return { lobby: action.lobby, loading: false, error: undefined };
    case "load-error":
      return { ...state, loading: false, error: action.message };
    default:
      return state;
  }
}

const initialLobbyViewState: LobbyViewState = {
  lobby: null,
  loading: true,
};

export function LobbyPage() {
  const { lobbyId } = useParams();
  const navigate = useNavigate();

  const [state, dispatch] = useReducer(
    lobbyViewReducer,
    initialLobbyViewState,
  );
  const [leaving, setLeaving] = useState(false);

  // Função que faz o GET ao backend
  const loadLobby = async () => {
    if (!lobbyId) return;
    dispatch({ type: "load-start" });
    try {
      const data = await lobbyApi.getLobby(lobbyId);
      dispatch({ type: "load-success", lobby: data });
    } catch (err) {
      if (err instanceof ApiError) {
        dispatch({ type: "load-error", message: err.message });
      } else {
        dispatch({
          type: "load-error",
          message: "Failed to load lobby",
        });
      }
    }
  };

  useEffect(() => {
    loadLobby();
    // futuramente com SSE
  }, [lobbyId]);

  const handleLeave = async () => {
    if (!lobbyId) return;
    setLeaving(true);
    try {
      await lobbyApi.leaveLobby(lobbyId);
      navigate("/lobbies");
    } catch (err) {
      console.error("Failed to leave lobby", err);
      setLeaving(false);
    }
  };

  const { lobby, loading, error } = state;

  if (loading) {
    return (
      <div className="lobby-container">
        <div className="lobby-card">
          <h2>Loading lobby...</h2>
        </div>
      </div>
    );
  }

  if (error || !lobby) {
    return (
      <div className="lobby-container">
        <div className="lobby-card">
          <h2>Lobby</h2>
          <p className="lobby-error">{error ?? "Lobby not found."}</p>
        </div>
      </div>
    );
  }

  const isHost = user.username === lobby.hostUsername;
  const playersCount = lobby.players.length;
  const isFull = playersCount >= lobby.expectedPlayers;

  let bannerText = "Waiting for players...";
  if (lobby.state === "started") bannerText = "Match in progress";
  else if (lobby.state === "closed") bannerText = "Lobby closed";
  else if (isFull && lobby.state !== "started") bannerText = "Ready to start!";

  const canStart = isHost && isFull && lobby.state === "waiting";

  return (
    <div className="lobby-container">
      <div className="lobby-card">
        {/* Banner topo */}
        <div className="lobby-banner">
          <h2>{bannerText}</h2>
        </div>

        {/* Header: nome + host */}
        <div className="lobby-header-row">
          <div>
            <h3 className="lobby-name">{lobby.name}</h3>
            <p className="lobby-description">{lobby.description}</p>
          </div>
          <div className="lobby-meta">
            <p>
              <span className="lobby-label">Host:</span>{" "}
              <span className="lobby-host">👑 {lobby.hostUsername}</span>
            </p>
            <p>
              <span className="lobby-label">Players:</span>{" "}
              {playersCount}/{lobby.expectedPlayers}
            </p>
          </div>
        </div>

        {/* Detalhes numéricos */}
        <div className="lobby-stats">
          <div className="lobby-stat">
            <span className="lobby-stat-label">Rounds</span>
            <span className="lobby-stat-value">{lobby.rounds}</span>
          </div>
          <div className="lobby-stat">
            <span className="lobby-stat-label">Initial Balance</span>
            <span className="lobby-stat-value">{lobby.initialBalance}</span>
          </div>
          <div className="lobby-stat">
            <span className="lobby-stat-label">Ante</span>
            <span className="lobby-stat-value">{lobby.ante}</span>
          </div>
          <div className="lobby-stat">
            <span className="lobby-stat-label">State</span>
            <span className="lobby-stat-value">{lobby.state}</span>
          </div>
        </div>

        {/* Lista de players */}
        <div className="lobby-players-section">
          <h4>Players</h4>
          <ul className="lobby-players-list">
            {lobby.players.map((p) => (
              <li key={p.username} className="lobby-player-item">
                <div className="lobby-player-main">
                  <span className="lobby-player-name">
                    {p.username === lobby.hostUsername && "👑 "}
                    {p.username}
                  </span>
                  {p.username === user.username && (
                    <span className="lobby-you-pill">You</span>
                  )}
                </div>
                <div className="lobby-player-meta">
                  <span
                    className={`lobby-player-state lobby-player-state-${p.state}`}
                  >
                    {p.state}
                  </span>
                  <span className="lobby-player-balance">
                    💰 {p.balance}
                  </span>
                </div>
              </li>
            ))}
          </ul>
        </div>

        {/* Botões em baixo */}
        <div className="lobby-actions-row">
          <button
            className="lobby-leave-btn"
            onClick={handleLeave}
            disabled={leaving}
          >
            {leaving ? "Leaving..." : "Leave Lobby"}
          </button>

          <button
            className="lobby-start-btn"
            disabled={!canStart}
            // TODO: start match no futuro
          >
            {isHost ? "Start Match" : "Waiting for host"}
          </button>
        </div>
      </div>
    </div>
  );
}
