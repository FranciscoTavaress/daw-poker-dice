package pt.isel.daw.pokerdice.repository.jdbi

import org.jdbi.v3.core.Handle
import pt.isel.daw.pokerdice.repository.game.RoundsRepository
import java.util.UUID

class JdbiRoundsRepository(
    private val handle: Handle
) : RoundsRepository {

    override fun isRoundInProgress(matchId: UUID, currentRoundIdx: Int): Boolean {
        TODO("Not yet implemented")
    }

    override fun getIdByMatchAndIndex(matchId: UUID, currentRoundIdx: Int): Int {
        TODO("Not yet implemented")
    }
}