package pt.isel.daw.pokerdice.repository.jdbi

import org.jdbi.v3.core.Handle
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.repository.game.MatchRepository
import java.util.UUID

@Repository
@Profile("Jdbi")
class JdbiMatchRepository(
    private val handle: Handle
): MatchRepository {

    override fun createMatch(
        lobbyId: UUID,
        totalRounds: Int,
        ante: Int,
        currentRound: Int?,
        turnPlayerId: Int?
    ): UUID {
        val now = System.currentTimeMillis()
        val stateDb = "started"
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
        RETURNING id
        """.trimIndent()
        )
            .bind("lobbyId", lobbyId)
            .bind("state", stateDb)
            .bind("totalRounds", totalRounds)
            .bind("ante", ante)
            .bind("currentRound", currentRound)   // normalmente null na criação
            .bind("turnPlayerId", turnPlayerId)   // normalmente null na criação
            .bind("createdAt", now)
            .bind("updatedAt", now)
            .executeAndReturnGeneratedKeys("id")
            .mapTo(UUID::class.java)
            .one()
    }


    override fun fillPlayersSeat(
        matchId: UUID,
        lobbyId: UUID,
        hostId: Int
    ): Int {
        return handle.createUpdate(
            """
        INSERT INTO dbo.MatchPlayers (match_id, player_id, seat, is_active)
        SELECT
          :matchId,
          p.id AS player_id,
          ROW_NUMBER() OVER (
            ORDER BY
              CASE WHEN p.user_id = :hostUserId THEN 0 ELSE 1 END,
              p.created_at, p.id
          ) - 1 AS seat,
          TRUE
        FROM dbo.Players p
        WHERE p.lobby_id = :lobbyId
        """.trimIndent()
        )
            .bind("matchId", matchId)
            .bind("lobbyId", lobbyId)
            .bind("hostUserId", hostId)
            .execute()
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