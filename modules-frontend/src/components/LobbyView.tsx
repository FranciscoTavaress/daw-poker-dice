import React, { useState } from "react";
import { useNavigate, useParams } from "react-router";
import { useLobbyDetails } from "../hooks/useLobbyDetails";
import { useLobbySubscription } from "../Sse/LobbySubscriptionContext";
import { ApiError } from "../utils/apiErrors";
import "../styles/lobbyView.css";
import { useAuth } from "../AuthContext";

export function LobbyView() {
  const { user } = useAuth();
  const { id } = useParams<{ id: string }>();

  const { lobby, error, closedByHost } = useLobbyDetails(id);
  const { lobbyId, enterLobby } = useLobbySubscription();

  const navigate = useNavigate();

  const [joining, setJoining] = useState(false);
  const [joinError, setJoinError] = useState<string | null>(null);

  if (!id) {
    return (
      <div className="lobby-view-container">
        <div className="lobby-view-card screen-fade">
          <div className="lobby-view-error">Invalid lobby ID.</div>
        </div>
      </div>
    );
  }

  const playersCount = lobby?.players?.length ?? 0;
  const isFull = lobby ? playersCount >= lobby.maxPlayers : false;
  const hostInitial = lobby?.host?.charAt(0).toUpperCase() ?? "?";

  // aqui a regra é: se tiver lobbyId no context OU user.lobbyId no /me -> não pode entrar noutro
  const alreadyInLobby = (lobbyId ?? user?.lobbyId) !== null;

  const isHost = !!lobby && !!user && lobby.host === user.username;
  const showClosedByHost = closedByHost && !!user && !isHost;

  const goHome = () => navigate("/");
  const goLobby = () => navigate(`/lobby/${id}`);

  const handleJoin = async () => {
    if (!lobby) return;
    if (joining) return;

    setJoinError(null);
    setJoining(true);

    try {
      await enterLobby(id);
      goLobby();
    } catch (err) {
      if (err instanceof ApiError) setJoinError(err.message);
      else setJoinError("Failed to join lobby.");
    } finally {
      setJoining(false);
    }
  };

  return (
    <div className="lobby-view-container">
      <div className="lobby-view-card screen-fade">
        {error && !showClosedByHost && <div className="lobby-view-error">{error}</div>}

        {showClosedByHost ? (
          <div className="lobby-view-closed">
            <div className="lobby-view-closed-icon">!</div>
            <h2 className="lobby-view-closed-title">Host left the lobby</h2>
            <p className="lobby-view-closed-text">
              The lobby has been closed by the host. You&apos;ll need to join or
              create another lobby.
            </p>

            <button className="lobby-view-closed-btn" onClick={goHome}>
              Back to Home
            </button>
          </div>
        ) : (
          <>
            {!lobby && !error && (
              <div className="lobby-view-loading">Loading lobby info…</div>
            )}

            {lobby && (
              <>
                <div className="lobby-view-header">
                  <div className="lobby-view-avatar">
                    <span>{hostInitial}</span>
                  </div>

                  <div className="lobby-view-header-text">
                    <h2 className="lobby-view-title">{lobby.name}</h2>
                    <p className="lobby-view-subtitle">
                      Hosted by <span>{lobby.host}</span>
                    </p>
                  </div>
                </div>

                <p className="lobby-view-description">{lobby.description}</p>

                <div className="lobby-view-meta-grid">
                  <div className="lobby-view-meta">
                    <span className="label">Players</span>
                    <span className="value">
                      {playersCount} / {lobby.maxPlayers}
                    </span>
                  </div>

                  <div className="lobby-view-meta">
                    <span className="label">Rounds</span>
                    <span className="value">{lobby.maxRounds}</span>
                  </div>

                  <div className="lobby-view-meta">
                    <span className="label">Ante</span>
                    <span className="value">{lobby.ante}</span>
                  </div>

                  <div className="lobby-view-meta">
                    <span className="label">Initial Balance</span>
                    <span className="value">{lobby.initialBalance}</span>
                  </div>
                </div>

                <div className="lobby-view-players-section">
                  <span className="lobby-view-players-label">Players in lobby</span>

                  <div className="lobby-view-players-list">
                    {lobby.players?.map((p) => (
                      <span key={p} className="lobby-view-player-pill">
                        {p}
                      </span>
                    ))}
                  </div>
                </div>

                <div className="lobby-view-footer">
                  <button
                    type="button"
                    className="lobby-view-join-btn"
                    disabled={isFull || joining || !lobby || alreadyInLobby}
                    onClick={handleJoin}
                  >
                    {isFull
                      ? "Lobby full"
                      : joining
                      ? "Joining..."
                      : alreadyInLobby
                      ? "Already in a lobby"
                      : "Join lobby"}
                  </button>
                </div>

                {joinError && <div className="lobby-view-error">{joinError}</div>}
              </>
            )}
          </>
        )}
      </div>
    </div>
  );
}
