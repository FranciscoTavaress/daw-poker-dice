package pt.isel.daw.pokerdice.http.controllers.broadcasts

import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.controllers.LobbyController
import pt.isel.daw.pokerdice.http.controllers.LobbyController.Events
import java.util.UUID

fun LobbyController.broadcastPlayerLeaveEvent(
    res: Pair<UUID, Boolean>,
    event: Events,
    authUser: AuthenticatedUser,
) {
    val lobbyPayload: Map<String,*> = mapOf(
        "username" to authUser.user.username,
        "isActive" to res.second
    )
    lobbyInfoSse.broadcastToLobby(
        lobbyId = res.first,
        eventType = event.type,
        payload = lobbyPayload
    )
}
