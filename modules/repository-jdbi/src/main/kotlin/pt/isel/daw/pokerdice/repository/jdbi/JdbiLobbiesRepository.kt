package pt.isel.daw.pokerdice.repository.jdbi

import org.jdbi.v3.core.Handle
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
        expectedPlayers: Int,
        rounds: Int,
        ante: Int
    ): UUID {
        val now = System.currentTimeMillis()

        return handle.createUpdate(
            """
            INSERT INTO Lobbies (name, description, expectedPlayers, ante, state,created_at, updated_at)
            VALUES (:name, :description, :expectedPlayers, :ante, :rounds, :state, :createdAt, :updatedAt)
            """.trimIndent()
        )
            .bind("name", name)
            .bind("description", description)
            .bind("expectedPlayers", expectedPlayers)
            .bind("ante", ante)
            .bind("state", Lobby.LobbyState.WaitingForPlayers.toString())
            .bind("createdAt", now)
            .bind("updatedAt", now)
            .executeAndReturnGeneratedKeys("id")
            .mapTo(UUID::class.java)
            .one()
    }

    override fun join(
        lobbyId: Int,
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

    override fun findAll(): List<Lobby> {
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