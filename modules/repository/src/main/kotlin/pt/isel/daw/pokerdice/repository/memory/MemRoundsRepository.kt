package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.repository.game.RoundsRepository
import java.util.UUID

@Repository
@Profile("in-memory")
open class MemRoundsRepository(
    private val rounds: MutableList<Round>,
) : RoundsRepository {
    private var roundIdCounter = 0

    override fun isRoundInProgress(
        matchId: UUID,
        currentRoundIdx: Int,
    ): Boolean {
        return rounds.any {
            it.matchId == matchId &&
                it.roundIdx == currentRoundIdx &&
                it.state == Round.RoundState.InProgress
        }
    }

    override fun getIdByMatchAndIndex(
        matchId: UUID,
        roundIdx: Int,
    ): Int? =
        rounds
            .find { it.matchId == matchId && it.roundIdx == roundIdx }
            ?.id

    override fun getLastRound(matchId: UUID): Round? =
        rounds
            .filter { it.matchId == matchId }
            .maxByOrNull { it.roundIdx }

    override fun createRound(
        matchId: UUID,
        roundIdx: Int,
        starterSeat: Int,
        totalBet: Int,
    ): Int? {
        val newRoundId = ++roundIdCounter
        val now = System.currentTimeMillis()

        val round =
            Round(
                id = newRoundId,
                matchId = matchId,
                roundIdx = roundIdx,
                starterSeat = starterSeat,
                totalBet = totalBet,
                state = Round.RoundState.InProgress,
                winnerId = null,
                createdAt = now,
                updatedAt = now,
            )

        rounds.add(round)
        return newRoundId
    }

    override fun findRoundById(roundId: Int): Round? = rounds.find { it.id == roundId }

    fun updateRoundCompletion(
        roundId: Int,
        winnerId: Int,
    ) {
        val now = System.currentTimeMillis()
        rounds.replaceAll { round ->
            if (round.id == roundId) {
                round.copy(
                    state = Round.RoundState.Done,
                    winnerId = winnerId,
                    updatedAt = now,
                )
            } else {
                round
            }
        }
    }

    override fun markCompleted(roundId: Int) {
        val now = System.currentTimeMillis()
        rounds.replaceAll { round ->
            if (round.id == roundId) {
                round.copy(
                    state = Round.RoundState.Done,
                    updatedAt = now,
                )
            } else {
                round
            }
        }
    }

    override fun setWinner(
        roundId: Int,
        winnerId: Int,
    ) {
        val now = System.currentTimeMillis()
        rounds.replaceAll { round ->
            if (round.id == roundId) {
                round.copy(
                    winnerId = winnerId,
                    updatedAt = now,
                )
            } else {
                round
            }
        }
    }

    override fun clear() {
        rounds.clear()
    }
}
