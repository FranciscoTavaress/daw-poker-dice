package pt.isel.daw.pokerdice.repository.jdbi.mappers

import org.jdbi.v3.core.mapper.RowMapper
import org.jdbi.v3.core.statement.StatementContext
import pt.isel.daw.pokerdice.domain.game.MatchPlayerTurn
import pt.isel.daw.pokerdice.domain.game.Player
import java.sql.ResultSet

class MatchPlayerTurnMapper : RowMapper<MatchPlayerTurn> {
    override fun map(
        rs: ResultSet,
        ctx: StatementContext?,
    ): MatchPlayerTurn {
        return MatchPlayerTurn(
            playerId = rs.getInt("player_id"),
            seat = rs.getInt("seat"),
            isActive = rs.getBoolean("is_active"),
            gameState = Player.GameState.fromDbState(rs.getString("game_state")),
        )
    }
}
