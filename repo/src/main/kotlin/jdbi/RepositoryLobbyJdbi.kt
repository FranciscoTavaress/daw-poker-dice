package pt.isel.repo.jdbi

import org.jdbi.v3.core.Handle
import org.slf4j.LoggerFactory
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.user.User
import pt.isel.repo.RepositoryLobby

class RepositoryLobbyJdbi(
    private val handle: Handle,
) : RepositoryLobby {
    override fun findById(id: Int): Lobby? {
        TODO()
    }

    override fun findAll(): List<Lobby> {
        TODO()
    }

    override fun save(entity: Lobby) {
        TODO("Not yet implemented")
    }

    override fun deleteById(id: Int) {
        TODO()
    }

    override fun clear() {
        TODO()
    }

    override fun createLobby(
        name: String,
        description: String,
        host: User,
        maxPlayers: Int,
        numRounds: Int
    ): Lobby {
        TODO("Not yet implemented")
    }

    override fun joinLobby(lobbyId: Int, authUser: User): Lobby {
        TODO("Not yet implemented")
    }

    override fun exitLobby(lobbyId: Int, authUser: User) {
        TODO("Not yet implemented")
    }

    override fun findByName(name: String): Lobby? {
        TODO("Not yet implemented")
    }

    companion object {
        private val logger = LoggerFactory.getLogger(RepositoryLobbyJdbi::class.java)
    }
}