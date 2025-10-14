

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

-- timeout por fazer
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
    game_state VARCHAR(24) not null check ( game_state in ('active', 'folded', 'all-in', 'out') ),
    balance    int         not null check (balance >= 0),
    created_at bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
    updated_at bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
    unique (user_id, lobby_id)
);

create table dbo.PlayersHands
(
  hand ,
  player_id,
  round_id,
  nOfTry
);


create table dbo.Round
(
    id,
    match_id,
    --winner
);


create table dbo.Ranking
(
    id,
    round_id,
    playier_id,
    position,

);


create table dbo.Match
(
    id,
    lobby_id,
    players_sequence,
    starter,
    turn
)