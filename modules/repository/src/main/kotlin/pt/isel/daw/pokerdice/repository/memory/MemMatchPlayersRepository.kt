package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.MatchPlayerTurn
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.repository.game.MatchPlayersRepository
import java.util.UUID

@Repository
@Profile("in-memory")
open class MemMatchPlayersRepository(
    private val matchPlayers: MutableList<MatchPlayers>,
    private val players: MutableList<Player>,
) : MatchPlayersRepository {
    override fun getActiveMatchPlayers(matchId: UUID): List<MatchPlayers>? {
        val activePlayers =
            matchPlayers
                .filter { it.matchId == matchId && it.isActive }
                .sortedBy { it.seatNumber }

        return activePlayers.ifEmpty { null }
    }

    override fun deactivatePlayers(
        matchId: UUID,
        playerIds: List<Int>,
    ) {
        matchPlayers.replaceAll { matchPlayer ->
            if (matchPlayer.matchId == matchId && matchPlayer.playerId in playerIds) {
                matchPlayer.copy(isActive = false)
            } else {
                matchPlayer
            }
        }
    }

    override fun getMatchPlayers(matchId: UUID): List<MatchPlayerTurn> {
        return matchPlayers
            .filter { it.matchId == matchId }
            .sortedBy { it.seatNumber }
            .map { matchPlayer ->
                val player = players.find { it.id == matchPlayer.playerId }
                MatchPlayerTurn(
                    playerId = matchPlayer.playerId,
                    seat = matchPlayer.seatNumber,
                    isActive = matchPlayer.isActive,
                    gameState = player?.gameState ?: Player.GameState.WaitingForRound,
                )
            }
    }

    override fun fillPlayersSeat(
        matchId: UUID,
        lobbyId: UUID,
        hostId: Int,
    ): Int {
        matchPlayers.removeAll { it.matchId == matchId }

        val lobbyPlayers =
            players
                .filter { it.lobbyId == lobbyId }
                .sortedWith(
                    compareBy(
                        { it.userId != hostId },
                        { it.createdAt },
                        { it.id },
                    ),
                )

        val playersToAdd =
            lobbyPlayers.mapIndexed { index, player ->
                MatchPlayers(
                    matchId = matchId,
                    playerId = player.id,
                    seatNumber = index,
                    isActive = true,
                )
            }

        matchPlayers.addAll(playersToAdd)
        return playersToAdd.size
    }

    override fun clear() {
        matchPlayers.clear()
        players.clear()
    }
}
