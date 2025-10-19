package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.repository.game.MatchRepository
import java.util.*

@Repository
@Profile("In-Memory")
class MemMatchRepository(
    private val matches: MutableList<Match>,
) : MatchRepository {
    override fun createMatch(
        lobbyId: UUID,
        totalRounds: Int,
        ante: Int,
        currentRound: Int?,
        turnPlayerId: Int?,
    ): UUID {
        val matchId = UUID.randomUUID()
        val now = System.currentTimeMillis()

        val match =
            Match(
                id = matchId,
                lobbyId = lobbyId,
                status = Match.MatchStatus.Started,
                totalRounds = totalRounds,
                ante = ante,
                currentRound = currentRound,
                turnPlayerId = turnPlayerId,
                winner = null,
                createdAt = now,
                updatedAt = now,
            )

        matches.add(match)
        return matchId
    }

    override fun finishMatch(
        matchId: UUID,
        winnerId: Int?,
    ) {
        val match = matches.find { it.id == matchId }
        match?.let {
            matches.remove(it)
            matches.add(
                it.copy(
                    status = Match.MatchStatus.Completed,
                    winner = winnerId,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    override fun findMatchByUUID(matchId: UUID): Match? = matches.find { it.id == matchId }

    override fun updateMatchOnStartRound(
        matchId: UUID,
        currentRound: Int,
        turnPlayerId: Int,
    ) {
        val match = matches.find { it.id == matchId }
        match?.let {
            matches.remove(it)
            matches.add(
                it.copy(
                    currentRound = currentRound,
                    turnPlayerId = turnPlayerId,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

     fun updateMatchOnRoundCompletion(matchId: UUID) {
        val match = matches.find { it.id == matchId }
        match?.let {
            val newCurrentRound = (it.currentRound ?: 0) + 1
            val isMatchComplete = newCurrentRound > it.totalRounds

            matches.remove(it)
            matches.add(
                it.copy(
                    currentRound = if (isMatchComplete) it.totalRounds else newCurrentRound,
                    turnPlayerId = null, // Clear turn when round completes
                    status = if (isMatchComplete) Match.MatchStatus.Completed else it.status,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    override fun clearTurn(matchId: UUID) {
        val match = matches.find { it.id == matchId }
        match?.let {
            matches.remove(it)
            matches.add(
                it.copy(
                    turnPlayerId = null,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    override fun updateTurn(
        matchId: UUID,
        playerId: Int,
    ) {
        val match = matches.find { it.id == matchId }
        match?.let {
            matches.remove(it)
            matches.add(
                it.copy(
                    turnPlayerId = playerId,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    override fun findActiveByLobby(lobbyId: UUID): Match? =
        matches.find { it.lobbyId == lobbyId && it.isStarted && !it.isCompleted}
}
