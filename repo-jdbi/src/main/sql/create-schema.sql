DROP SCHEMA IF EXISTS dbo CASCADE;

-- Create the schema dbo
CREATE SCHEMA IF NOT EXISTS dbo;

-- Create table for users in the dbo schema
CREATE TABLE dbo.users
(
    id                  SERIAL PRIMARY KEY,
    name                VARCHAR(255)        NOT NULL,
    email               VARCHAR(255) UNIQUE NOT NULL,
    password_validation VARCHAR(255)        NOT NULL
);


create table dbo.Tokens
(
    token_validation VARCHAR(256) primary key,
    user_id          int references dbo.Users (id),
    created_at       bigint not null,
    last_used_at     bigint not null
);


CREATE TABLE dbo.lobby
(
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    host_id     INT          NOT NULL REFERENCES dbo.users (id) ON DELETE CASCADE,
    state       VARCHAR(20)  NOT NULL CHECK (state IN ('WaitingForPlayers', 'FullLobby', 'Closed', 'OnMatch', 'MatchFinished')),
    max_players INT          NOT NULL CHECK (max_players > 0),
    num_rounds  INT          NOT NULL CHECK (num_rounds > 0),
    joined_players INTEGER[]
);


