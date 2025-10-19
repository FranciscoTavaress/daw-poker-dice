package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import pt.isel.daw.pokerdice.domain.game.Player
import java.util.UUID

interface PlayersRepository {
    fun createPlayer(userId: Int, lobbyId: UUID, balance: Int): UUID

    fun findByUserIdInMatch(userId: Int, matchId: UUID) : Player?

    fun leaveLobby(userId: Int, lobbyId: UUID)

    fun isPlayerInAnyLobby(userId: Int): Boolean

    fun isPlayerInThisLobby(userId: Int, lobbyId: UUID): Boolean

    fun countPlayerInLobby(lobbyId: UUID): Int

    fun markPlayersAsPlaying(lobbyId: UUID)

    fun findPlayerByUUID(playerId:  Int): Player?

    fun updatePlayerBalance(playerId: Int, newBalance: Int): Unit

    fun updatePlayerState(playerId: Int, state: String): Unit

    fun updateGameState(playerId: Int, newState: String): Unit

    fun setAllGameState(matchId: UUID, state: String)

    fun refundAnte(matchId: UUID, ante: Int)

    fun getActivePlayersOrdered(matchId: UUID) : List<ActivePlayerMatch>

    fun excludePlayers(matchId: UUID, playerIds: List<Int>)

    fun debitBalances(matchId: UUID, playersIds: List<Int>, ante: Int)

    fun resetPlayerStates(lobbyId: UUID)
}