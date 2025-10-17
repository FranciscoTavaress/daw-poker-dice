package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import java.util.UUID

interface MatchPlayersRepository {

    fun getActiveMatchPlayers(matchId: UUID): Array<MatchPlayers>?

    fun deactivatePlayer(playerId: UUID, matchId: UUID): Unit
}