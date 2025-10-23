package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.MatchPlayerTurn
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import java.util.UUID

interface MatchPlayersRepository {
    fun getActiveMatchPlayers(matchId: UUID): List<MatchPlayers>?

    fun deactivatePlayers(
        matchId: UUID,
        playerIds: List<Int>,
    ): Unit

    fun getMatchPlayers(matchId: UUID): List<MatchPlayerTurn>

    fun fillPlayersSeat(
        matchId: UUID,
        lobbyId: UUID,
        hostId: Int,
    ): Int

    fun clear()
}
