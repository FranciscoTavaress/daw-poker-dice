// LobbySubscriptionContext.tsx
import React, { createContext, useContext, useEffect, useState } from "react";
import { API_BASE_URL } from "./api/fetchApi";
import { lobbyApi } from "./api/lobbyApi";
import { LobbyDetails } from "./hooks/useLobbyDetails";

type LobbySubscriptionContextType = {
  currentLobbyId: string | null;
  lobby: LobbyDetails | null;
  closedByHost: boolean;
  isMatchStarting: boolean;
  error: string | null;
  joinLobbyAndSubscribe: (lobbyId: string) => Promise<void>;
  subscribeToLobbyOnly: (lobbyId: string) => void;
  leaveLobbyAndUnsubscribe: () => Promise<void>;
  markMatchStarting: () => void;
};

const LobbySubscriptionContext = createContext<LobbySubscriptionContextType | undefined>(undefined);

export function LobbySubscriptionProvider({
  children,
}: {
  children: React.ReactNode;
}) {
  const [currentLobbyId, setCurrentLobbyId] = useState<string | null>(null);
  const [lobby, setLobby] = useState<LobbyDetails | null>(null);
  const [closedByHost, setClosedByHost] = useState(false);
  const [isMatchStarting, setIsMatchStarting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Abre / fecha SSE da lobby atual
  useEffect(() => {
    if (!currentLobbyId) return;

    setError(null);
    setClosedByHost(false);
    setIsMatchStarting(false);

    const cleanup = attachSse(
      `/lobbies/${currentLobbyId}/events`,
      {
        "lobby-init": (data: LobbyDetails) => {
          console.log("EVENT LOBBY ROOM-> lobby-init");
          setLobby(data);
          setClosedByHost(false);
        },
        "player-joined": (data: { username: string }) => {
          console.log("EVENT LOBBY ROOM-> player-joined");
          setLobby((prev) => {
            if (!prev) return prev;
            const players = prev.players ?? [];
            if (players.includes(data.username)) return prev;
            return { ...prev, players: [...players, data.username] };
          });
        },
        "player-left": (data: { username: string }) => {
          console.log("EVENT LOBBY ROOM-> player-left");
          setLobby((prev) => {
            if (!prev) return prev;
            if (data.username === prev.host) {
              setClosedByHost(true);
              setCurrentLobbyId(null);
              setIsMatchStarting(false);
              return prev;
            }
            const players = prev.players ?? [];
            return {
              ...prev,
              players: players.filter((p) => p !== data.username),
            };
          });
        },
      },
      (err) => {
        console.error("Lobby SSE error", err);
        setError("Lost connection to lobby stream.");
      }
    );

    return cleanup;
  }, [currentLobbyId]);

  
  const joinLobbyAndSubscribe = async (lobbyId: string) => {
    await lobbyApi.joinLobby(lobbyId);
    setCurrentLobbyId(lobbyId); // abre SSE da lobby no useEffect
  };

  
  const subscribeToLobbyOnly = (lobbyId: string) => {
    setCurrentLobbyId(lobbyId);
  };

  const leaveLobbyAndUnsubscribe = async () => {
    if (!currentLobbyId) return;

    try {
      await lobbyApi.leaveLobby(currentLobbyId);
    } catch (e) {
      console.error("Error leaving lobby", e);
    }

    setCurrentLobbyId(null); // isto fecha o SSE no useEffect
    setLobby(null);
    setClosedByHost(false);
    setError(null);
    setIsMatchStarting(false);
  };

  const markMatchStarting = () => {
    setIsMatchStarting(true);
    setTimeout(() => setIsMatchStarting(false), 5000);
  };

  return (
    <LobbySubscriptionContext.Provider
      value={{
        currentLobbyId,
        lobby,
        closedByHost,
        isMatchStarting,
        error,
        joinLobbyAndSubscribe,
        subscribeToLobbyOnly,
        leaveLobbyAndUnsubscribe,
        markMatchStarting,
      }}
    >
      {children}
    </LobbySubscriptionContext.Provider>
  );
}

export function useLobbySubscription() {
  const ctx = useContext(LobbySubscriptionContext);
  if (!ctx)
    throw new Error(
      "useLobbySubscription must be used inside LobbySubscriptionProvider"
    );
  return ctx;
}

type EventHandlers = {
  [eventName: string]: (data: any) => void;
};

function attachSse(
  path: string,
  handlers: EventHandlers,
  onError?: (error: any) => void
): () => void {
  console.log("SSE SINGLE LOBBY INICIADO");
  const es = new EventSource(`${API_BASE_URL}${path}`);

  Object.entries(handlers).forEach(([eventName, handler]) => {
    es.addEventListener(eventName, (event) => {
      const msg = event as MessageEvent;
      try {
        handler(JSON.parse(msg.data));
      } catch (e) {
        console.error("Error parsing SSE message:", e);
      }
    });
  });

  es.onerror = (error) => {
    console.error("SSE Error:", error);
    onError?.(error);
    es.close();
  };

  return () => {
    console.log("SSE SINGLE LOBBY FECHADO");
    es.close();
  };
}
