import React, { useState } from "react";
import { useNavigate, useParams } from "react-router";
import { useLobbyDetails } from "../hooks/useLobbyDetails";
import { useLobbySubscription } from "../LobbySubscriptionContext";
import { ApiError } from "../utils/apiErrors";
import "../styles/lobbyView.css";

export function LobbyView() {
  const { id } = useParams<{ id: string }>();
  const { lobby, error, closedByHost } = useLobbyDetails(id);
  const { currentLobbyId, joinLobbyAndSubscribe } = useLobbySubscription();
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
  const alreadyInLobby = currentLobbyId !== null;

  const handleJoin = async () => {
    if (!id || !lobby) return;
    if (joining) return;

    setJoinError(null);
    setJoining(true);

    try {
      await joinLobbyAndSubscribe(id);
      navigate(`/lobby/${id}`);
    } catch (err) {
      if (err instanceof ApiError) {
        setJoinError(err.message);
      } else {
        setJoinError("Failed to join lobby.");
      }
      setJoining(false);
    }
  };

  return (
    <div className="lobby-view-container">
      <div className="lobby-view-card screen-fade">
        {error && !closedByHost && (
          <div className="lobby-view-error">{error}</div>
        )}

        {closedByHost ? (
          <div className="lobby-view-closed">
            <div className="lobby-view-closed-icon">!</div>
            <h2 className="lobby-view-closed-title">
              Host left the lobby
            </h2>
            <p className="lobby-view-closed-text">
              The lobby has been closed by the host.  
              You’ll need to join or create another lobby.
            </p>

            <button
              className="lobby-view-closed-btn"
              onClick={() => navigate("/")}
            >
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
                  <span className="lobby-view-players-label">
                    Players in lobby
                  </span>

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
                    className="lobby-view-join-btn"
                    disabled={isFull || joining || !lobby || alreadyInLobby}
                    onClick={handleJoin}
                  >
                    {isFull
                      ? "Lobby full"
                      : joining
                      ? "Joining..."
                      : "Join lobby"}
                  </button>
                </div>

                {joinError && (
                  <div className="lobby-view-error">
                    {joinError}
                  </div>
                )}
              </>
            )}
          </>
        )}
      </div>
    </div>
  );
}
