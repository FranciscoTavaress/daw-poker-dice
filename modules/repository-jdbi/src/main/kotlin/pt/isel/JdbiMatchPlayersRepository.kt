package pt.isel

import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.MatchPlayerTurn
import pt.isel.daw.pokerdice.domain.game.MatchPlayer
import pt.isel.daw.pokerdice.repository.game.MatchPlayersRepository
import java.util.UUID

@Repository
@Profile("Jdbi")
class JdbiMatchPlayersRepository(
    private val handle: Handle,
) : MatchPlayersRepository {

    override fun getActiveMatchPlayers(matchId: UUID): List<MatchPlayer>? {
        return handle.createQuery(
            """
            SELECT 
                mp.match_id,
                mp.player_id,
                mp.seat,
                mp.is_active
            FROM dbo.MatchPlayers mp
            WHERE mp.match_id = :matchId 
              AND mp.is_active = TRUE
            ORDER BY mp.seat ASC
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .mapTo<MatchPlayer>()
            .list()
            .takeIf { it.isNotEmpty() }
    }

    override fun deactivatePlayers(
        matchId: UUID,
        playerIds: List<Int>,
    ) {
        if(playerIds.isEmpty()) return

        // Criamos manualmente um array SQL (int4[]) porque o JDBI não converte List<Int> automaticamente para ARRAY em Postgres
        val sqlArray = handle.connection.createArrayOf("int4", playerIds.toTypedArray())

        handle.createUpdate(
            """
            UPDATE dbo.MatchPlayers
            SET is_active = FALSE
            WHERE match_id = :matchId
                AND is_active = TRUE
                AND player_id = ANY(:playerIds)
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("playerIds",sqlArray)
            .execute()
    }

    override fun getMatchPlayers(matchId: UUID): List<MatchPlayerTurn> {
        return handle.createQuery(
            """
            SELECT
                mp.player_id,
                mp.seat,
                mp.is_active,
                p.game_state
            FROM dbo.MatchPlayers mp
            JOIN dbo.Players p ON p.id = mp.player_id
            WHERE mp.match_id = :matchId
            ORDER BY mp.seat ASC
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .mapTo<MatchPlayerTurn>()
            .list()
    }

    // ordenar players de acordo com entrada no lobby ( created_at ), host possui seat=0, ou seja, vai ser o primeiro a jogar na primeira ronda
    override fun fillPlayersSeat(
        matchId: UUID,
        lobbyId: UUID,
        hostId: Int,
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
            """.trimIndent(),
        )
            .bind("matchId", matchId)
            .bind("lobbyId", lobbyId)
            .bind("hostUserId", hostId)
            .execute()
    }

    override fun clear() {
        TODO("Not yet implemented")
    }
}
