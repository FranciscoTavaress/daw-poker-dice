package pt.isel

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.repository.game.PlayerHandsRepository

@Repository
@Profile("Jdbi")
class JdbiPlayerHandsRepository(
    private val handle: Handle,
) : PlayerHandsRepository {
    override fun insertInitialRoll(
        roundId: Int,
        playerId: Int,
        newHand: Hand,
    ) {
        handle.createUpdate(
            """
            INSERT INTO dbo.PlayersHands (
                round_id, player_id, hand, hold_mask, num_tries
            )
            VALUES (
                :roundId, :playerId, :hand, NULL, 1
            )
            
            """.trimIndent(),
        )
            .bind("roundId", roundId)
            .bind("playerId", playerId)
            .bind("hand", newHand.toString()) // ex: "AKAT9"
            .execute()
    }

    override fun insertReroll(
        roundId: Int,
        playerId: Int,
        nextTry: Int,
        newHand: Hand,
    ) {
        handle.createUpdate(
            """
            INSERT INTO dbo.PlayersHands ( round_id ,player_id, hand, hold_mask, num_tries )
            VALUES (:roundId, :playerId, :hand, NULL, :nextTry)
            """.trimIndent(),
        )
            .bind("roundId", roundId)
            .bind("playerId", playerId)
            .bind("hand", newHand.toString()) // ex: "AKAT9"
            .bind("nextTry", nextTry)
            .execute()
    }


    override fun finalizeCurrentHand(
        roundId: Int,
        playerId: Int,
    ) {
        handle.createUpdate(
            """
            UPDATE dbo.PlayersHands
            SET hold_mask = 31,               -- 11111 (todos os dados mantidos)
                updated_at = :now
            WHERE round_id = :roundId
              AND player_id = :playerId
              AND hold_mask IS NULL
            """.trimIndent(),
        )
            .bind("roundId", roundId)
            .bind("playerId", playerId)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun updateHoldMaskOfLastPlay(
        roundId: Int,
        playerId: Int,
        numTry: Int,
        holdMask: Int,
    ) {
        handle.createUpdate(
            """
            UPDATE dbo.PlayersHands
            SET hold_mask = :holdMask,
                updated_at = :now
            WHERE round_id  = :roundId
              AND player_id = :playerId
              AND num_tries = :numTry
              AND hold_mask IS NULL
            """.trimIndent(),
        )
            .bind("roundId", roundId)
            .bind("playerId", playerId)
            .bind("numTry", numTry)
            .bind("holdMask", holdMask) // 0..31
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun getLastHand(
        roundId: Int,
        playerId: Int,
    ): PlayerHand? {
        return handle.createQuery(
            """
            SELECT
                round_id,
                player_id,
                num_tries,
                hand,
                hold_mask,
                created_at
            FROM dbo.PlayersHands
            WHERE round_id = :roundId
              AND player_id = :playerId
            ORDER BY num_tries DESC
            LIMIT 1 
            """.trimIndent(),
        )
            .bind("roundId", roundId)
            .bind("playerId", playerId)
            .mapTo<PlayerHand>()
            .firstOrNull()
    }

    override fun getFinalHands(roundId: Int): List<PlayerHand> {
        return handle.createQuery(
            """
            SELECT 
                   round_id,
                   player_id,
                   num_tries,
                   hand,
                   hold_mask,
                   created_at
            FROM dbo.PlayersHands 
            WHERE round_id = :roundId
              AND hold_mask = 31           -- só mãos finalizadas (11111)
            ORDER BY player_id ASC
            """.trimIndent(),
        )
            .bind("roundId", roundId)
            .mapTo<PlayerHand>()
            .list()
    }

    override fun clear() {
        handle.createUpdate("DELETE FROM dbo.PlayerHands").execute()
    }
}
