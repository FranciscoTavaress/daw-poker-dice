import React, { useCallback, useMemo, useState, useEffect } from "react";
import { useAuth } from "../AuthContext";
import { useMatchSubscription } from "../Sse/MatchSubscriptionContext";
import { MatchArenaBoard } from "./MatchArenaBoard";
import { matchApi } from "../api/matchApi";

function parseHandFaces(hand?: string | null): string[] {
  // hand vem como string tipo "12345" (ou null) -> normaliza para 5 faces
  const s = (hand ?? "").trim();
  const faces = s.split("").filter(Boolean).slice(0, 5);
  while (faces.length < 5) faces.push("0");
  return faces;
}

const EMPTY_HELD = [false, false, false, false, false];

export function RoundPage() {
  const { user } = useAuth();
  const { match, showRoundResult, roundResultText } = useMatchSubscription();

  const me = user?.username ?? null;

  const [held, setHeld] = useState<boolean[]>(EMPTY_HELD);
  const [revealLoading, setRevealLoading] = useState(false);

  const matchId = match?.matchId ?? null;
  const players = match?.players ?? [];

  const playersUi = useMemo(() => {
    // mapeamento para UI (labels normalizados)
    return players.map((p) => ({
      id: p.name,
      name: p.name,
      state: String(p.state ?? "").toLowerCase(),
      hand: p.hand ?? null,
      rank: p.rank ?? null,
      isMe: me != null && p.name === me,
      isTurn: String(p.state).toLowerCase() === "turn",
    }));
  }, [players, me]);

  const isMyTurn = useMemo(() => {
    return playersUi.some((p) => p.isMe && p.isTurn);
  }, [playersUi]);

  const mePlayer = useMemo(() => {
    if (!me) return null;
    return players.find((p) => p.name === me) ?? null;
  }, [players, me]);

  const turnPlayer = useMemo(() => {
    return players.find((p) => String(p.state).toLowerCase() === "turn") ?? null;
  }, [players]);

  // se for a minha vez, mostro a minha mão; senão, mostro a mão do jogador da vez
  const shownPlayer = isMyTurn ? mePlayer : turnPlayer;

  const rollsLeft = mePlayer?.rerollsLeft ?? 0;
  const roundLabel = match
    ? `${match.currRound ?? 1} / ${match.totalRounds}`
    : "- / -";

  const shownFaces = useMemo(
    () => parseHandFaces(shownPlayer?.hand),
    [shownPlayer?.hand]
  );

  const allPlayed = useMemo(() => {
    // usado para aparecer o botão "The winner is…"
    if (players.length === 0) return false;
    return players.every((p) => {
      const s = String(p.state).toLowerCase();
      return s === "already_played" || s === "excluded";
    });
  }, [players]);

  const dice = useMemo(() => {
    // só mostro os "held" quando estou a ver a MINHA mão e é a minha vez
    const showingMine =
      shownPlayer?.name != null && shownPlayer.name === mePlayer?.name;

    const canShowHeld = isMyTurn && showingMine && !!mePlayer?.hand;

    return shownFaces.map((f, i) => ({
      face: f,
      held: canShowHeld ? held[i] : false,
    }));
  }, [shownFaces, held, isMyTurn, shownPlayer?.name, mePlayer?.name, mePlayer?.hand]);

  useEffect(() => {
    // reset do hold quando muda a ronda / muda a mão / deixa de ser a minha vez
    setHeld(EMPTY_HELD);
  }, [mePlayer?.hand, match?.currRound, isMyTurn]);

  const onToggleHold = useCallback(
    (idx: number) => {
      if (!isMyTurn) return;
      if (!mePlayer?.hand) return; // ainda não fiz roll

      setHeld((prev) => {
        const next = prev.slice();
        next[idx] = !next[idx];
        return next;
      });
    },
    [isMyTurn, mePlayer?.hand]
  );

  const onRoll = useCallback(async () => {
    if (!matchId) return;
    if (!isMyTurn) return;

    // 1º roll (sem mão ainda)
    if (!mePlayer?.hand) {
      await matchApi.rollDice(matchId);
      setHeld(EMPTY_HELD);
      return;
    }

    // reroll: backend recebe posições 1..5 para manter (hold)
    const holdIndices = held
      .map((h, idx) => (h ? idx + 1 : -1))
      .filter((x) => x >= 1);

    await matchApi.rollAgain(matchId, holdIndices);
    setHeld(EMPTY_HELD);
  }, [matchId, isMyTurn, mePlayer?.hand, held]);

  const onScore = useCallback(async () => {
    if (!matchId) return;
    if (!isMyTurn) return;

    await matchApi.holdDices(matchId);
    setHeld(EMPTY_HELD);
  }, [matchId, isMyTurn]);

  const onRevealWinner = useCallback(async () => {
    if (!matchId) return;
    if (revealLoading) return;

    setRevealLoading(true);
    try {
      await matchApi.completeRound(matchId);
    } catch (e) {
      console.warn("completeRound failed:", e);
    } finally {
      setRevealLoading(false);
    }
  }, [matchId, revealLoading]);

  const handRankLabel = shownPlayer?.rank ?? "-";

  if (!match) {
    return (
      <div style={{ padding: 16, color: "rgba(255,255,255,0.8)" }}>
        Syncing match…
      </div>
    );
  }

  return (
    <>
      <MatchArenaBoard
        players={playersUi}
        dice={dice}
        roundLabel={roundLabel}
        rollsLeft={rollsLeft}
        isMyTurn={isMyTurn}
        handRankLabel={handRankLabel}
        onToggleHold={onToggleHold}
        onRoll={onRoll}
        onScore={onScore}
        showRevealWinner={match.currRound != null && allPlayed && !showRoundResult}
        onRevealWinner={onRevealWinner}
        revealLoading={revealLoading}
      />

      {showRoundResult && (
        <div className="round-result-overlay">
          <div className="round-result-modal">
            <div className="round-result-title">Round Result</div>
            <div className="round-result-body">{roundResultText ?? ""}</div>
          </div>
        </div>
      )}
    </>
  );
}
