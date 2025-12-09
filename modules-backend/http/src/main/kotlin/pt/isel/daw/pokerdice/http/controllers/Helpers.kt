package pt.isel.daw.pokerdice.http.controllers

import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.controllers.LobbyController.Events
import pt.isel.daw.pokerdice.http.sse.LobbiesSse
import java.util.*

fun LobbyController.broadcastPlayerEvent(id: UUID, event: LobbyController.Events,authUser: AuthenticatedUser ) {
    val lobbyPayload: Map<String,String> = mapOf("username" to authUser.user.username, )
    lobbyInfoSse.broadcastToLobby(
        lobbyId = id,
        eventType = event.type,
        payload = lobbyPayload
    )
}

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

fun LobbyController.broadcastNewLobby(id: UUID) {
    val lobby = lobbiesService.getLobby(id) ?: return
    val payload = LobbiesSse.LobbyDto(
        id = lobby.id.toString(),
        name = lobby.name.value,
        hostName = lobby.host.username,
        maxRounds = lobby.matchSettings.maxRounds
    )
    lobbiesSse.broadcastLobbyList(
        eventType = Events.LobbyCreated.type,
        payload = payload
    )
}

fun String.toFacesString() : String =
    mapOf(
        "ACE" to "A", "NINE" to "N","TEN" to "T",
        "JACK" to "J", "QUEEN" to "Q", "KING" to "K"
    )
        .entries
        .fold(this) { str, (k, v) ->
            str.replace(k, v)
        }
        .replace(Regex("[\\[\\]\\s,]"), "")