package pt.isel.daw.pokerdice.domain.game

import pt.isel.daw.pokerdice.domain.game.Match.MatchStatus
import pt.isel.daw.pokerdice.domain.game.Match.MatchStatus.Completed
import pt.isel.daw.pokerdice.domain.game.Match.MatchStatus.Started
import pt.isel.daw.pokerdice.domain.general.Description
import pt.isel.daw.pokerdice.domain.general.Name
import pt.isel.daw.pokerdice.domain.users.User
import java.util.UUID

class Lobby(
    val id: UUID,
    val name: Name,
    val description: Description,
    val host: User,
    var state: LobbyState,
    val matchSettings: MatchSettings,
    var createdAt: Long,
    var updatedAt: Long
) {

    data class MatchSettings(
        val maxRounds: Int,
        val maxPlayers: Int,
        val ante: Int,
        val initialBalance: Int
    )

    sealed class LobbyState{
        data object WaitingForPlayers : LobbyState()
        data object Full : LobbyState()
        data object InMatch : LobbyState()
        data class ClosedByHost(val hostId: Int) : LobbyState()

    }
}