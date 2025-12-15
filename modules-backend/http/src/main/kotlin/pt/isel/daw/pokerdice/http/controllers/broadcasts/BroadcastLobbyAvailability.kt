package pt.isel.daw.pokerdice.http.controllers.broadcasts

import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.http.controllers.LobbyController
import pt.isel.daw.pokerdice.http.controllers.LobbyController.Events
import java.util.UUID

fun LobbyController.broadcastLobbyAvailability(id: UUID, eventType: String = Events.LobbyNonAvailable.type ) {
    val lobbyState = lobbiesService.getLobby(id)?.state
    if (lobbyState !is Lobby.LobbyState.WaitingForPlayers && lobbyState != null || lobbyState is Lobby.LobbyState.ClosedByHost) {
        val lobbiesPayload = mapOf("id" to id)
        lobbiesSse.broadcastLobbyList(
            eventType = eventType,
            payload = lobbiesPayload
        )
    }
}
