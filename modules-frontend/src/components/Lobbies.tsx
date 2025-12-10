import React, { useEffect, useState } from "react";
import { Link } from "react-router";
import { useSseListener } from "../hooks/useSseListener";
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

  const [search, setSearch] = useState<string>("");
  const [debouncedSearch, setDebouncedSearch] = useState<string>("");

  const [animateList, setAnimateList] = useState<boolean>(false);

  useSseListener(
    "/lobbies/events",
    {
      "lobbies-init": (data: LobbySummary[]) => {
        console.log("EVENT -> lobbies-init");
        setLobbies(data);
      },
      "lobby-added": (lobby: LobbySummary) => {
        console.log("EVENT -> lobby-added");
        setLobbies((prev) =>
          prev.some((l) => l.id === lobby.id) ? prev : [...prev, lobby]
        );
      },
      "lobby-non-available": ({ id }: { id: string }) => {
        console.log("EVENT -> lobby-non-available");
        setLobbies((prev) => prev.filter((l) => l.id !== id));
      },
    },
    {
      onError: () => setError("Lost connection to lobby stream."),
    }
  );

  // debounce da pesquisa 
  useEffect(() => {
    const tid = setTimeout(() => {
      setDebouncedSearch(search);
    }, 300);

    return () => clearTimeout(tid);
  }, [search]);

  const optimizedSearch = debouncedSearch.trim().toLowerCase();

  const filteredLobbies =
    optimizedSearch
      ? lobbies.filter((lobby) => {
          return (
            lobby.name.toLowerCase().includes(optimizedSearch) ||
            lobby.hostName.toLowerCase().includes(optimizedSearch)
          );
        })
      : lobbies;

  useEffect(() => {
    if (lobbies.length === 0) return;

    setAnimateList(true);
    const tid = setTimeout(() => setAnimateList(false), 180);
    return () => clearTimeout(tid);
  }, [optimizedSearch, lobbies.length]);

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
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search by lobby name or host…"
            className="lobbies-search-input"
          />
        </div>

        {error && <div className="lobbies-error">{error}</div>}

        {filteredLobbies.length === 0 && !error && (
          <div className="lobbies-empty">
            {lobbies.length === 0 && optimizedSearch === ""
              ? "No lobbies available right now."
              : "No lobbies match your search."}
          </div>
        )}

        {filteredLobbies.length > 0 && (
          <div
            className={`lobbies-grid ${
              animateList ? "lobbies-grid-anim" : ""
            }`}
          >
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
                    <Link
                      to={`/lobbies/${lobby.id}/view`}
                      className="lobby-view-btn"
                    >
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
