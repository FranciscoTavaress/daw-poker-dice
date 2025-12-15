import React, { useEffect, useMemo, useState } from "react";
import { Link } from "react-router";
import { useSseListener } from "../hooks/useSseListener";
import { useLobbySubscription } from "../Sse/LobbySubscriptionContext";
import { useAuth } from "../AuthContext";
import "../styles/lobbies.css";

export interface LobbySummary {
  id: string;
  name: string;
  hostName: string;
  maxRounds: number;
}

export function Lobbies() {
  const [lobbies, setLobbies] = useState<LobbySummary[]>([]);
  const [error, setError] = useState<string | null>(null);

  const [search, setSearch] = useState("");
  const [debouncedSearch, setDebouncedSearch] = useState("");

  const [animateList, setAnimateList] = useState(false);

  const { lobbyId } = useLobbySubscription();
  const { user } = useAuth();

  useSseListener(
    "/lobbies/events",
    {
      // snapshot inicial
      "lobbies-init": (data: LobbySummary[]) => {
        setLobbies(data);
      },

      // novo lobby (evita duplicados)
      "lobby-added": (lobby: LobbySummary) => {
        setLobbies((prev) =>
          prev.some((l) => l.id === lobby.id) ? prev : [...prev, lobby]
        );
      },

      // lobby ficou indisponível
      "lobby-non-available": ({ id }: { id: string }) => {
        setLobbies((prev) => prev.filter((l) => l.id !== id));
      },
    },
    {
      onError: () => setError("Lost connection to lobby stream."),
    }
  );

  // debounce da pesquisa (para não filtrar a cada tecla)
  useEffect(() => {
    const tid = window.setTimeout(() => setDebouncedSearch(search), 300);
    return () => window.clearTimeout(tid);
  }, [search]);

  const optimizedSearch = debouncedSearch.trim().toLowerCase();

  // esconder o meu próprio lobby (se estiver num)
  const myLobbyId = lobbyId ?? user?.lobbyId ?? null;

  const filteredLobbies = useMemo(() => {
    const visible = myLobbyId ? lobbies.filter((l) => l.id !== myLobbyId) : lobbies;

    if (!optimizedSearch) return visible;

    return visible.filter((l) => {
      return (
        l.name.toLowerCase().includes(optimizedSearch) ||
        l.hostName.toLowerCase().includes(optimizedSearch)
      );
    });
  }, [lobbies, myLobbyId, optimizedSearch]);

  // pequena animação ao mudar pesquisa/lista
  useEffect(() => {
    if (filteredLobbies.length === 0) return;

    setAnimateList(true);
    const tid = window.setTimeout(() => setAnimateList(false), 180);
    return () => window.clearTimeout(tid);
  }, [optimizedSearch, filteredLobbies.length]);

  const onSearchChange = (e: React.ChangeEvent<HTMLInputElement>) =>
    setSearch(e.target.value);

  // usado só para o texto "empty"
  const visibleCount = myLobbyId ? lobbies.filter((l) => l.id !== myLobbyId).length : lobbies.length;

  return (
    <div className="lobbies-container">
      <div className="lobbies-panel screen-fade">
        <div className="lobbies-header">
          <h2 className="lobbies-title">Lobbies</h2>
          <p className="lobbies-subtitle">
            Browse and search Chelas Poker Dice lobbies in real-time.
          </p>
        </div>

        <div className="lobbies-toolbar">
          <input
            type="text"
            value={search}
            onChange={onSearchChange}
            placeholder="Search by lobby name or host…"
            className="lobbies-search-input"
          />
        </div>

        {error && <div className="lobbies-error">{error}</div>}

        {filteredLobbies.length === 0 && !error && (
          <div className="lobbies-empty">
            {visibleCount === 0 && optimizedSearch === ""
              ? "No lobbies available right now."
              : "No lobbies match your search."}
          </div>
        )}

        {filteredLobbies.length > 0 && (
          <div className={`lobbies-grid ${animateList ? "lobbies-grid-anim" : ""}`}>
            {filteredLobbies.map((lobby) => {
              const hostInitial = lobby.hostName.charAt(0).toUpperCase();

              return (
                <div key={lobby.id} className="lobby-card">
                  <div className="lobby-card-main">
                    <div className="lobby-avatar-circle">
                      <span>{hostInitial}</span>
                    </div>

                    <div className="lobby-card-info">
                      <h3 className="lobby-name">{lobby.name}</h3>
                      <p className="lobby-host">
                        Host: <span>{lobby.hostName}</span>
                      </p>
                      <p className="lobby-meta">
                        Max rounds: <span>{lobby.maxRounds}</span>
                      </p>
                    </div>
                  </div>

                  <div className="lobby-card-footer">
                    <Link to={`/lobbies/${lobby.id}/view`} className="lobby-view-btn">
                      View
                    </Link>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}
