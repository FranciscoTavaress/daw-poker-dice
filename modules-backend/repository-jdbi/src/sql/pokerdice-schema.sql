    DROP TABLE IF EXISTS dbo.PlayersHands CASCADE;
    DROP TABLE IF EXISTS dbo.Round CASCADE;
    DROP TABLE IF EXISTS dbo.MatchPlayers CASCADE;
    DROP TABLE IF EXISTS dbo.Match CASCADE;
    DROP TABLE IF EXISTS dbo.Players CASCADE;
    DROP TABLE IF EXISTS dbo.Lobbies CASCADE;
    DROP TABLE IF EXISTS dbo.Bootstrap CASCADE;
    DROP TABLE IF EXISTS dbo.Invitations CASCADE;
    DROP TABLE IF EXISTS dbo.Tokens CASCADE;
    DROP TABLE IF EXISTS dbo.Users CASCADE;
    DROP SCHEMA IF EXISTS dbo CASCADE;
    create schema dbo;

    create table dbo.Users
    (
        id                  int generated always as identity primary key,
        username            VARCHAR(64) unique not null,
        password_validation VARCHAR(256)       not null
    );

    create table dbo.Tokens
    (
        token_validation VARCHAR(256) primary key,
        user_id          int references dbo.Users (id),
        created_at       bigint not null,
        last_used_at     bigint not null
    );

    create table dbo.Invitations
    (
        code VARCHAR(64) primary key,
        created_by int not null references dbo.Users(id),
        created_at bigint not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
        expires_at bigint not null,
        used_by int references dbo.Users(id) DEFAULT NULL,
        used_at bigint DEFAULT NULL,
        is_active boolean not null default true
    );

    -- Add bootstrap mechanism
    create table dbo.Bootstrap
    (
        id int primary key default 1 check (id = 1),
        is_bootstrapped boolean not null default false
    );

    create table dbo.Lobbies
    (
        id               UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
        name             VARCHAR(64)  not null,
        description      VARCHAR(256) not null,
        host_id          int          not null references dbo.Users(id),
        expected_players int          not null check (expected_players >= 2),
        rounds           int          not null check (rounds > 0),
        initial_balance   int          not null check (initial_balance > 0),
        ante             int          not null check (ante > 0),
        state            VARCHAR(24)  not null check (state in ('waiting', 'full', 'started', 'closed') ),
        created_at       bigint       not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
        updated_at       bigint       not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000
    );

    create table dbo.Players
    (
        id         int generated always as identity primary key,
        user_id    int not null references dbo.Users (id),
        lobby_id   UUID not null references dbo.Lobbies (id),
        state      VARCHAR(24) not null check ( state in ('waiting', 'playing', 'offline') ),
        game_state VARCHAR(24) not null check ( game_state in ('not_in_game', 'waiting_for_round', 'already_played', 'waiting_turn', 'turn', 'excluded') ),
        balance    int         not null check (balance >= 0),
        created_at bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
        updated_at bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000
    );

    create unique index players_unique_active
        on dbo.Players (user_id, lobby_id)
        where state <> 'offline';

    create table dbo.Match
    (
        id              UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
        lobby_id        UUID not null references dbo.Lobbies (id),
        state           varchar(16) not null check ( state in ('started', 'completed')),
        total_rounds    int not null,
        ante            int not null,
        current_round   int,            -- NULL se não ha ronda em curso
        turn_player_id  int references dbo.Players(id),
        winner          int references dbo.Players(id) DEFAULT NULL,
        created_at      bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
        updated_at      bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000
    );

    create table dbo.MatchPlayers
    (
        match_id   uuid not null references dbo.Match(id) on delete cascade,
        player_id  int  not null references dbo.Players(id),
        seat       int  not null,                 -- 0..n-1 (host = 0; resto 1..N-1)
        is_active  boolean not null default true, -- false quando for excluído
        primary key (match_id, player_id)
    );

    create table dbo.Round
    (
        id              int generated always as identity primary key,
        match_id        UUID not null references dbo.Match(id),
        round_idx       int not null,
        starter_seat    int not null,
        total_bet       int not null check (total_bet >= 0),           -- total_bet = ante * num_of_players_that_paid
        state           varchar(16) not null check ( state IN ('in_progress', 'done')),
        winner_id       int references dbo.Players(id),
        created_at      bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
        updated_at      bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
        unique(match_id, round_idx)
    );


    create table dbo.PlayersHands
    (
        id              int generated always as identity primary key,
        round_id        int not null references dbo.Round(id),
        player_id       int not null references dbo.Players(id),
        hand            varchar(5),
        hold_mask       smallint null check ( hold_mask IS NULL OR hold_mask between 0 and 31),
        num_tries       smallint not null check (num_tries between 1 and 3),
        created_at      bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
        updated_at      bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
        unique (round_id, player_id, num_tries)
    );