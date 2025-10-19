package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.Match
import java.util.UUID

interface MatchRepository  {

    fun createMatch(
        lobbyId: UUID,
        totalRounds: Int,
        ante: Int,
        currentRound: Int?,
        turnPlayerId: Int?
    ): UUID


    fun fillPlayersSeat(
        matchId: UUID,
        lobbyId: UUID,
        hostId: Int
    ) : Int

    fun finishMatch(matchId: UUID, winnerId: Int)

    fun findMatchByUIID(matchId: UUID) : Match?

    fun updateMatchOnStartRound(matchId: UUID, currentRound: Int, turnPlayerId: Int) : Unit?

    fun updateMatchOnRoundCompletion(matchId: UUID): Unit?

    fun clearTurn(matchId: UUID)

    fun updateTurn(matchId: UUID, playerId: Int)
}