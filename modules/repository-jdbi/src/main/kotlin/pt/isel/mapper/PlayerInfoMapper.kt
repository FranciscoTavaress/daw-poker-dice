package pt.isel.mapper

import org.jdbi.v3.core.mapper.RowMapper
import org.jdbi.v3.core.statement.StatementContext
import pt.isel.daw.pokerdice.domain.game.LobbyPlayersInfo
import java.sql.ResultSet


class PlayerInfoMapper : RowMapper<LobbyPlayersInfo.PlayerInfo> {
    override fun map(
        rs: ResultSet,
        ctx: StatementContext?
    ): LobbyPlayersInfo.PlayerInfo {
        return LobbyPlayersInfo.PlayerInfo(
            username = rs.getString("username"),
            playerId = (rs.getObject("player_id") as Number).toInt()
        )
    }
}