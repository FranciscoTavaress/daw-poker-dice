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
    val currentPlayers: MutableList<User>,
    val matchSettings: MatchSettings,
) {

    fun lobbyManager() {
        //TODO: implement state transitions
        when(state){
            LobbyState.WaitingForPlayers -> {
                state = LobbyState.ReadyToStart(matchSettings)
                // e.g., startMatch(matchSettings) or something like that
            }
            else -> { }
        }
    }

    data class MatchSettings(
        val maxRounds: Int,
        val maxPlayers: Int,
        val ante: Int
    )

    sealed class LobbyState{
        data object WaitingForPlayers : LobbyState()
        data object Full: LobbyState()
        data class ReadyToStart(val matchConfig: MatchSettings) : LobbyState()
        data class InMatch(val currRound: Int) : LobbyState()
        data class Terminated(val winner: Player) : LobbyState()
        data class ClosedByHost(val hostId: UUID) : LobbyState()
    }
}