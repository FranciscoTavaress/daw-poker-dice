package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.domain.game.TurnRow
import java.util.UUID

interface MatchPlayersRepository {

    fun getActiveMatchPlayers(matchId: UUID): List<MatchPlayers>

    fun deactivatePlayers(matchId: UUID, playerIds: List<Int>): Unit

    fun getMatchPlayers(matchId: UUID) : List<TurnRow>
}