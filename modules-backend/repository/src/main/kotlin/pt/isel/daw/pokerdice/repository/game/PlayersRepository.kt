package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import pt.isel.daw.pokerdice.domain.game.Player
import java.util.UUID

interface PlayersRepository {

    fun findById(playerId: Int): Player?

    fun usernameOfPlayer(playerId: Int): String?

    fun createPlayer(
        userId: Int,
        lobbyId: UUID,
        balance: Int,
    ): Int

    fun findByUserIdInMatch(
        userId: Int,
        matchId: UUID,
    ): Player?

    fun leaveLobby(
        userId: Int,
        lobbyId: UUID,
    )

    fun isPlayerInAnyLobby(userId: Int): Boolean

    fun isPlayerInThisLobby(
        userId: Int,
        lobbyId: UUID,
    ): Boolean

    fun countPlayersInLobby(lobbyId: UUID): Int

    fun markPlayersAsPlaying(lobbyId: UUID)

    fun updatePlayerBalance(
        playerId: Int,
        amount: Int,
    ): Unit

    fun updatePlayerState(
        playerId: Int,
        state: Player.GameState,
    ): Unit

    fun setAllGameState(
        matchId: UUID,
        state: Player.GameState,
    )

    fun refundAnte(
        matchId: UUID,
        ante: Int,
    )

    fun getActivePlayersOrdered(matchId: UUID): List<ActivePlayerMatch>

    fun excludePlayers(
        matchId: UUID,
        playerIds: List<Int>,
    )

    fun debitBalances(
        matchId: UUID,
        playersIds: List<Int>,
        ante: Int,
    )
    fun getNonOfflineState(userId: Int): Pair<String, String>?

    fun updateAllPlayersState(lobbyId: UUID, state: Player.PlayerState, gameState: Player.GameState)

    fun getLobbyPlayersName(lobbyId: UUID): List<String>?
    fun findActiveGameInfoByUserId(userId: Int): Pair<UUID, UUID?>?
    fun clear()
}
