package pt.isel.mapper

import org.jdbi.v3.core.mapper.RowMapper
import org.jdbi.v3.core.statement.StatementContext
import pt.isel.daw.pokerdice.domain.game.MatchPlayer
import java.sql.ResultSet
import java.util.UUID


class MatchPlayerMapper : RowMapper<MatchPlayer> {
    override fun map(
        rs: ResultSet,
        ctx: StatementContext?
    ): MatchPlayer {
        return MatchPlayer(
            matchId = rs.getObject("match_id", UUID::class.java),
            playerId = rs.getInt("player_id"),
            seatNumber = rs.getInt("seat"),
            isActive = rs.getBoolean("is_active")
        )
    }
}