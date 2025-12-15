import React, { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router";
import { useAuth } from "../AuthContext";
import { useLobbySubscription } from "../Sse/LobbySubscriptionContext";
import { matchApi } from "../api/matchApi";
import "../styles/lobbyRoom.css";

export function LobbyRoom() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const { user, isLoading, token } = useAuth();

  const {
    lobby,
    error,
    closedByHost,
    exitLobby,
    resetFlags,
    isMatchStarting,
    markMatchStarting,
    watchLobby,
    startedMatchId,
  } = useLobbySubscription();

  const [forcedClosed, setForcedClosed] = useState(false);
  const effectiveClosed = closedByHost || forcedClosed;

  useEffect(() => {
    if (!id) return;

    // durante transição para match, não mexer
    if (isMatchStarting || startedMatchId) return;

    // se o lobby já foi fechado, não tentar re-ligar SSE
    if (effectiveClosed) return;

    // espera /me quando existe token
    if (token && isLoading) return;

    // token mas sem user => sessão inválida
    if (token && !user) {
      navigate("/login", { replace: true });
      return;
    }

    // anti-zombie: /me diz que já não estamos no lobby
    if (user && user.lobbyId == null) {
      if (user.matchId) return; // se estiver num match, o Layout trata
      setForcedClosed(true);
      return;
    }

    // se /me diz que estou noutro lobby -> volta à lista
    if (user?.lobbyId && user.lobbyId !== id) {
      navigate("/lobbies", { replace: true });
      return;
    }

    // ok: liga SSE ao lobby
    watchLobby(id);
  }, [
    id,
    token,
    isLoading,
    user,
    watchLobby,
    navigate,
    effectiveClosed,
    isMatchStarting,
    startedMatchId,
  ]);

  const [startError, setStartError] = useState<string | null>(null);

  if (!id) {
    return (
      <div className="lobby-room-container">
        <div className="lobby-room-card screen-fade">
          <div className="lobby-room-error">Invalid lobby ID.</div>
        </div>
      </div>
    );
  }

  if (token && isLoading) {
    return (
      <div className="lobby-room-container">
        <div className="lobby-room-card screen-fade">
          <div className="lobby-room-loading">Restoring session…</div>
        </div>
      </div>
    );
  }

  const playersCount = lobby?.players?.length ?? 0;
  const isFull = lobby ? playersCount >= lobby.maxPlayers : false;
  const hostInitial = lobby?.host?.charAt(0).toUpperCase() ?? "?";
  const isHost = lobby && user ? user.username === lobby.host : false;

  const handleBackHome = () => {
    // limpa flags para não ficar stuck em "starting"/warnings
    resetFlags();
    navigate("/", { replace: true });
  };

  const handleLeaveLobby = async () => {
    if (isMatchStarting) return;
    try {
      await exitLobby();
    } finally {
      navigate("/lobbies", { replace: true });
    }
  };

  const handleStartGame = async () => {
    // só host + lobby full
    if (!isHost || !lobby) return;
    if (!isFull) return;
    if (isMatchStarting) return;

    setStartError(null);
    markMatchStarting();

    try {
      await matchApi.startMatch(lobby.id);
    } catch (e: any) {
      setStartError(e?.message ?? "Failed to start match.");
      resetFlags(); // volta ao estado normal
    }
  };

  const primaryLabel = (() => {
    if (!lobby) return "Waiting…";
    if (isMatchStarting) return "Match starting...";

    if (isHost) {
      if (!isFull) return "Waiting for players…";
      return "Start game";
    }

    if (!isFull) return "Waiting for players…";
    return "Waiting for host to start…";
  })();

  const primaryDisabled = !lobby || isMatchStarting || !isHost || !isFull;

  return (
    <div className="lobby-room-container">
      <div className="lobby-room-card screen-fade">
        {error && !effectiveClosed && (
          <div className="lobby-room-error">{error}</div>
        )}

        {startError && !effectiveClosed && (
          <div className="lobby-room-error">{startError}</div>
        )}

        {effectiveClosed ? (
          <div className="lobby-room-closed">
            <div className="lobby-room-closed-icon">!</div>
            <h2 className="lobby-room-closed-title">Host left the lobby</h2>
            <p className="lobby-room-closed-text">
              This lobby has been closed by the host. You&apos;ll need to join
              or create another lobby.
            </p>

            <button className="lobby-room-closed-btn" onClick={handleBackHome}>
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

                    <p className="lobby-room-description">{lobby.description}</p>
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
                    disabled={isMatchStarting}
                    title={isMatchStarting ? "Match is starting..." : undefined}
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
