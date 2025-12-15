import React, { useEffect, useMemo } from "react";
import { Outlet, useLocation, useNavigate, useParams } from "react-router";
import { useAuth } from "../AuthContext";
import { useMatchSubscription } from "../Sse/MatchSubscriptionContext";
import "../styles/matchLayout.css";

function normalizeState(state: string | null | undefined): string {
  const s = String(state ?? "").toLowerCase();
  if (!s) return "-";
  if (s === "excluded") return "excluded";
  return "playing";
}

export function MatchLayout() {
  const { matchId } = useParams<{ matchId: string }>();
  const location = useLocation();
  const navigate = useNavigate();
  const { user, refreshMe } = useAuth();

  const {
    match,
    isSyncing,
    watchMatch,
    closeMatchStream,
    resetAll,
    showRoundResult,
  } = useMatchSubscription();

  const cleanupMatch = () => {
    // fecha SSE + limpa estado local do match
    closeMatchStream();
    resetAll();
  };

  useEffect(() => {
    if (!matchId) return;

    // liga SSE do match
    watchMatch(matchId);

    return () => {
      // cleanup ao sair do match/:id/*
      cleanupMatch();
    };
  }, [matchId, watchMatch, closeMatchStream, resetAll]);

  useEffect(() => {
    if (!matchId) return;
    if (!match) return;

    // enquanto está a sincronizar snapshot, não redirecionar
    if (isSyncing) return;

    // não mudar de rota enquanto overlay do resultado está visível
    if (showRoundResult) return;

    const path = location.pathname;

    const completed =
      match.matchIsCompleted ||
      String(match.matchStatus).toLowerCase() === "completed";

    if (completed) {
      // match acabou -> voltar ao lobby
      cleanupMatch();

      refreshMe().finally(() => {
        navigate(`/lobby/${match.lobbyId}`, { replace: true });
      });

      return;
    }

    const players = match.players ?? [];
    const states = players.map((p) => String(p.state).toLowerCase());

    // begin: ninguém está a jogar ainda (à espera de começar ronda)
    const beginPhase =
      states.length > 0 &&
      states.every((s) => s === "waiting_for_round" || s === "excluded");

    // round: alguém está a jogar / à espera / já jogou
    const roundPhase = states.some(
      (s) => s === "turn" || s === "waiting_turn" || s === "already_played"
    );

    const allPlayed =
      states.length > 0 &&
      states.every((s) => s === "already_played" || s === "excluded");

    // se estiver numa ronda, ir para /round
    if ((roundPhase || allPlayed) && !path.endsWith("/round")) {
      navigate(`/match/${matchId}/round`, { replace: true });
      return;
    }

    // se estiver à espera de começar ronda, ir para /begin
    if (beginPhase && !path.endsWith("/begin")) {
      navigate(`/match/${matchId}/begin`, { replace: true });
      return;
    }
  }, [
    matchId,
    match,
    isSyncing,
    location.pathname,
    navigate,
    showRoundResult,
  ]);

  const me = user?.username ?? null;

  const myPlayer = useMemo(() => {
    if (!me || !match?.players) return null;
    return match.players.find((p) => p.name === me) ?? null;
  }, [match, me]);

  const myStateLabel = useMemo(() => normalizeState(myPlayer?.state), [myPlayer]);
  const myBalance = myPlayer?.balance ?? null;

  return (
    <div className="match-layout">
      <nav className="match-nav">
        <div className="match-nav-left">
          <div
            className="match-logo match-logo--locked"
            title="Match in progress"
          >
            <span className="match-logo-dice">🎲</span>
            <span className="match-logo-text">Chelas Poker Dice</span>
          </div>

          {match && (
            <div className="match-summary">
              <span className="match-pill">Ante: {match.ante}</span>
              <span className="match-pill">State: {myStateLabel}</span>
              <span className="match-pill">
                Balance: {myBalance != null ? `$${myBalance}` : "-"}
              </span>
            </div>
          )}
        </div>
      </nav>

      <main className="match-main">
        <Outlet />
      </main>
    </div>
  );
}
