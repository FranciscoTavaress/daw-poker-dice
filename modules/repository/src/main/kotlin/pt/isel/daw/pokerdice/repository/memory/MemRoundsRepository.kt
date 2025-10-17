package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.repository.game.RoundsRepository
import java.util.*

@Repository
@Profile("In-Memory")
class MemRoundsRepository(): RoundsRepository {
    override fun isRoundInProgress(matchId: UUID, currentRoundIdx: Int): Boolean {
        TODO("Not yet implemented")
    }

    override fun getIdByMatchAndIndex(matchId: UUID, currentRoundIdx: Int): Int {
        TODO("Not yet implemented")
    }

    override fun getLastRound(matchId: UUID): Round? {
        TODO("Not yet implemented")
    }

    override fun createRound(
        matchId: UUID,
        roundIdx: Int,
        starterSeat: Int,
        totalBet: Int
    ): Int? {
        TODO("Not yet implemented")
    }

    override fun findRoundById(roundId: Int): Round? {
        TODO("Not yet implemented")
    }

    override fun updateRoundCompletion(roundId: Int, winnerId: Int) {
        TODO("Not yet implemented")
    }
}