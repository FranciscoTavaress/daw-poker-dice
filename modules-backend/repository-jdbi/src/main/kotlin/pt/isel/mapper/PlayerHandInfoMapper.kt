package pt.isel.mapper

import org.jdbi.v3.core.mapper.RowMapper
import org.jdbi.v3.core.statement.StatementContext
import pt.isel.daw.pokerdice.domain.game.EvaluatedHand
import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.game.RoundPlayersInfo
import java.sql.ResultSet

class PlayerHandInfoMapper : RowMapper<RoundPlayersInfo.PlayerHandInfo> {
    override fun map(rs: ResultSet, ctx: StatementContext?): RoundPlayersInfo.PlayerHandInfo {
        val handStr = rs.getString("last_hand")
        val gameState = rs.getString("game_state")

        val hand = if (handStr != null) Hand.fromString(handStr) else null
        val rank = hand?.let { EvaluatedHand.convert(it).rank.toString() } ?: ""

        return RoundPlayersInfo.PlayerHandInfo(
            username = rs.getString("username"),
            hand = hand?.dice?.map { it.face.name } ?: emptyList(),
            handRank = rank,
            balance = rs.getInt("balance"),
            gameState = gameState,
            numOfPlays = rs.getInt("num_tries")
        )
    }
}