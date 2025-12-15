package pt.isel.daw.pokerdice.http.controllers.sse

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import pt.isel.daw.pokerdice.http.controllers.LobbyController.Events.LobbyInit
import pt.isel.daw.pokerdice.http.controllers.helpers.Uris
import pt.isel.daw.pokerdice.services.game.LobbiesService
import java.util.*

/**
 * Handles specific Lobby events (Game starts, players join, etc).
 * Extends SseEventBus with a UUID key (Lobby ID).
 */
@RestController
class LobbyInfoSse(
    private val lobbiesService: LobbiesService
) : SseEventBus<UUID>() {

    @GetMapping("${Uris.LOBBIES}/{lobbyId}/events")
    fun subscribe(@PathVariable lobbyId: UUID, evenType:String=LobbyInit.type): SseEmitter {

        val lobby = lobbiesService.getLobby(lobbyId)
            ?: throw IllegalArgumentException("Lobby not found")

        val players = lobbiesService.getLobbyPlayersName(lobbyId)
            ?: throw IllegalArgumentException("players = null")

        val emitter = createConnection(lobbyId)

        try {
            val snapshot = LobbyDetailDto(
                id = lobby.id.toString(),
                name = lobby.name.value,
                description = lobby.description.value,
                host = lobby.host.username,
                state = lobby.state.toDbValue(),
                players = players,
                maxRounds = lobby.matchSettings.maxRounds,
                maxPlayers = lobby.matchSettings.maxPlayers,
                ante = lobby.matchSettings.ante,
                initialBalance = lobby.matchSettings.initialBalance
            )
            safeSend(
                emitter,
                SseEmitter.event()
                    .name(evenType)
                    .data(snapshot))
        } catch (e: Exception) {
            emitter.completeWithError(e)
        }

        return emitter
    }

    /**
     * Public method called by LobbyController to notify changes.
     */
    fun broadcastToLobby(lobbyId: UUID, eventType: String, payload: Any) {
        if (getListenerCount(lobbyId) == 0) return
        try {
            broadcast(lobbyId, eventType, payload)
        } catch (e: Exception) {
            logger.error("Error broadcasting lobby info", e)
        }

    }

    data class LobbyDetailDto(
        val id: String,
        val name: String,
        val description: String,
        val host: String,
        val state: String,
        val players: List<String>,
        val maxRounds: Int,
        val maxPlayers: Int,
        val ante: Int,
        val initialBalance: Int,
    )
}