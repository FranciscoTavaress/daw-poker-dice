package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import java.util.*

@Repository
@Profile("In-Memory")
open class MemPlayersRepository(
    private val players: MutableList<Player>,
    private val matchPlayers : MutableList<MatchPlayers>

) : PlayersRepository {
    private var playerIdCounter = 0

    override fun createPlayer(
        userId: Int,
        lobbyId: UUID,
        balance: Int,
    ): Int {
        val newPlayerId = ++playerIdCounter
        val now = System.currentTimeMillis()

        val player =
            Player(
                id = newPlayerId,
                userId = userId,
                lobbyId = lobbyId,
                state = Player.PlayerState.WaitingInLobby,
                gameState = Player.GameState.NotInGame,
                balance = balance,
                createdAt = now,
                updatedAt = now,
            )

        players.add(player)
        return newPlayerId
    }

    override fun findByUserIdInMatch(
        userId: Int,
        matchId: UUID,
    ): Player? {
        val activeMatchPlayer = matchPlayers.find {
            it.matchId == matchId && it.isActive
        }

        return players.find {
            it.userId == userId && activeMatchPlayer?.playerId == it.id
        }
    }

    override fun leaveLobby(
        userId: Int,
        lobbyId: UUID,
    ) {
        players.removeIf { it.userId == userId && it.lobbyId == lobbyId }
    }

    override fun isPlayerInAnyLobby(userId: Int): Boolean = players.any { it.userId == userId }

    override fun isPlayerInThisLobby(
        userId: Int,
        lobbyId: UUID,
    ): Boolean = players.any { it.userId == userId && it.lobbyId == lobbyId }

    override fun countPlayersInLobby(lobbyId: UUID): Int = players.count { it.lobbyId == lobbyId }

    override fun markPlayersAsPlaying(lobbyId: UUID) {
        val now = System.currentTimeMillis()
        players.replaceAll { player ->
            if (player.lobbyId == lobbyId) {
                player.copy(
                    state = Player.PlayerState.CurrentlyPlaying,
                    gameState = Player.GameState.WaitingForRound,
                    updatedAt = now,
                )
            } else {
                player
            }
        }
    }

    fun findPlayerByUUID(playerId: Int): Player? = players.find { it.id == playerId }

    override fun updatePlayerBalance(
        playerId: Int,
        newBalance: Int,
    ) {
        val now = System.currentTimeMillis()
        players.replaceAll { player ->
            if (player.id == playerId) {
                player.copy(balance = newBalance, updatedAt = now)
            } else {
                player
            }
        }
    }

    override fun updatePlayerState(
        playerId: Int,
        state: Player.GameState,
    ) {
        val now = System.currentTimeMillis()
        players.replaceAll { player ->
            if (player.id == playerId) {
                player.copy(gameState = state, updatedAt = now)
            } else {
                player
            }
        }
    }

    override fun setAllGameState(
        matchId: UUID,
        state: Player.GameState,
    ) {
        val now = System.currentTimeMillis()
        val newGameState = Player.GameState.fromDbState(state.toDbValue())
        players.replaceAll { player ->
            if (player.lobbyId == matchId) {
                player.copy(gameState = newGameState, updatedAt = now)
            } else {
                player
            }
        }
    }

    override fun refundAnte(
        matchId: UUID,
        ante: Int,
    ) {
        val now = System.currentTimeMillis()
        players.replaceAll { player ->
            if (player.lobbyId == matchId) {
                player.copy(balance = player.balance + ante, updatedAt = now)
            } else {
                player
            }
        }
    }

    override fun getActivePlayersOrdered(matchId: UUID): List<ActivePlayerMatch> =
        matchPlayers
            .filter { it.matchId == matchId && it.isActive }
            .sortedBy { it.seatNumber }
            .map { matchPlayer ->
                val player = players.find { it.id == matchPlayer.playerId }!!
                ActivePlayerMatch(matchPlayer.playerId, matchPlayer.seatNumber, player.balance)
            }



    override fun excludePlayers(
        matchId: UUID,
        playerIds: List<Int>,
    ) {
        val now = System.currentTimeMillis()
        players.replaceAll { player ->
            if (player.lobbyId == matchId && player.id in playerIds) {
                player.copy(
                    gameState = Player.GameState.Excluded,
                    updatedAt = now,
                )
            } else {
                player
            }
        }
    }

    override fun debitBalances(
        matchId: UUID,
        playersIds: List<Int>,
        ante: Int,
    ) {
        val now = System.currentTimeMillis()
        players.replaceAll { player ->
            if (player.lobbyId == matchId && player.id in playersIds) {
                player.copy(
                    balance = player.balance - ante,
                    updatedAt = now,
                )
            } else {
                player
            }
        }
    }

    override fun resetPlayerStates(lobbyId: UUID) {
        val now = System.currentTimeMillis()
        players.replaceAll { player ->
            if (player.lobbyId == lobbyId) {
                player.copy(
                    state = Player.PlayerState.WaitingInLobby,
                    gameState = Player.GameState.NotInGame,
                    updatedAt = now,
                )
            } else {
                player
            }
        }
    }
}
