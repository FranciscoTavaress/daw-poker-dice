package pt.isel.mapper


import org.jdbi.v3.core.mapper.RowMapper
import org.jdbi.v3.core.statement.StatementContext
import pt.isel.daw.pokerdice.domain.game.Invitation
import java.sql.ResultSet


class InvitationMapper : RowMapper<Invitation> {
    override fun map(rs: ResultSet, ctx: StatementContext?): Invitation {

        val usedByInt = rs.getInt("used_by")
        val usedBy = if (rs.wasNull()) null else usedByInt

        val usedAtLong = rs.getLong("used_at")
        val usedAt = if (rs.wasNull()) null else usedAtLong

        return Invitation(
            code = rs.getString("code"),
            createdBy = rs.getInt("created_by"),
            createdAt = rs.getLong("created_at"),
            expiresAt = rs.getLong("expires_at"),
            usedBy = usedBy,
            usedAt = usedAt,
            isActive = rs.getBoolean("is_active"),
        )
    }
}