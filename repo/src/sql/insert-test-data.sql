BEGIN;


-- Insert into dbo.users and get the generated ID
WITH inserted_user AS (
INSERT INTO dbo.users (name, email, password_validation)
VALUES ('Paul Atreides', 'paul@atreides.com', 'muadib')
    RETURNING id
    )

INSERT INTO dbo.lobby (name, description, host_id, state, max_players, num_rounds)
VALUES ('Sporting Lobby', 'Lobby Martim', 1, 'WaitingForPlayers', 4, 3);


COMMIT;
