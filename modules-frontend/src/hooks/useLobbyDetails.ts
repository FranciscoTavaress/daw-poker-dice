import { useMemo, useState } from "react";
import { useSseListener } from "./useSseListener";

export interface LobbyDetails {
  id: string;
  name: string;
  description: string;
  host: string;
  state: string;
  players: string[];
  maxRounds: number;
  maxPlayers: number;
  ante: number;
  initialBalance: number;
}

export function useLobbyDetails(lobbyId: string | undefined) {
  const [lobby, setLobby] = useState<LobbyDetails | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [closedByHost, setClosedByHost] = useState(false);

  // só liga SSE se houver lobbyId válido
  const path = useMemo(() => {
    return lobbyId ? `/lobbies/${lobbyId}/events` : null;
  }, [lobbyId]);

  if (path) {
    useSseListener(
      path,
      {
        "lobby-init": (data: LobbyDetails) => {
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

        "player-left": (data: { username: string }) => {
          setLobby((prev) => {
            if (!prev) return prev;

            // se host saiu, marcamos como fechado
            if (data.username === prev.host) {
              setClosedByHost(true);
              return prev;
            }

            const players = prev.players ?? [];
            if (!players.includes(data.username)) return prev;

            return { ...prev, players: players.filter((p) => p !== data.username) };
          });
        },
      },
      {
        // aqui o hook fecha SSE no onerror (comportamento do useSseListener)
        onError: () => setError("Lost connection to lobby stream."),
      }
    );
  }

  return { lobby, error, closedByHost };
}
