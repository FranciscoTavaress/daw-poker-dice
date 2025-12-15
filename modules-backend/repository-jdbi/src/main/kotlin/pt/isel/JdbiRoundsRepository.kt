package pt.isel

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.domain.game.RoundPlayersInfo
import pt.isel.daw.pokerdice.repository.game.RoundsRepository
import pt.isel.mapper.PlayerHandInfoMapper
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
        return handle.createUpdate(
            """
            INSERT INTO dbo.Round (match_id, round_idx, starter_seat, total_bet, state)
            VALUES (:matchId, :roundIdx, :starterSeat, :totalBet, 'in_progress')
            RETURNING id
            """.trimIndent()
        )
            .bind("matchId", matchId)
            .bind("roundIdx", roundIdx)
            .bind("starterSeat", starterSeat)
            .bind("totalBet", totalBet)
            .executeAndReturnGeneratedKeys()
            .mapTo<Int>()
            .one()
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

        data class RoundHeader(val id: Int, val roundIdx: Int, val totalBet: Int, val state: String)

        val round = handle.createQuery(
            """
        SELECT
            id,
            round_idx AS roundIdx,
            total_bet AS totalBet,
            state 
        FROM dbo.Round
        WHERE match_id = :matchId AND round_idx = :roundIdx
        LIMIT 1
        """.trimIndent()
        )
            .bind("matchId", matchId)
            .bind("roundIdx", roundIndex)
            .mapTo<RoundHeader>()
            .firstOrNull()


        val showHands : Boolean = (round!!.state == "in_progress") // string hardcoded,, alterar mais tarde

        // Jogadores por ordem de seat + última mão do round
        val playersHand = handle.createQuery(
            """
            SELECT
                u.username,
                CASE
                  WHEN :showHands = TRUE
                   AND p.game_state IN ('turn','already_played')
                   AND p.game_state <> 'excluded'
                  THEN ph_last.hand
                  ELSE NULL
                END AS last_hand,
                p.balance,
                p.game_state,
                COALESCE(ph_last.num_tries, 0) AS num_tries
            FROM dbo.MatchPlayers mp
            JOIN dbo.Players p ON p.id = mp.player_id
            JOIN dbo.Users   u ON u.id = p.user_id
            LEFT JOIN (
                SELECT ph.player_id, ph.hand, ph.num_tries
                FROM dbo.PlayersHands ph
                JOIN (
                    SELECT player_id, MAX(num_tries) AS max_try
                    FROM dbo.PlayersHands
                    WHERE round_id = :roundId
                    GROUP BY player_id
                ) mx ON mx.player_id = ph.player_id
                   AND ph.round_id   = :roundId
                   AND ph.num_tries  = mx.max_try
            ) ph_last ON ph_last.player_id = p.id
            WHERE mp.match_id = :matchId
              AND mp.is_active = TRUE
            ORDER BY mp.seat ASC
            """.trimIndent()
        )
            .bind("matchId", matchId)
            .bind("roundId", round.id)
            .bind("showHands", showHands)
            .map(PlayerHandInfoMapper())
            .list()


        return RoundPlayersInfo(
            roundIdx = roundIndex,
            totalBet = round.totalBet,
            players = playersHand
        )

    }

    override fun clear() {
        handle.createUpdate("DELETE FROM dbo.Rounds").execute()
    }
}
