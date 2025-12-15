import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useRef,
  useState,
} from "react";
import { lobbyApi } from "../api/lobbyApi";
import { LobbyDetails } from "../hooks/useLobbyDetails";
import { attachSse } from "./attachSse";
import { useAuth } from "../AuthContext";

type LobbySubscriptionContextType = {
  lobbyId: string | null;
  lobby: LobbyDetails | null;
  startedMatchId: string | null;

  closedByHost: boolean;
  isMatchStarting: boolean;
  error: string | null;

  navWarnActive: boolean;
  triggerNavWarn: () => void;

  enterLobby: (lobbyId: string) => Promise<void>;
  watchLobby: (lobbyId: string) => void;
  exitLobby: () => Promise<void>;

  clearStartedMatchId: () => void;
  closeLobbyStream: () => void;

  markMatchStarting: () => void;
  resetFlags: () => void;
  resetAll: () => void;
};

const LobbySubscriptionContext =
  createContext<LobbySubscriptionContextType | undefined>(undefined);

export function LobbySubscriptionProvider({
  children,
}: {
  children: React.ReactNode;
}) {
  const [lobbyId, setLobbyId] = useState<string | null>(null);
  const [lobby, setLobby] = useState<LobbyDetails | null>(null);

  const [closedByHost, setClosedByHost] = useState(false);
  const [isMatchStarting, setIsMatchStarting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const [navWarnActive, setNavWarnActive] = useState(false);
  const navWarnTimerRef = useRef<number | null>(null);

  const [startedMatchId, setStartedMatchId] = useState<string | null>(null);

  const { refreshMe } = useAuth();

  // true quando eu saio de propósito (evita fechar como "host left")
  const leavingRef = useRef(false);

  const clearNavWarnTimer = useCallback(() => {
    if (navWarnTimerRef.current) {
      window.clearTimeout(navWarnTimerRef.current);
      navWarnTimerRef.current = null;
    }
  }, []);

  const triggerNavWarn = useCallback(() => {
    // usado para mostrar aviso temporário no UI (ex: redirect/host leave)
    setNavWarnActive(true);

    clearNavWarnTimer();

    navWarnTimerRef.current = window.setTimeout(() => {
      setNavWarnActive(false);
      setClosedByHost(false);
      navWarnTimerRef.current = null;
    }, 5000);
  }, [clearNavWarnTimer]);

  const resetFlags = useCallback(() => {
    // flags "voláteis" (não limpa lobbyId/lobby)
    setIsMatchStarting(false);
    setError(null);
    setStartedMatchId(null);
  }, []);

  const resetAll = useCallback(() => {
    // hard reset total
    leavingRef.current = false;

    setLobbyId(null);
    setLobby(null);

    setClosedByHost(false);
    setIsMatchStarting(false);
    setError(null);
    setStartedMatchId(null);

    setNavWarnActive(false);

    clearNavWarnTimer();
  }, [clearNavWarnTimer]);

  useEffect(() => {
    // cleanup global
    return () => clearNavWarnTimer();
  }, [clearNavWarnTimer]);

  const closeStream = useCallback(() => {
    // fecha SSE (porque o useEffect depende de lobbyId)
    setLobbyId(null);
    setIsMatchStarting(false);
  }, []);

  useEffect(() => {
    if (!lobbyId) return;

    resetFlags();

    const cleanup = attachSse(
      `/lobbies/${lobbyId}/events`,
      {
        "lobby-init": (data: LobbyDetails) => {
          // snapshot inicial do lobby
          setLobby(data);
          setClosedByHost(false);
        },

        "player-joined": (data: { username: string }) => {
          setLobby((prev) => {
            if (!prev) return prev;
            const players = prev.players ?? [];
            if (players.includes(data.username)) return prev;
            return { ...prev, players: [...players, data.username] };
          });
        },

        "player-left": (data: { username: string; isActive?: boolean }) => {
          setLobby((prev) => {
            if (!prev) return prev;

            // player-left com isActive=false => lobby foi terminado (ex: host fechou)
            if (data.isActive === false) {
              if (!leavingRef.current) setClosedByHost(true);
              closeStream();
              refreshMe();
              return prev;
            }

            // se o host saiu, fecha lobby para toda a gente
            if (data.username === prev.host) {
              // se fui eu que saí, não quero marcar "closedByHost"
              if (leavingRef.current) {
                closeStream();
                return prev;
              }

              setClosedByHost(true);
              closeStream();
              refreshMe();
              return prev;
            }

            // jogador normal saiu -> só remove da lista
            const players = prev.players ?? [];
            return {
              ...prev,
              players: players.filter((p) => p !== data.username),
            };
          });
        },

        "match-started": (data: { matchId: string }) => {
          // inicia transição lobby -> match (Layout faz redirect)
          setStartedMatchId(data.matchId);
          setIsMatchStarting(true);

          // fecha SSE do lobby (agora o match controla o resto)
          setLobbyId(null);

          // mantém /me atualizado (anti-zombie)
          refreshMe();
        },
      },
      () => {
        // onError: falhou SSE (tratamos como lobby terminou, excepto se eu estava a sair)
        setError("Lost connection to lobby stream.");
        if (!leavingRef.current) setClosedByHost(true);
        closeStream();
      }
    );

    return cleanup;
  }, [lobbyId, resetFlags, refreshMe, closeStream]);

  const enterLobby = useCallback(
    async (id: string) => {
      await lobbyApi.joinLobby(id);

      leavingRef.current = false;
      setClosedByHost(false);

      resetFlags();
      setLobbyId(id);

      // anti-zombie (atualiza user.lobbyId)
      await refreshMe();
    },
    [resetFlags, refreshMe]
  );

  const watchLobby = useCallback(
    (id: string) => {
      // usado no refresh / entrar diretamente na rota /lobby/:id
      leavingRef.current = false;

      setClosedByHost(false);
      resetFlags();
      setLobbyId(id);
    },
    [resetFlags]
  );

  const exitLobby = useCallback(async () => {
    if (!lobbyId) return;
    const id = lobbyId;

    // marca que fui eu a sair (para não fechar como host-leave)
    leavingRef.current = true;

    // limpa UI e fecha SSE imediatamente
    resetAll();

    try {
      await lobbyApi.leaveLobby(id);
      await refreshMe();
    } catch (e) {
      console.error("Error leaving lobby", e);
    } finally {
      leavingRef.current = false;
    }
  }, [lobbyId, resetAll, refreshMe]);

  const markMatchStarting = useCallback(() => {
    setIsMatchStarting(true);
  }, []);

  const clearStartedMatchId = useCallback(() => {
    setStartedMatchId(null);
  }, []);

  const closeLobbyStream = useCallback(() => {
    // usado pelo Layout quando quer forçar fechar SSE
    setLobbyId(null);
  }, []);

  return (
    <LobbySubscriptionContext.Provider
      value={{
        lobbyId,
        lobby,
        startedMatchId,

        closedByHost,
        isMatchStarting,
        error,

        navWarnActive,
        triggerNavWarn,

        enterLobby,
        watchLobby,
        exitLobby,

        clearStartedMatchId,
        closeLobbyStream,

        markMatchStarting,
        resetFlags,
        resetAll,
      }}
    >
      {children}
    </LobbySubscriptionContext.Provider>
  );
}

export function useLobbySubscription() {
  const ctx = useContext(LobbySubscriptionContext);
  if (!ctx) {
    throw new Error(
      "useLobbySubscription must be used inside LobbySubscriptionProvider"
    );
  }
  return ctx;
}
