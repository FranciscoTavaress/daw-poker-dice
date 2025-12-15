import React, { useMemo, useEffect, useRef, useState } from "react";
import "../styles/matchArenaBoard.css";

type Player = {
  id: string;
  name: string;
  state?: string;
  hand?: string | null;
  rank?: string | null;
  isMe?: boolean;
  isTurn?: boolean;
};

type Die = { face: string; held?: boolean };

function initials(name: string) {
  // "Michael Jackson" -> "MJ"
  const parts = name.trim().split(/\s+/);
  const a = parts[0]?.[0] ?? "?";
  const b = parts.length > 1 ? parts[parts.length - 1][0] : "";
  return (a + b).toUpperCase();
}

function computePositions(n: number) {
  // posições em círculo (2 players ficam frente-a-frente)
  if (n <= 0) return [];
  const startDeg = n === 2 ? 180 : -90;
  const step = 360 / n;

  return Array.from({ length: n }, (_, i) => {
    const deg = startDeg + i * step;
    const rad = (deg * Math.PI) / 180;
    return { cos: Math.cos(rad), sin: Math.sin(rad) };
  });
}

function isExcluded(state: string | undefined) {
  return String(state ?? "").toLowerCase() === "excluded";
}

export function MatchArenaBoard({
  players,
  dice,
  roundLabel,
  rollsLeft,
  isMyTurn,
  handRankLabel,
  onToggleHold,
  onRoll,
  onScore,
  showRevealWinner,
  onRevealWinner,
  revealLoading,
}: {
  players: Player[];
  dice: Die[];
  roundLabel: string;
  rollsLeft: number;
  isMyTurn: boolean;
  handRankLabel: string;
  onToggleHold: (idx: number) => void;
  onRoll: () => void;
  onScore: () => void;
  showRevealWinner: boolean;
  onRevealWinner: () => void;
  revealLoading: boolean;
}) {
  const orbitPct = players.length <= 2 ? 34 : 38;

  const positions = useMemo(
    () => computePositions(players.length),
    [players.length]
  );

  const mePlayer = useMemo(() => players.find((p) => p.isMe), [players]);
  const iAmExcluded = useMemo(
    () => isExcluded(mePlayer?.state),
    [mePlayer?.state]
  );

  // “turno efetivo”: se estou excluded, não posso interagir mesmo que me marquem como turn
  const effectiveMyTurn = isMyTurn && !iAmExcluded;

  const hasHand = useMemo(() => dice.some((d) => d.face !== "0"), [dice]);

  const allHeld = useMemo(() => {
    if (!hasHand) return false;
    if (!dice || dice.length === 0) return false;
    return dice.every((d) => !!d.held);
  }, [dice, hasHand]);

  const mustScore = effectiveMyTurn && hasHand && rollsLeft <= 0;
  const canInteractDice = effectiveMyTurn && hasHand && rollsLeft > 0;

  const diceTitle = iAmExcluded
    ? "Estás EXCLUDED — podes ver, mas não jogar."
    : !effectiveMyTurn
    ? "Não é a tua vez"
    : !hasHand
    ? "Faz Roll primeiro"
    : rollsLeft <= 0
    ? "Sem rerolls"
    : "Clique para Hold/Unhold";

  // bloqueia “Roll again” quando todos os dados estão em HOLD
  const rollDisabled = !effectiveMyTurn || (hasHand && rollsLeft > 0 && allHeld);

  // animação do dado: quando a face muda (e não está em hold), dá um “shake” rápido
  const prevFacesRef = useRef<string[]>([]);
  const timeoutsRef = useRef<number[]>([]);
  const [rolling, setRolling] = useState<boolean[]>(() => dice.map(() => false));

  useEffect(() => {
    const prev = prevFacesRef.current;
    const nextFaces = dice.map((d) => d.face);

    // se mudar o nº de dados, ajusta o array de rolling
    if (rolling.length !== dice.length) {
      setRolling(dice.map(() => false));
    }

    // primeira render: só guarda snapshot
    if (prev.length === 0) {
      prevFacesRef.current = nextFaces;
      return;
    }

    for (let i = 0; i < nextFaces.length; i++) {
      const changed = prev[i] !== nextFaces[i];
      const heldNow = !!dice[i]?.held;

      // não anima se não mudou ou se está em HOLD
      if (!changed || heldNow) continue;

      const oldT = timeoutsRef.current[i];
      if (oldT) window.clearTimeout(oldT);

      // reset rápido antes de ligar a classe (garante que a animação re-dispara)
      setRolling((r) => {
        const copy = r.slice();
        copy[i] = false;
        return copy;
      });

      requestAnimationFrame(() => {
        setRolling((r) => {
          const copy = r.slice();
          copy[i] = true;
          return copy;
        });
      });

      timeoutsRef.current[i] = window.setTimeout(() => {
        setRolling((r) => {
          const copy = r.slice();
          copy[i] = false;
          return copy;
        });
      }, 320);
    }

    prevFacesRef.current = nextFaces;

    return () => {
      timeoutsRef.current.forEach((t) => t && window.clearTimeout(t));
    };
  }, [
    // deps : só re-executa quando faces/holds mudam
    dice.map((d) => d.face).join(""),
    dice.map((d) => (d.held ? "1" : "0")).join(""),
  ]);

  return (
    <div className="arena-page">
      <div className="arena-topbar">
        <div className="arena-topbar-left">
          <div className="arena-brand">
            <span className="arena-brand-dot" />
            CHELAS POKER DICE
          </div>
          <div className="arena-sub">Luck is on your side ✨..or not</div>
        </div>

        <div className="arena-topbar-right">
          <div className={`arena-pill ${effectiveMyTurn ? "pill-on" : "pill-off"}`}>
            <span className="arena-pill-dot" />
            {iAmExcluded ? "Excluded" : effectiveMyTurn ? "Your turn" : "Waiting…"}
          </div>

          <div className="arena-mini">
            <div className="arena-mini-label">Round</div>
            <div className="arena-mini-value">{roundLabel}</div>
          </div>

          <div className="arena-mini">
            <div className="arena-mini-label">Rolls</div>
            <div className="arena-mini-value">{rollsLeft}</div>
          </div>
        </div>
      </div>

      <div className="arena-shell">
        <div className="arena-notch" />

        {showRevealWinner && (
          <div className="arena-notch-action">
            <button
              type="button"
              className="btn neon-green arena-reveal-btn"
              onClick={onRevealWinner}
              disabled={revealLoading}
              title="Finalizar a ronda e revelar o vencedor"
            >
              {revealLoading ? "Revealing…" : "The winner is…"}
            </button>
          </div>
        )}

        <div className="arena-glow" />

        {/* PLAYERS (em círculo) */}
        {players.map((p, i) => {
          const pos = positions[i] ?? { cos: 0, sin: 0 };
          const x = `calc(50% + ${orbitPct * pos.cos}%)`;
          const y = `calc(50% + ${orbitPct * pos.sin}%)`;

          const excluded = isExcluded(p.state);
          const showHand = !!p.hand;

          return (
            <div
              key={p.id}
              className={[
                "player-pod",
                p.isTurn && !excluded ? "is-turn" : "",
                p.isMe ? "is-you" : "",
                excluded ? "is-excluded" : "",
              ].join(" ")}
              style={{ left: x, top: y } as React.CSSProperties}
              title={excluded ? `${p.name} (EXCLUDED)` : p.name}
            >
              <div className="pod-ring" />
              {p.isTurn && !excluded && <div className="pod-crown">👑</div>}
              <div className="pod-core">{initials(p.name)}</div>

              <div className="pod-meta">
                <div className="pod-name">{p.name}</div>

                {excluded ? (
                  <div className="pod-excluded-pill">EXCLUDED</div>
                ) : (
                  showHand && (
                    <div className="pod-hand">
                      <span className="pod-hand-label">HAND</span>
                      <span className="pod-hand-value">{p.hand}</span>
                    </div>
                  )
                )}
              </div>
            </div>
          );
        })}

        {/* ARENA (dados + ações) */}
        <div className="arena-circle">
          <div className="arena-surface">
            <div className="rank-banner">
              <div className="rank-title">Hand Rank</div>
              <div key={handRankLabel} className="rank-value rank-anim">
                {handRankLabel}
              </div>
            </div>

            <div className="dice-hub">
              <div className="hub-label">Dados</div>

              <div className="dice-row">
                {dice.map((d, i) => (
                  <button
                    key={i}
                    type="button"
                    className={[
                      "die",
                      d.held ? "die-held" : "",
                      rolling[i] ? "die-rolling" : "",
                      canInteractDice ? "die-clickable" : "die-disabled",
                    ].join(" ")}
                    onClick={() => canInteractDice && onToggleHold(i)}
                    disabled={!canInteractDice}
                    aria-pressed={!!d.held}
                    title={diceTitle}
                  >
                    <div className="die-inner">{d.face}</div>
                  </button>
                ))}
              </div>

              {iAmExcluded && (
                <div className="hub-tip">
                  Estás <b>EXCLUDED</b> — podes ver a partida, mas já não podes jogar.
                </div>
              )}

              {!iAmExcluded && !effectiveMyTurn && (
                <div className="hub-tip">A aguardar o jogador da vez…</div>
              )}
              {!iAmExcluded && effectiveMyTurn && !hasHand && (
                <div className="hub-tip">Faz Roll para começar.</div>
              )}
              {!iAmExcluded && mustScore && (
                <div className="hub-tip">
                  Sem rerolls — faz <b>Score</b> para terminar a tua jogada.
                </div>
              )}

              {!iAmExcluded && effectiveMyTurn && hasHand && rollsLeft > 0 && allHeld && (
                <div className="hub-tip">
                  Todos os dados estão em <b>HOLD</b> — tira HOLD de pelo menos um para fazer reroll.
                </div>
              )}
            </div>

            {effectiveMyTurn && (
              <div className="bottom-actions">
                <button
                  className="btn neon-primary"
                  type="button"
                  onClick={mustScore ? onScore : onRoll}
                  disabled={rollDisabled}
                  title={
                    rollDisabled && hasHand && rollsLeft > 0 && allHeld
                      ? "All dice are on HOLD — unhold at least one die to reroll."
                      : undefined
                  }
                >
                  {mustScore ? "Score now" : hasHand ? "Roll again" : "Roll"}
                </button>

                {hasHand && (
                  <button className="btn neon-ghost" type="button" onClick={onScore}>
                    Score
                  </button>
                )}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
