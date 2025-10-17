package pt.isel.daw.pokerdice.repository.jdbi

import org.jdbi.v3.core.Handle
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.repository.game.RoundsRepository
import java.util.UUID

@Repository
@Profile("Jdbi")
class JdbiRoundsRepository(
    private val handle: Handle
) : RoundsRepository {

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