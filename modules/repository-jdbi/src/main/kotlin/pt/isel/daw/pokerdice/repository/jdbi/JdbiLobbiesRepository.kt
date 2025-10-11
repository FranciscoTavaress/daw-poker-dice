package pt.isel.daw.pokerdice.repository.jdbi

import org.jdbi.v3.core.Handle
import pt.isel.daw.pokerdice.domain.sketch.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.LobbiesRepository


class JdbiLobbiesRepository(
    private val handle: Handle
) : LobbiesRepository {



    override fun createLobby(
        name: String,
        description: String,
        host: User,
        expectedPlayers: Int,
        rounds: Int,
        ante: Int
    ): Int {
        TODO("Not yet implemented")
    }

    override fun join(
        lobbyId: Int,
        authUser: User
    ): Int {
        TODO("Not yet implemented")
    }

    override fun exitLobby(lobbyId: Int, authUser: User) {
        TODO("Not yet implemented")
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