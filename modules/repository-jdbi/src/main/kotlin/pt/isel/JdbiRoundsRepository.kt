package pt.isel

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.domain.game.RoundPlayersInfo
import pt.isel.daw.pokerdice.repository.game.RoundsRepository
import java.util.UUID

@Repository
@Profile("Jdbi")
class JdbiRoundsRepository(
    private val handle: Handle,
) : RoundsRepository {
    override fun createRound(
        matchId: UUID,
        roundIdx: Int,
        starterSeat: Int,
        totalBet: Int,
    ): Int? {
        return handle.createQuery(
            """
            INSERT INTO dbo.Round (match_id, round_idx, starter_seat, total_bet, state)
            VALUES (:matchId, :roundIdx, :starterSeat, :totalBet, 'in_progress')
            RETURNING id
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("roundIdx", roundIdx)
            .bind("starterSeat", starterSeat)
            .bind("totalBet", totalBet)
            .mapTo<Int>()
            .singleOrNull()
    }

    override fun isRoundInProgress(
        matchId: UUID,
        currentRoundIdx: Int,
    ): Boolean {
        return handle.createQuery(
            """
            SELECT EXISTS (
                SELECT 1
                FROM dbo.Round
                WHERE match_id = :matchId
                  AND round_idx = :roundIdx
                  AND state = 'in_progress'
            )
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("roundIdx", currentRoundIdx)
            .mapTo<Boolean>()
            .one()
    }

    override fun getIdByMatchAndIndex(
        matchId: UUID,
        roundIdx: Int,
    ): Int? {
        return handle.createQuery(
            """
            SELECT id
            FROM dbo.Round
            WHERE match_id = :matchId
              AND round_idx = :roundIdx
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("roundIdx", roundIdx)
            .mapTo<Int>()
            .singleOrNull()
    }

    override fun getLastRound(matchId: UUID): Round? {
        return handle.createQuery(
            """
            SELECT
                id,
                match_id,
                round_idx,
                starter_seat,
                total_bet,
                state,
                winner_id,
                created_at,
                updated_at
            FROM dbo.Round
            WHERE match_id = :matchId
            ORDER BY round_idx DESC
            LIMIT 1
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .mapTo<Round>()
            .firstOrNull()
    }

    override fun findRoundById(roundId: Int): Round? {
        return handle.createQuery(
            """
            SELECT
                id,
                match_id,
                round_idx,
                starter_seat,
                total_bet,
                state,
                winner_id,
                created_at,
                updated_at
            FROM dbo.Round
            WHERE id = :roundId
            """.trimIndent(),
        )
            .bind("roundId", roundId)
            .mapTo<Round>()
            .singleOrNull()
    }

    override fun markCompleted(roundId: Int) {
        handle.createUpdate(
            """
            UPDATE dbo.Round
            SET state = 'done',
                updated_at = :now
            WHERE id = :roundId
            """.trimIndent(),
        )
            .bind("roundId", roundId)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun setWinner(
        roundId: Int,
        winnerId: Int,
    ) {
        handle.createUpdate(
            """
            UPDATE dbo.Round
            SET winner_id = :winner,
                updated_at = :now
            WHERE id = :roundId
            """.trimIndent(),
        )
            .bind("roundId", roundId)
            .bind("winner", winnerId)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun getRoundInfo(
        matchId: UUID,
        lobbyId: UUID,
        roundIndex: Int,
    ): RoundPlayersInfo {
        TODO("Not yet implemented")
    }

    override fun clear() {
        TODO("Not yet implemented")
    }
}
