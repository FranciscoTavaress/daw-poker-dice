package pt.isel

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.LobbyPlayersInfo
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import java.util.UUID

@Repository
@Profile("Jdbi")
class JdbiLobbiesRepository(
    private val handle: Handle,
) : LobbiesRepository {
    private val lobbySelectClause =
        """
        l.id as lobby_id,
        l.name as lobby_name,
        l.description as lobby_description,
        l.host_id,
        l.expected_players,
        l.rounds,
        l.initial_balance,
        l.ante,
        l.state,
        l.created_at,
        l.updated_at,
        u.id as user_id,
        u.username,
        u.password_validation
        """.trimIndent()

    override fun createLobby(
        name: String,
        description: String,
        host: User,
        expectedPlayers: Int,
        rounds: Int,
        initialBalance: Int,
        ante: Int,
    ): UUID {
        val now = System.currentTimeMillis()
        return handle.createUpdate(
            """
            INSERT INTO dbo.Lobbies (name, description, host_id, expected_players, rounds, initial_balance, ante, state, created_at, updated_at)
            VALUES (:name, :description, :host_id, :expected_players, :rounds, :initial_balance, :ante, :state, :created_at, :updated_at)
            RETURNING id
            """.trimIndent(),
        )
            .bind("name", name)
            .bind("description", description)
            .bind("host_id", host.id)
            .bind("expected_players", expectedPlayers)
            .bind("rounds", rounds)
            .bind("initial_balance", initialBalance)
            .bind("ante", ante)
            .bind("state", Lobby.LobbyState.WaitingForPlayers.toDbValue())
            .bind("created_at", now)
            .bind("updated_at", now)
            .executeAndReturnGeneratedKeys()
            .mapTo(UUID::class.java)
            .one()
    }

    override fun findByName(name: String): Lobby? {
        return handle.createQuery(
            """
            SELECT $lobbySelectClause
            FROM dbo.Lobbies as l
            JOIN dbo.Users as u ON l.host_id = u.id
            WHERE l.name = :name
            """.trimIndent(),
        )
            .bind("name", name)
            .mapTo<Lobby>()
            .singleOrNull()
    }

    override fun findAll(): List<Lobby> {
        return handle.createQuery(
            """
            SELECT $lobbySelectClause            
            FROM dbo.Lobbies AS l
            JOIN dbo.Users AS u ON l.host_id = u.id
            ORDER BY l.created_at DESC 
            """.trimIndent(),
        )
            .mapTo<Lobby>()
            .list()
    }



    override fun getLobbyInfo(lobbyId: UUID): LobbyPlayersInfo? {
        val lobbyPlayers = handle.createQuery(
            """
        SELECT 
            p.id       AS playerId,
            u.username AS username
        FROM dbo.Players p
        JOIN dbo.Users  u ON u.id = p.user_id
        WHERE p.lobby_id = :lobbyId
          AND p.state <> 'offline'
        ORDER BY p.created_at
        """.trimIndent()
        )
            .bind("lobbyId", lobbyId)
            .mapTo<LobbyPlayersInfo.PlayerInfo>()
            .list()

        if (lobbyPlayers.isEmpty()) return null

        data class LobbyHeader(val lobbyName: String, val lobbyState: String)

        val lobbyHeader = handle.createQuery(
            """
        SELECT 
            l.name  AS lobbyName,
            l.state AS lobbyState
        FROM dbo.Lobbies l
        WHERE l.id = :lobbyId
          AND l.state <> 'closed'
        """.trimIndent()
        )
            .bind("lobbyId", lobbyId)
            .mapTo<LobbyHeader>()
            .singleOrNull() ?: return null

        return LobbyPlayersInfo(
            lobbyName = lobbyHeader.lobbyName,
            lobbyState = lobbyHeader.lobbyState,
            players = lobbyPlayers
        )
    }

    override fun isLobbyNameTaken(name: String): Boolean =
        handle.createQuery(
            """
            SELECT exists(
              SELECT 1
              FROM dbo.Lobbies
              WHERE name = :name
            )
            """.trimIndent(),
        )
            .bind("name", name)
            .mapTo<Boolean>()
            .first()

    override fun findLobbyByUUID(lobbyId: UUID): Lobby? {
        return handle.createQuery(
            """
            SELECT $lobbySelectClause        
            FROM dbo.Lobbies as l
            JOIN dbo.Users as u ON l.host_id = u.id
            WHERE l.id = :lobbyId
            """.trimIndent(),
        )
            .bind("lobbyId", lobbyId)
            .mapTo<Lobby>()
            .singleOrNull()
    }

    override fun updateLobbyState(
        lobbyId: UUID,
        state: Lobby.LobbyState,
    ) {
        val now = System.currentTimeMillis()
        handle.createUpdate(
            """
            UPDATE dbo.Lobbies
            SET state = :state,
                updated_at = :now
            WHERE id = :id
            """.trimIndent(),
        )
            .bind("state", state.toDbValue()) // 'waiting' | 'full' | 'started' | 'closed'
            .bind("now", now)
            .bind("id", lobbyId)
            .execute()
    }

    override fun clear() {
        handle.createUpdate("DELETE FROM dbo.Lobbies").execute()
    }
}
