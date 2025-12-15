package pt.isel.daw.pokerdice.http.controllers.sse

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.http.controllers.LobbyController.Events
import pt.isel.daw.pokerdice.http.controllers.helpers.Uris
import pt.isel.daw.pokerdice.services.game.LobbiesService

/**
 * Handles the "Global Lobby List" SSE stream.
 * Extends SseEventBus with a Unit key (Singleton).
 */
@RestController
class LobbiesSse(
    private val lobbiesService: LobbiesService
) : SseEventBus<Unit>() {

    private val GLOBAL_CHANNEL = Unit

    @GetMapping("${Uris.LOBBIES}/events")
    fun subscribe(eventType: String = Events.LobbiesInit.type): SseEmitter {
        val emitter = createConnection(GLOBAL_CHANNEL)
        try {
            val currentLobbies = fetchLobbyList()

            safeSend(
                emitter,
                SseEmitter.event()
                    .name(eventType)
                    .data(currentLobbies)
            )

        } catch (e: Exception) {
            logger.error("CRITICAL ERROR in subscribe: ${e.message}", e)
            safeSend(emitter, SseEmitter.event().name("server-error").data("DB Error: ${e.message}"))
            emitter.completeWithError(e)
        }

        return emitter
    }
    fun broadcastLobbyList(eventType: String, payload: Any) {
        if (getListenerCount(GLOBAL_CHANNEL) == 0) return
        try {
            broadcast(GLOBAL_CHANNEL, eventType, payload)
        } catch (e: Exception) {
            logger.error("Error broadcasting lobby list", e)
        }
    }

    private fun fetchLobbyList(): List<LobbyDto> {
        return lobbiesService.getAll()
            .filter { it.state is Lobby.LobbyState.WaitingForPlayers }
            .map {
                LobbyDto(
                    id = it.id.toString(),
                    name = it.name.value,
                    hostName = it.host.username,
                    maxRounds = it.matchSettings.maxRounds
                )
            }
    }

    data class LobbyDto(
        val id: String,
        val name: String,
        val hostName: String,
        val maxRounds: Int,
    )
}