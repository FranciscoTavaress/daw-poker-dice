package pt.isel.daw.pokerdice.http.controllers.broadcasts

import pt.isel.daw.pokerdice.http.controllers.LobbyController
import pt.isel.daw.pokerdice.http.controllers.LobbyController.Events
import pt.isel.daw.pokerdice.http.controllers.sse.LobbiesSse
import java.util.UUID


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
