import React, { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router";
import { matchApi } from "../api/matchApi";
import { useMatchSubscription } from "../Sse/MatchSubscriptionContext";
import { useAuth } from "../AuthContext";
import "../styles/beginRound.css";

function isExcluded(state: string | null | undefined) {
  return String(state ?? "").toLowerCase() === "excluded";
}

function isRoundActive(players: any[] | null | undefined): boolean {
  if (!players) return false;
  return players.some((p) => {
    const s = String(p.state ?? "").toLowerCase();
    return s === "turn" || s === "waiting_turn";
  });
}

export function BeginRoundPage() {
  const { matchId } = useParams<{ matchId: string }>();
  const navigate = useNavigate();
  const { match, isConnected, isSyncing } = useMatchSubscription();
  const { user } = useAuth();

  const [starting, setStarting] = useState(false);
  const [infoMsg, setInfoMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  // só deixa interagir quando SSE está ligado e já temos snapshot consistente
  const canInteract = useMemo(
    () => isConnected && !isSyncing,
    [isConnected, isSyncing]
  );

  const players = match?.players ?? null;
  const hasPlayers = Array.isArray(players) && players.length > 0;
  const myName = user?.username ?? null;

  const roundActive = useMemo(() => isRoundActive(players), [players]);

  useEffect(() => {
    if (!matchId) return;
    if (!match) return;

    // quando a ronda fica ativa no servidor, toda a gente é redirecionada via estado/SSE
    if (roundActive) {
      navigate(`/match/${matchId}/round`, { replace: true });
    }
  }, [matchId, match, roundActive, navigate]);

  const handleBegin = async () => {
    if (!matchId) return;
    if (!canInteract) return;
    if (starting) return;

    setErr(null);
    setInfoMsg(null);
    setStarting(true);

    try {
      // no nosso modelo, qualquer jogador pode pedir para começar a ronda
      // a navegação NÃO acontece aqui: acontece quando o estado mudar via SSE
      await matchApi.startRound(matchId);
    } catch (e: any) {
      setInfoMsg("Waiting for the round to start…");
      setStarting(false);

      const msg = e?.message ?? null;
      if (msg && /limit|finished|already|not enough/i.test(msg)) {
        setErr(msg);
      }
      return;
    }

    // deixa o botão em "Starting…" até o SSE mudar para roundActive
    // (quando isso acontecer, o useEffect acima redireciona)
  };

  const roundLabelLeft = useMemo(() => {
    if (!match) return "-";
    const current = match.currRound ?? 0;
    const next = current + 1;
    return `${next} / ${match.totalRounds}`;
  }, [match]);

  const StartButton = ({ label }: { label: string }) => (
    <button
      className="begin-btn begin-btn--big begin-btn--start"
      disabled={!canInteract || starting}
      onClick={handleBegin}
      title={!canInteract ? "Syncing…" : ""}
    >
      <span className="begin-btn-glow" />
      {starting ? "Starting…" : label}
    </button>
  );

  return (
    <div className={`begin-round ${!hasPlayers ? "begin-round--initial" : ""}`}>
      <h1 className="begin-title">{match?.lobbyName ?? "Lobby"}</h1>

      {!canInteract && (
        <div className="begin-info">Connecting & syncing match…</div>
      )}

      <div className="begin-card begin-fade">
        <div className="begin-card-inner">
          {!hasPlayers ? (
            <>
              <div className="begin-message">
                Let’s see who´s more lucky <span className="begin-dice">🎲</span>
              </div>

              <div className="begin-actions">
                <StartButton label="START ROUND" />

                <div className="begin-hint">
                  Any player can start the round — when it starts, everyone will
                  be moved automatically.
                </div>

                {infoMsg && <div className="begin-info">{infoMsg}</div>}
                {err && <div className="begin-error">{err}</div>}
              </div>
            </>
          ) : (
            <>
              <div className="begin-row">
                <span>Next round</span>
                <strong>{roundLabelLeft}</strong>
              </div>

              <div className="begin-players">
                <div className="begin-players-title">
                  Players ({players!.length})
                </div>

                <ul className="begin-players-list">
                  {players!.map((p) => {
                    const me = myName != null && p.name === myName;
                    const excluded = isExcluded(p.state);

                    return (
                      <li
                        key={p.name}
                        className={`begin-player ${me ? "begin-player--me" : ""} ${
                          excluded ? "begin-player--excluded" : ""
                        }`}
                      >
                        <span className="begin-player-name">
                          {me && <span className="begin-player-star">⭐</span>}
                          {p.name}
                          {me && <span className="begin-player-you">YOU</span>}
                        </span>

                        <span className="begin-player-pill">
                          Balance: ${p.balance}
                        </span>

                        <span className="begin-player-pill">
                          State: {excluded ? "excluded" : "playing"}
                        </span>
                      </li>
                    );
                  })}
                </ul>

                <div className="begin-actions" style={{ marginTop: "1rem" }}>
                  <StartButton label="START NEXT ROUND" />

                  {infoMsg && <div className="begin-info">{infoMsg}</div>}
                  {err && <div className="begin-error">{err}</div>}
                </div>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
