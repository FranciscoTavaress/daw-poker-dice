package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import java.util.*

@Repository
@Profile("In-Memory")
class MemLobbiesRepository() : LobbiesRepository {
    override fun createLobby(
        name: String,
        description: String,
        host: User,
        expectedPlayers: Int,
        rounds: Int,
        initialBalance: Int,
        ante: Int
    ): UUID {
        TODO("Not yet implemented")
    }

    override fun updateLobbyState(lobbyId: UUID, state: String) {
        TODO("Not yet implemented")
    }

    override fun findByName(name: String): Lobby? {
        TODO("Not yet implemented")
    }

    override fun isLobbyNameTaken(name: String): Boolean {
        TODO("Not yet implemented")
    }

    override fun findLobbyByUUID(lobbyId: UUID): Lobby? {
        TODO("Not yet implemented")
    }

    override fun findAll(): List<Lobby> {
        TODO("Not yet implemented")
    }
}