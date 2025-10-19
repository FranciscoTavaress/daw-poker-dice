package pt.isel.daw.pokerdice.repository.jdbi.mappers

import org.jdbi.v3.core.mapper.RowMapper
import org.jdbi.v3.core.statement.StatementContext
import pt.isel.daw.pokerdice.domain.game.Player
import java.sql.ResultSet
import java.util.UUID

class PlayerMapper : RowMapper<Player> {
    override fun map(
        rs: ResultSet,
        ctx: StatementContext?,
    ): Player {
        return Player(
            id = rs.getInt("id"),
            userId = rs.getInt("user_id"),
            lobbyId = rs.getObject("lobby_id", UUID::class.java),
            state = Player.PlayerState.fromDbState(rs.getString("state")),
            gameState = Player.GameState.fromDbState(rs.getString("game_state")),
            balance = rs.getInt("balance"),
            createdAt = rs.getLong("created_at"),
            updatedAt = rs.getLong("updated_at"),
        )
    }
}
