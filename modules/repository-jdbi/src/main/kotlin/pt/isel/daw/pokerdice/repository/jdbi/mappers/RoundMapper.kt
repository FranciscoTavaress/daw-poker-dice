package pt.isel.daw.pokerdice.repository.jdbi.mappers

import org.jdbi.v3.core.mapper.RowMapper
import org.jdbi.v3.core.statement.StatementContext
import pt.isel.daw.pokerdice.domain.game.Round
import java.sql.ResultSet
import java.util.UUID

class RoundMapper : RowMapper<Round> {
    override fun map(
        rs: ResultSet,
        ctx: StatementContext?,
    ): Round {
        return Round(
            id = rs.getInt("id"),
            matchId = rs.getObject("match_id", UUID::class.java),
            roundIdx = rs.getInt("round_idx"),
            starterSeat = rs.getInt("starter_seat"),
            totalBet = rs.getInt("total_bet"),
            state = Round.RoundState.fromDb(rs.getString("state")),
            winnerId = rs.getObject("winner_id")?.let { (it as Number).toInt() },
            createdAt = rs.getLong("created_at"),
            updatedAt = rs.getLong("updated_at"),
        )
    }
}
