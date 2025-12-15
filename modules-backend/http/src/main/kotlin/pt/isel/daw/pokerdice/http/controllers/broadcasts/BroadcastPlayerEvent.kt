package pt.isel.daw.pokerdice.http.controllers.broadcasts

import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.controllers.LobbyController
import pt.isel.daw.pokerdice.http.controllers.LobbyController.Events
import java.util.UUID

fun LobbyController.broadcastPlayerEvent(id: UUID, event: Events, authUser: AuthenticatedUser ) {
    val lobbyPayload: Map<String,String> = mapOf("username" to authUser.user.username, )
    lobbyInfoSse.broadcastToLobby(
        lobbyId = id,
        eventType = event.type,
        payload = lobbyPayload
    )
}
