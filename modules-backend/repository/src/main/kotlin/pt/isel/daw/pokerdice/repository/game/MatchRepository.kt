package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.Match
import java.util.UUID

interface MatchRepository {
    fun createMatch(
        lobbyId: UUID,
        totalRounds: Int,
        ante: Int,
        currentRound: Int?,
        turnPlayerId: Int?,
    ): UUID

    fun finishMatch(
        matchId: UUID,
        winnerId: Int?,
    )

    fun findMatchByUUID(matchId: UUID): Match?

    fun updateMatchOnStartRound(
        matchId: UUID,
        currentRound: Int,
        turnPlayerId: Int,
    ): Unit?

    fun clearTurn(matchId: UUID)

    fun updateTurn(
        matchId: UUID,
        nextPlayerId: Int,
    )

    fun findActiveByLobby(lobbyId: UUID): Match?

    fun clear()
}
