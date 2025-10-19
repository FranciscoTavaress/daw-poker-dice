package pt.isel.daw.pokerdice.repository.jdbi.mappers

import org.jdbi.v3.core.mapper.RowMapper
import org.jdbi.v3.core.statement.StatementContext
import pt.isel.daw.pokerdice.domain.game.Match
import java.sql.ResultSet
import java.util.UUID

class MatchMapper : RowMapper<Match> {
    override fun map(
        rs: ResultSet,
        ctx: StatementContext?
    ): Match {
        val stateStr = rs.getString("state")
        val status = Match.MatchStatus.fromDbState(stateStr)

        return Match(
            id            = rs.getObject("id", UUID::class.java),
            lobbyId       = rs.getObject("lobby_id", UUID::class.java),
            status        = status,
            totalRounds   = rs.getInt("total_rounds"),
            ante          = rs.getInt("ante"),
            currentRound  = rs.getObject("current_round", Integer::class.java)?.toInt(),
            turnPlayerId  = rs.getObject("turn_player_id", Integer::class.java)?.toInt(),
            winner        = rs.getObject("winner", Integer::class.java)?.toInt(),
            createdAt     = rs.getLong("created_at"),
            updatedAt     = rs.getLong("updated_at")
        )
    }
}