package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.Player
import java.util.UUID

interface PlayersRepository {
    fun createPlayer(userId: Int, lobbyId: UUID, balance: Int): UUID

    fun findByUserIdInMatch(userId: Int, matchId: UUID) : Player?

    fun leaveLobby(userId: Int, lobbyId: UUID)

    fun isPlayerInAnyLobby(userId: Int): Boolean

    fun isPlayerInThisLobby(userId: Int, lobbyId: UUID): Boolean

    fun alreadyUsedThreeTries(userId: Int, matchId: UUID) : Boolean

    fun countPlayerInLobby(lobbyId: UUID): Int

    fun markPlayersAsPlaying(lobbyId: UUID)

    fun findPlayerByUUID(playerId: UUID): Player?

    fun updatePlayerBalance(playerId: UUID, newBalance: Int): Unit

    fun updateGameState(playerId: UUID, state: String): Unit
}