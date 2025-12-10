// LobbyRoom.tsx
import React from "react";
import { useNavigate, useParams } from "react-router";
import { useAuth } from "../AuthContext";
import { useLobbySubscription } from "../LobbySubscriptionContext";
import "../styles/lobbyRoom.css";

export function LobbyRoom() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { user } = useAuth();

  const {
    lobby,
    error,
    closedByHost,
    leaveLobbyAndUnsubscribe,
    markMatchStarting
  } = useLobbySubscription();

  // Segurança extra: se não houver id na URL
  if (!id) {
    return (
      <div className="lobby-room-container">
        <div className="lobby-room-card screen-fade">
          <div className="lobby-room-error">Invalid lobby ID.</div>
        </div>
      </div>
    );
  }

  const playersCount = lobby?.players?.length ?? 0;
  const isFull = lobby ? playersCount >= lobby.maxPlayers : false;
  const hostInitial = lobby?.host?.charAt(0).toUpperCase() ?? "?";
  const isHost = lobby && user ? user.username === lobby.host : false;

  const handleBackHome = () => {
    navigate("/");
  };

  const handleLeaveLobby = async () => {
    try {
      await leaveLobbyAndUnsubscribe();
    } finally {
      navigate("/lobbies");
    }
  };

  const handleStartGame = () => {
    if (!isHost || !lobby) return;
    
    markMatchStarting();
    console.log("Start game clicked by host");
    // TODO (quando tiveres backend pronto):
    // await lobbyApi.startMatch(lobby.id);
    // navigate(`/match/${...}`);
  };

  const primaryLabel = (() => {
    if (!lobby) return "Waiting…";

    if (isHost) {
      if (!isFull) return "Waiting for players…";
      return "Start game";
    }

    if (!isFull) return "Waiting for players…";
    return "Waiting for host to start…";
  })();

  const primaryDisabled = !lobby || !isHost || !isFull;

  return (
    <div className="lobby-room-container">
      <div className="lobby-room-card screen-fade">
        {error && !closedByHost && (
          <div className="lobby-room-error">{error}</div>
        )}

        {closedByHost ? (
          <div className="lobby-room-closed">
            <div className="lobby-room-closed-icon">!</div>
            <h2 className="lobby-room-closed-title">Host left the lobby</h2>
            <p className="lobby-room-closed-text">
              This lobby has been closed by the host.
              You&apos;ll need to join or create another lobby.
            </p>

            <button
              className="lobby-room-closed-btn"
              onClick={handleBackHome}
            >
              Back to Home
            </button>
          </div>
        ) : (
          <>
            {!lobby && !error && (
              <div className="lobby-room-loading">Loading lobby…</div>
            )}

            {lobby && (
              <>
                <div className="lobby-room-header">
                  <div className="lobby-room-avatar">
                    <span>{hostInitial}</span>
                  </div>

                  <div className="lobby-room-header-main">
                    <h2 className="lobby-room-title">{lobby.name}</h2>
                    <p className="lobby-room-subtitle">
                      Hosted by <span>{lobby.host}</span>
                    </p>
                  </div>

                  <div className="lobby-room-code">
                    <span className="label">Lobby ID</span>
                    <span className="value">
                      {id.substring(0, 8).toUpperCase()}
                    </span>
                  </div>
                </div>

                <div className="lobby-room-grid">
                  <div className="lobby-room-panel">
                    <h3 className="panel-title">Game settings</h3>

                    <div className="lobby-room-meta-list">
                      <div className="meta-row">
                        <span className="label">Players</span>
                        <span className="value">
                          {playersCount} / {lobby.maxPlayers}
                          {isFull && <span className="pill danger">Full</span>}
                        </span>
                      </div>

                      <div className="meta-row">
                        <span className="label">Rounds</span>
                        <span className="value">{lobby.maxRounds}</span>
                      </div>

                      <div className="meta-row">
                        <span className="label">Initial balance</span>
                        <span className="value">{lobby.initialBalance}</span>
                      </div>

                      <div className="meta-row">
                        <span className="label">Ante</span>
                        <span className="value">{lobby.ante}</span>
                      </div>
                    </div>

                    <p className="lobby-room-description">
                      {lobby.description}
                    </p>
                  </div>

                  <div className="lobby-room-panel">
                    <h3 className="panel-title">Players in lobby</h3>

                    <div className="lobby-room-players">
                      {lobby.players && lobby.players.length > 0 ? (
                        lobby.players.map((p) => (
                          <div key={p} className="player-pill">
                            <div className="player-avatar">
                              {p.charAt(0).toUpperCase()}
                            </div>
                            <span className="player-name">{p}</span>
                          </div>
                        ))
                      ) : (
                        <span className="lobby-room-empty">
                          Waiting for players to join…
                        </span>
                      )}
                    </div>
                  </div>
                </div>

                <div className="lobby-room-footer">
                  <button
                    className="lobby-room-leave-btn"
                    type="button"
                    onClick={handleLeaveLobby}
                  >
                    Leave lobby
                  </button>

                  <button
                    className="lobby-room-primary-btn"
                    type="button"
                    disabled={primaryDisabled}
                    onClick={isHost ? handleStartGame : undefined}
                  >
                    {primaryLabel}
                  </button>
                </div>
              </>
            )}
          </>
        )}
      </div>
    </div>
  );
}
