package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import java.util.*

@Repository
@Profile("In-Memory")
class MemPlayersRepository(): PlayersRepository {
    override fun createPlayer(userId: Int, lobbyId: UUID, balance: Int): UUID {
        TODO("Not yet implemented")
    }

    override fun findByUserIdInMatch(
        userId: Int,
        matchId: UUID
    ): Player? {
        TODO("Not yet implemented")
    }

    override fun leaveLobby(userId: Int, lobbyId: UUID) {
        TODO("Not yet implemented")
    }

    override fun isPlayerInAnyLobby(userId: Int): Boolean {
        TODO("Not yet implemented")
    }

    override fun isPlayerInThisLobby(userId: Int, lobbyId: UUID): Boolean {
        TODO("Not yet implemented")
    }

    override fun countPlayerInLobby(lobbyId: UUID): Int {
        TODO("Not yet implemented")
    }

    override fun markPlayersAsPlaying(lobbyId: UUID) {
        TODO("Not yet implemented")
    }

    override fun findPlayerByUUID(playerId: Int): Player? {
        TODO("Not yet implemented")
    }

    override fun updatePlayerBalance(playerId: Int, newBalance: Int) {
        TODO("Not yet implemented")
    }

    override fun updatePlayerState(playerId: Int, state: String) {
        TODO("Not yet implemented")
    }

    override fun updateGameState(playerId: Int, newState: String) {
        TODO("Not yet implemented")
    }
}