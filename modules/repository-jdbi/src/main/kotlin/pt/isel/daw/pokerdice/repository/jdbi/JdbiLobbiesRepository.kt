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
            .bind("state", Lobby.LobbyState.WaitingForPlayers.toString())
            .bind("createdAt", now)
            .bind("updatedAt", now)
            .executeAndReturnGeneratedKeys("id")
            .mapTo(UUID::class.java)
            .one()
    }


    override fun findAll(): List<Lobby> {
        return handle.createQuery(
            """
            select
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
            from dbo.Lobbies as l
            join dbo.Users as u on l.host_id = u.id
            """.trimIndent()
        )
            .mapTo<Lobby>()
            .list() as List<Lobby>
    }

    override fun join(
        lobbyId: UUID,
        authUser: User
    ): UUID {
        /*
        insertPlayer()
        val playersInLobby = getLobbyPlayers().size
        val expectedPlayers = getLobbyExpectedPlayers()

        if(playersInLobby ==  expectedPlayers){
            val lobby = getLobby()
            updateLobbyStatus()
            insertMatch()
        }*/
        TODO()
    }

    override fun leaveLobby(lobbyId: Int, authUser: User) {
        TODO()//updatePlayerStatus()
    }

    override fun findByName(name: String): Lobby? {
        TODO("Not yet implemented")
    }

    override fun findById(id: Int): Lobby? {
        TODO("Not yet implemented")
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

}