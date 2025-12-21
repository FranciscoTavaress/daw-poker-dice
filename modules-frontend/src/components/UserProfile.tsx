import React, { useEffect, useState } from "react";
import { useAuth } from "../AuthContext";
import { userApi, UserStats } from "../api/userApi";
import { ApiError } from "../utils/apiErrors";

import "../styles/userProfile.css";

export function UserProfile() {
    const { user, isLoading } = useAuth();

    const [stats, setStats] = useState<UserStats | null>(null);
    const [statsLoading, setStatsLoading] = useState(false);
    const [statsError, setStatsError] = useState<string | null>(null);

    useEffect(() => {
        // só faz sentido pedir stats quando já temos o user carregado
        if (isLoading) return;
        if (!user) return;

        let cancelled = false;

        (async () => {
            setStatsLoading(true);
            setStatsError(null);

            try {
                const data = await userApi.getMyStats();
                if (!cancelled) setStats(data);
            } catch (err) {
                if (cancelled) return;

                if (err instanceof ApiError) setStatsError(err.message);
                else setStatsError("Failed to load stats.");
            } finally {
                if (!cancelled) setStatsLoading(false);
            }
        })();

        return () => {
            cancelled = true;
        };
    }, [isLoading, user]);

    if (isLoading) {
        return (
            <div className="user-profile-container">
                <div className="user-profile-loading">Loading profile…</div>
            </div>
        );
    }

    const initial = (user?.username?.[0] ?? "?").toUpperCase();

    return (
        <div className="user-profile-container">
            <div className="user-profile-card">
                <div className="user-profile-header">
                    <div className="user-avatar-glow">
                        <span>{initial}</span>
                    </div>
                    <div>
                        <h2 className="user-profile-title">My Profile</h2>
                        <p className="user-profile-subtitle">
                            Welcome back,{" "}
                            <span className="user-highlight">{user?.username}</span>!
                        </p>
                    </div>
                </div>

                <div className="user-profile-divider" />

                <div className="user-profile-grid">
                    <div className="user-profile-field">
                        <span className="field-label">Player ID</span>
                        <span className="field-value">#{user?.id}</span>
                    </div>

                    <div className="user-profile-field">
                        <span className="field-label">Username</span>
                        <span className="field-value">{user?.username}</span>
                    </div>
                </div>

                <div className="user-profile-divider" />

                {/* STATS */}
                <div className="user-profile-stats-header">
                    <h3 className="user-profile-stats-title">Stats</h3>
                    <p className="user-profile-stats-subtitle">
                        Your lifetime heat 🔥
                    </p>
                </div>

                {statsLoading && (
                    <div className="user-profile-loading">Loading stats…</div>
                )}

                {statsError && (
                    <div className="user-profile-error">{statsError}</div>
                )}

                {!statsLoading && !statsError && stats && (
                    <div className="user-profile-stats-grid">
                        <Stat label="Rounds Won" value={stats["Rounds Won"]} />
                        <Stat label="Lobbies Hosted" value={stats["Lobbies Hosted"]} />
                        <Stat label="Invites Sent" value={stats["Invites Sent"]} />
                        <Stat label="Five of a Kinds" value={stats["Five of a Kinds"]} />
                    </div>
                )}

                {!statsLoading && !statsError && !stats && (
                    <p className="user-profile-hint">
                        No stats yet — go play and farm some numbers
                    </p>
                )}
            </div>
        </div>
    );
}

function Stat({ label, value }: { label: string; value: string }) {
    return (
        <div className="user-profile-stat">
            <span className="stat-label">{label}</span>
            <span className="stat-value">{value}</span>
        </div>
    );
}