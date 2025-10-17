package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.Round
import java.util.UUID
import javax.annotation.processing.Completion

interface RoundsRepository {

    fun isRoundInProgress(matchId: UUID, currentRoundIdx: Int) : Boolean

    fun getIdByMatchAndIndex(matchId: UUID, currentRoundIdx: Int) : Int?

    fun getLastRound(matchId: UUID) : Round?

    fun createRound(matchId: UUID, roundIdx: Int, starterSeat: Int, totalBet: Int) : Int?

    fun findRoundById(roundId: Int): Round?

    fun updateRoundCompletion(roundId: Int, winnerId: Int): Unit?
}