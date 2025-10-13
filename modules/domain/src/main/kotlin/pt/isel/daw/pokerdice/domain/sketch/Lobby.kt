package pt.isel.daw.pokerdice.domain.sketch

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
    val createdAt: Long,
    val updatedAt: Long
) {

    fun toDbState(): String = when (state) {
        is LobbyState.WaitingForPlayers -> "waiting"
        is LobbyState.Full -> "full"
        is LobbyState.InMatch -> "started"
        is LobbyState.ClosedByHost -> "closed"
    }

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