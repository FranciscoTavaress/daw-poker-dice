package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.domain.game.RoundPlayersInfo
import java.util.UUID

interface RoundsRepository {
    fun isRoundInProgress(
        matchId: UUID,
        currentRoundIdx: Int,
    ): Boolean

    fun getIdByMatchAndIndex(
        matchId: UUID,
        roundIdx: Int,
    ): Int?

    fun getLastRound(matchId: UUID): Round?

    fun createRound(
        matchId: UUID,
        roundIdx: Int,
        starterSeat: Int,
        totalBet: Int,
    ): Int?

    fun findRoundById(roundId: Int): Round?

    fun markCompleted(roundId: Int)

    fun setWinner(
        roundId: Int,
        winnerId: Int,
    )

    fun getRoundInfo(
        matchId: UUID,
        lobbyId: UUID,
        roundIndex: Int,
    ): RoundPlayersInfo

    fun clear()
}
