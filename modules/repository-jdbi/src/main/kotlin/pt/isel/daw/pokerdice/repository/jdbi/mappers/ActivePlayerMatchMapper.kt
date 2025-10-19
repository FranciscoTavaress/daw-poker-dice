package pt.isel.daw.pokerdice.repository.jdbi.mappers

import org.jdbi.v3.core.mapper.RowMapper
import org.jdbi.v3.core.statement.StatementContext
import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import java.sql.ResultSet

class ActivePlayerMatchMapper : RowMapper<ActivePlayerMatch> {
    override fun map(
        rs: ResultSet,
        ctx: StatementContext?,
    ): ActivePlayerMatch {
        return ActivePlayerMatch(
            playerId = rs.getInt("player_id"),
            seatNumber = rs.getInt("seat"),
            balance = rs.getInt("balance"),
        )
    }
}
