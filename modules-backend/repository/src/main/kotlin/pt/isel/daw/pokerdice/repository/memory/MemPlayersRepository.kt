package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import pt.isel.daw.pokerdice.domain.game.MatchPlayer
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import java.util.UUID

@Repository
@Profile("in-memory")
open class MemPlayersRepository(
    private val players: MutableList<Player>,
    private val users: MutableList<User>,
    private val matchPlayers: MutableList<MatchPlayer>,
) : PlayersRepository {
    private var playerIdCounter = 0

    override fun findById(playerId: Int): Player? = players.find { it.id == playerId }

    override fun usernameOfPlayer(playerId: Int): String? {
        val userIdOfPlayer = players.find { it.id == playerId }?.userId ?: return null
        return users.find { it.id == userIdOfPlayer }?.username
    }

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
        val foundPlayer = players.find { it.userId == userId && it.state is Player.PlayerState.CurrentlyPlaying }
        if (foundPlayer == null) return null

        val activeMatchPlayer =
            matchPlayers.find {
                it.matchId == matchId && it.playerId == foundPlayer.id
            }

        if (activeMatchPlayer != null) {
            return foundPlayer
        }
        return null
    }

    override fun leaveLobby(
        userId: Int,
        lobbyId: UUID,
    ) {
        val now = System.currentTimeMillis()
        players.replaceAll { player ->
            if (player.userId == userId && player.lobbyId == lobbyId) {
                player.copy(
                    state = Player.PlayerState.PlayerOffline,
                    gameState = Player.GameState.NotInGame,
                    updatedAt = now,
                )
            } else {
                player
            }
        }
    }

    override fun isPlayerInAnyLobby(userId: Int): Boolean =
        players.any {
            it.userId == userId &&
                it.state in listOf(Player.PlayerState.WaitingInLobby, Player.PlayerState.CurrentlyPlaying)
        }

    override fun isPlayerInThisLobby(
        userId: Int,
        lobbyId: UUID,
    ): Boolean =
        players.any {
            it.userId == userId &&
                it.lobbyId == lobbyId &&
                it.state in listOf(Player.PlayerState.WaitingInLobby, Player.PlayerState.CurrentlyPlaying)
        }

    override fun countPlayersInLobby(lobbyId: UUID): Int =
        players.count {
            it.lobbyId == lobbyId &&
                it.state in listOf(Player.PlayerState.WaitingInLobby, Player.PlayerState.CurrentlyPlaying)
        }

    override fun markPlayersAsPlaying(lobbyId: UUID) {
        val now = System.currentTimeMillis()
        players.replaceAll { player ->
            if (player.lobbyId == lobbyId && player.state == Player.PlayerState.WaitingInLobby) {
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

    override fun updatePlayerBalance(
        playerId: Int,
        amount: Int,
    ) {
        val now = System.currentTimeMillis()
        players.replaceAll { player ->
            if (player.id == playerId) {
                player.copy(
                    balance = player.balance + amount,
                    updatedAt = now,
                )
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
                player.copy(
                    gameState = state,
                    updatedAt = now,
                )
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
        val activePlayerIds =
            matchPlayers
                .filter { it.matchId == matchId && it.isActive }
                .map { it.playerId }
                .toSet()

        players.replaceAll { player ->
            if (player.id in activePlayerIds) {
                player.copy(
                    gameState = state,
                    updatedAt = now,
                )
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
        val activePlayerIds =
            matchPlayers
                .filter { it.matchId == matchId && it.isActive }
                .map { it.playerId }
                .toSet()

        players.replaceAll { player ->
            if (player.id in activePlayerIds) {
                player.copy(
                    balance = player.balance + ante,
                    updatedAt = now,
                )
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
        val matchPlayerIds =
            matchPlayers
                .filter { it.matchId == matchId }
                .map { it.playerId }
                .toSet()

        players.replaceAll { player ->
            if (player.id in playerIds && player.id in matchPlayerIds) {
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
        val activeMatchPlayerIds =
            matchPlayers
                .filter { it.matchId == matchId && it.isActive }
                .map { it.playerId }
                .toSet()

        players.replaceAll { player ->
            if (player.id in playersIds && player.id in activeMatchPlayerIds) {
                player.copy(
                    balance = player.balance - ante,
                    updatedAt = now,
                )
            } else {
                player
            }
        }
    }

    override fun getNonOfflineState(userId: Int): Pair<String, String>? {
        val player = players.find {
            it.userId == userId && it.state != Player.PlayerState.PlayerOffline
        } ?: return null

        return if (player.state == Player.PlayerState.CurrentlyPlaying) {
            val activeMatch = matchPlayers.find {
                it.playerId == player.id && it.isActive
            }
            if (activeMatch != null) {
                "playing" to activeMatch.matchId.toString()
            } else {
                "waiting" to player.lobbyId.toString()
            }
        } else {
            "waiting" to player.lobbyId.toString()
        }
    }

    override fun updateAllPlayersState(
        lobbyId: UUID,
        state: Player.PlayerState,
        gameState: Player.GameState
    ) {
        val now = System.currentTimeMillis()
        players.replaceAll { player ->
            if (player.lobbyId == lobbyId) {
                player.copy(
                    state = state,
                    gameState = gameState,
                    updatedAt = now,
                )
            } else {
                player
            }
        }
    }

    override fun getLobbyPlayersName(lobbyId: UUID): List<String>? {
        return players
            .filter { it.lobbyId == lobbyId && it.state != Player.PlayerState.PlayerOffline }
            .mapNotNull { player ->
                users.find { it.id == player.userId }?.username
            }
            .sorted()
    }

    override fun findActiveGameInfoByUserId(userId: Int): Pair<UUID, UUID?>? {
        val player = players.find {
            it.userId == userId &&
                    it.state in listOf(Player.PlayerState.WaitingInLobby, Player.PlayerState.CurrentlyPlaying)
        } ?: return null
        var matchId: UUID? = null
        if (player.state == Player.PlayerState.CurrentlyPlaying) {
            matchId = matchPlayers.find {
                it.playerId == player.id && it.isActive
            }?.matchId
        }
        return player.lobbyId to matchId
    }

    override fun clear() {
        players.clear()
        matchPlayers.clear()
    }
}
