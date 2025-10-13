package pt.isel.daw.pokerdice.repository.jdbi.mappers

import org.jdbi.v3.core.mapper.ColumnMapper
import pt.isel.daw.pokerdice.domain.sketch.Lobby
import org.jdbi.v3.core.mapper.RowMapper
import org.jdbi.v3.core.statement.StatementContext
import pt.isel.daw.pokerdice.domain.general.Description
import pt.isel.daw.pokerdice.domain.general.Name
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.User
import java.sql.ResultSet
import java.util.UUID

class LobbyMapper : RowMapper<Lobby> {
    override fun map(
        rs: ResultSet,
        ctx: StatementContext?
    ): Lobby {
        val matchSettings = Lobby.MatchSettings(
            maxRounds = rs.getInt("rounds"),
            maxPlayers = rs.getInt("expected_players"),
            ante = rs.getInt("ante"),
            initialBalance = rs.getInt("initial_balance")
        )

        val dbState = rs.getString("state")
        val state = when (dbState) {
            "waiting" -> Lobby.LobbyState.WaitingForPlayers
            "started" -> Lobby.LobbyState.InMatch
            "closed" -> Lobby.LobbyState.ClosedByHost(rs.getInt("user_id"))
            else -> {/*it never reaches this else */} // TODO()
        }

        val password = PasswordValidationInfo(rs.getString("password_validation"))
        val user = User(
            id = rs.getInt("user_id"),
            username = rs.getString("username"),
            passwordValidation = password
        )

        return Lobby(
            id = rs.getObject("lobby_id", UUID::class.java),
            name = Name(rs.getString("lobby_name")),
            description = Description(rs.getString("lobby_description")),
            host = user,
            state = state as Lobby.LobbyState,
            matchSettings = matchSettings,
            createdAt = rs.getLong("created_at"),
            updatedAt = rs.getLong("updated_at")
        )
    }

}