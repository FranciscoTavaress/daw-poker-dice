import { useState } from "react";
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
  const [closedByHost, setClosedByHost] = useState<boolean>(false);

  useSseListener(
    `/lobbies/${lobbyId}/events`,
    {
      "lobby-init": (data: LobbyDetails) => {
          console.log("EVENT VIEW-> lobby-init");
          setLobby(data);
          setClosedByHost(false)
      },

      "player-joined": (data: { username: string }) => {
        setLobby((prev) => {
            console.log("EVENT VIEW-> player-joined");
            if(!prev) return prev;
            const currentPlayers = prev.players ?? []
            if(currentPlayers.includes(data.username)) return prev;
            return { 
              ...prev, 
              players: [...currentPlayers, data.username] 
            };
        });
      },

      "player-left": (data: { username: string }) => {
        setLobby((prev) => {
            console.log("EVENT VIEW-> player-left");
            if(!prev) return prev;


            if(data.username === prev.host) {
              setClosedByHost(true);
              return prev
            }
            
            const currentPlayers = prev.players ?? []
            if(!currentPlayers.includes(data.username)) return prev;
            return { 
              ...prev, 
              players: currentPlayers.filter((p) => p !== data.username) 
            };
        });
      },

    },
    {
      onError: () => setError("Lost connection to lobby stream."),
    }
  );

  return { lobby, error, closedByHost };
}