package pt.isel.daw.pokerdice.repository.jdbi.mappers

import org.jdbi.v3.core.mapper.RowMapper
import org.jdbi.v3.core.statement.StatementContext
import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import java.sql.ResultSet

class PlayerHandMapper : RowMapper<PlayerHand> {
    override fun map(
        rs: ResultSet,
        ctx: StatementContext?
    ): PlayerHand {
        return PlayerHand(
            roundId   = rs.getInt("round_id"),
            playerId  = rs.getInt("player_id"),
            numTry    = rs.getInt("num_tries"),
            hand      = Hand.fromString(rs.getString("hand")),
            holdMask  = rs.getObject("hold_mask")?.let { (it as Number).toInt() }, // na base de dados, hold_mask é SMALLINT
            createdAt = rs.getLong("created_at")
        )
    }
}