package pt.isel

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.repository.game.MatchRepository
import java.util.UUID

@Repository
@Profile("Jdbi")
class JdbiMatchRepository(
    private val handle: Handle,
) : MatchRepository {
    private val matchSelectClause =
        """
        id,
        lobby_id,
        state,
        total_rounds,
        ante,
        current_round,
        turn_player_id,
        winner,
        created_at,
        updated_at
        """.trimIndent()

    override fun createMatch(
        lobbyId: UUID,
        totalRounds: Int,
        ante: Int,
        currentRound: Int?,
        turnPlayerId: Int?,
    ): UUID {
        val now = System.currentTimeMillis()
        return handle.createUpdate(
            """
            INSERT INTO dbo.Match (
                lobby_id, state, total_rounds, ante,
                current_round, turn_player_id,
                created_at, updated_at
            )
            VALUES (
                :lobbyId, :state, :totalRounds, :ante,
                :currentRound, :turnPlayerId,
                :createdAt, :updatedAt
            )
            """.trimIndent(),
        )
            .bind("lobbyId", lobbyId)
            .bind("state", Match.MatchStatus.Started.toDbValue())
            .bind("totalRounds", totalRounds)
            .bind("ante", ante)
            .bind("currentRound", currentRound) // normalmente null na criação
            .bind("turnPlayerId", turnPlayerId) // normalmente null na criação
            .bind("createdAt", now)
            .bind("updatedAt", now)
            .executeAndReturnGeneratedKeys("id")
            .mapTo(UUID::class.java)
            .one()
    }

    override fun finishMatch(
        matchId: UUID,
        winnerId: Int?,
    ) {
        handle.createUpdate(
            """
            UPDATE dbo.Match
            SET state = 'completed',
                winner = :winner,
                turn_player_id = NULL,
                current_round = NULL,
                updated_at = :now
            WHERE id = :matchId
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("winner", winnerId)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun findMatchByUUID(matchId: UUID): Match? {
        return handle.createQuery(
            """
            SELECT $matchSelectClause
            FROM dbo.Match
            WHERE id = :matchId
            LIMIT 1
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .mapTo<Match>()
            .firstOrNull()
    }

    override fun updateMatchOnStartRound(
        matchId: UUID,
        currentRound: Int,
        turnPlayerId: Int,
    ) {
        handle.createUpdate(
            """
            UPDATE dbo.Match
            SET current_round  = :currentRound,
                turn_player_id = :turnPlayerId,
                updated_at     = :now
            WHERE id = :matchId
              AND state = 'started'
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("currentRound", currentRound)
            .bind("turnPlayerId", turnPlayerId)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun clearTurn(matchId: UUID) {
        handle.createUpdate(
            """
            UPDATE dbo.Match
            SET turn_player_id = NULL,
                updated_at = :now
            WHERE id = :matchId
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun updateTurn(
        matchId: UUID,
        nextPlayerId: Int,
    ) {
        handle.createUpdate(
            """
            UPDATE dbo.Match
            SET turn_player_id = :nextPlayerId,
                updated_at = :now
            WHERE id = :matchId
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("nextPlayerId", nextPlayerId)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

    override fun findActiveByLobby(lobbyId: UUID): Match? {
        return handle.createQuery(
            """
            SELECT $matchSelectClause
            FROM dbo.Match
            WHERE lobby_id = :lobbyId
              AND state = 'started'
            LIMIT 1
            """.trimIndent(),
        )
            .bind("lobbyId", lobbyId)
            .mapTo<Match>()
            .firstOrNull()
    }


    override fun clear() {
        handle.createUpdate("DELETE FROM dbo.Match").execute()
    }
}
