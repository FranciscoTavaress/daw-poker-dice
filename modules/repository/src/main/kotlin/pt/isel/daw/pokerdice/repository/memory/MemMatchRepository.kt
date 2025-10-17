package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.repository.game.MatchRepository
import java.util.*

@Repository
@Profile("In-Memory")
class MemMatchRepository(): MatchRepository {
    override fun createMatch(
        lobbyId: UUID,
        totalRounds: Int,
        ante: Int,
        currentRound: Int?,
        turnPlayerId: Int?
    ): UUID {
        TODO("Not yet implemented")
    }

    override fun fillPlayersSeat(matchId: UUID, lobbyId: UUID, hostId: Int): Int {
        TODO("Not yet implemented")
    }

    override fun findMatchByUIID(matchId: UUID): Match? {
        TODO("Not yet implemented")
    }

    override fun updateMatchOnStartRound(matchId: UUID, currentRound: Int, turnPlayerId: Int) {
        TODO("Not yet implemented")
    }

    override fun updateMatchOnRoundCompletion(matchId: UUID) {
        TODO("Not yet implemented")
    }
}