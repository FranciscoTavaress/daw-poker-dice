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
create table dbo.Lobbies
(
    id               UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
    name             VARCHAR(64)  not null,
    description      VARCHAR(256) not null,
    expected_players int          not null,
    ante             int          not null,
    state            VARCHAR(64)  not null,
    created_at       bigint       not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
    updated_at       bigint       not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000
);

create table dbo.Players
(
    id         UUID PRIMARY KEY     DEFAULT gen_random_uuid(),
    user_id    int references dbo.Users (id),
    lobby_id   UUID references dbo.Lobbies (id),
    state      VARCHAR(64) not null,
    balance    int         not null,
    created_at bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000,
    updated_at bigint      not null DEFAULT EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000
);