package pt.isel.daw.pokerdice.repository.jdbi

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.kotlin.mapTo
import pt.isel.daw.pokerdice.domain.sketch.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import java.util.UUID


class JdbiLobbiesRepository(
    private val handle: Handle
) : LobbiesRepository {


    private val lobbySelectClause = """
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
        ante: Int
    ): UUID {
        val now = System.currentTimeMillis()
        val stateDb = "waiting"
        return handle.createUpdate(
            """
            INSERT INTO dbo.Lobbies (name, description, host_id, expected_players, rounds, initial_balance, ante, state, created_at, updated_at)
            VALUES (:name, :description, :host_id, :expectedPlayers, :rounds, :initialBalance, :ante, :state, :createdAt, :updatedAt)
            """.trimIndent()
        )
            .bind("name", name)
            .bind("description", description)
            .bind("host_id", host.id)
            .bind("expectedPlayers", expectedPlayers)
            .bind("rounds", rounds)
            .bind("initialBalance", initialBalance)
            .bind("ante", ante)
            .bind("state", stateDb)
            .bind("createdAt", now)
            .bind("updatedAt", now)
            .executeAndReturnGeneratedKeys("id")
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
        """.trimIndent()
        )
            .bind("name", name)
            .mapTo<Lobby>()
            .singleOrNull()
    }

    override fun findAll(): List<Lobby> =
        handle.createQuery(
            """
            select $lobbySelectClause            
            from dbo.Lobbies as l
            join dbo.Users as u on l.host_id = u.id
            order by l.created_at desc
            """.trimIndent()
        )
            .mapTo<Lobby>()
            .list() as List<Lobby>


    override fun isLobbyNameTaken(name: String): Boolean =
        handle.createQuery(
            """
        select exists(
          select 1
          from dbo.Lobbies
          where name = :name
        )
        """.trimIndent()
        )
            .bind("name", name)
            .mapTo<Boolean>()
            .first()


    override fun findLobbyByUUID(lobbyId: UUID) : Lobby? {
        return handle.createQuery(
            """
        SELECT $lobbySelectClause        
        FROM dbo.Lobbies as l
        JOIN dbo.Users as u ON l.host_id = u.id
        WHERE l.id = :lobbyId
        """.trimIndent()
        )
            .bind("lobbyId", lobbyId)
            .mapTo<Lobby>()
            .singleOrNull()
    }

    override fun updateLobbyState(lobbyId: UUID, state: String) {
        val now = System.currentTimeMillis()
        handle.createUpdate(
            """
        UPDATE dbo.Lobbies
        SET state = :state,
            updated_at = :now
        WHERE id = :id
        """.trimIndent()
        )
            .bind("state", state)   // 'waiting' | 'full' | 'started' | 'closed'
            .bind("now", now)
            .bind("id", lobbyId)
            .execute()
    }

    override fun save(entity: Lobby) {
        TODO("Not yet implemented")
    }

    override fun deleteById(id: Int) {
        TODO("Not yet implemented")
    }

    override fun clear() {
        TODO("Not yet implemented")
    }

    override fun findById(id: Int): Lobby? {
        TODO("Not yet implemented")
    }

}