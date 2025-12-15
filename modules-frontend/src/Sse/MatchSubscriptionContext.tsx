import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useRef,
  useState,
} from "react";
import { attachSse } from "./attachSse";
import { MatchInfo, matchApi } from "../api/matchApi";

type MatchSubscriptionContextType = {
  matchId: string | null;
  match: MatchInfo | null;

  isConnected: boolean;
  isSyncing: boolean;
  error: string | null;

  showRoundResult: boolean;
  roundResultText: string | null;
  triggerRoundResult: (msg: string) => void;

  watchMatch: (matchId: string) => void;
  closeMatchStream: () => void;
  resetAll: () => void;
};

const MatchSubscriptionContext =
  createContext<MatchSubscriptionContextType | undefined>(undefined);

export function MatchSubscriptionProvider({
  children,
}: {
  children: React.ReactNode;
}) {
  const [matchId, setMatchId] = useState<string | null>(null);
  const [match, setMatch] = useState<MatchInfo | null>(null);

  const [isConnected, setIsConnected] = useState(false);
  const [isSyncing, setIsSyncing] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const [showRoundResult, setShowRoundResult] = useState(false);
  const [roundResultText, setRoundResultText] = useState<string | null>(null);

  // timer do overlay (para auto-fechar)
  const roundResultTimerRef = useRef<number | null>(null);

  // evita re-trigger do overlay com a mesma message em snapshots repetidos
  const lastResultMsgRef = useRef<string | null>(null);

  const clearRoundTimer = useCallback(() => {
    if (roundResultTimerRef.current) {
      window.clearTimeout(roundResultTimerRef.current);
      roundResultTimerRef.current = null;
    }
  }, []);

  const triggerRoundResult = useCallback(
    (msg: string) => {
      setRoundResultText(msg);
      setShowRoundResult(true);

      // se já houver timer, reinicia (evita overlaps)
      clearRoundTimer();

      roundResultTimerRef.current = window.setTimeout(() => {
        setShowRoundResult(false);
        setRoundResultText(null);

        // reset para permitir mostrar o mesmo texto no futuro (se voltar a acontecer)
        lastResultMsgRef.current = null;

        roundResultTimerRef.current = null;
      }, 5000);
    },
    [clearRoundTimer]
  );

  const resetAll = useCallback(() => {
    // limpa tudo do match
    setMatchId(null);
    setMatch(null);

    setIsConnected(false);
    setIsSyncing(false);
    setError(null);

    // limpa overlay
    setShowRoundResult(false);
    setRoundResultText(null);
    lastResultMsgRef.current = null;

    clearRoundTimer();
  }, [clearRoundTimer]);

  useEffect(() => {
    // cleanup global (unmount do provider)
    return () => clearRoundTimer();
  }, [clearRoundTimer]);

  useEffect(() => {
    if (!matchId) return;

    setError(null);
    setIsSyncing(true);

    const applySnapshot = (rawData: any) => {
      // alguns handlers mandam { value: ... }
      let data = rawData;
      if (data && typeof data === "object" && "value" in data) {
        data = (data as any).value;
      }

      // guard: ignora payloads estranhos
      if (!data || typeof data !== "object" || !("matchId" in data)) return;

      setMatch(data as MatchInfo);
      setIsSyncing(false);

      // "message" é usado para mostrar resultado / feedback de ronda
      const msg = String((data as any).message ?? "").trim();
      if (msg && msg !== lastResultMsgRef.current) {
        lastResultMsgRef.current = msg;
        triggerRoundResult(msg);
      }
    };

    // liga SSE do match e aplica sempre snapshot
    const cleanup = attachSse(
      matchApi.getSseUrl(matchId),
      {
        subscribed: applySnapshot,
        "round-started": applySnapshot,
        "round-ended": applySnapshot,
        "roll-dices": applySnapshot,
        "re-roll-dices": applySnapshot,
        "hold-dices": applySnapshot,
      },
      () => {
        // onError: marca como desconectado e deixa UI em "syncing"
        setError("Lost connection to match stream.");
        setIsConnected(false);
        setIsSyncing(true);
      },
      () => setIsConnected(true) // onOpen
    );

    return () => {
      // cleanup ao trocar de matchId / sair do match
      cleanup();
      setIsConnected(false);
    };
  }, [matchId, triggerRoundResult]);

  const watchMatch = useCallback((id: string) => setMatchId(id), []);
  const closeMatchStream = useCallback(() => setMatchId(null), []);

  return (
    <MatchSubscriptionContext.Provider
      value={{
        matchId,
        match,
        isConnected,
        isSyncing,
        error,

        showRoundResult,
        roundResultText,
        triggerRoundResult,

        watchMatch,
        closeMatchStream,
        resetAll,
      }}
    >
      {children}
    </MatchSubscriptionContext.Provider>
  );
}

export function useMatchSubscription() {
  const ctx = useContext(MatchSubscriptionContext);
  if (!ctx) {
    throw new Error(
      "useMatchSubscription must be used inside MatchSubscriptionProvider"
    );
  }
  return ctx;
}
