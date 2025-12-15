package pt.isel.daw.pokerdice.http.controllers.sse

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import pt.isel.daw.pokerdice.http.controllers.helpers.Uris
import java.time.Instant
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

@RestController
class UsersSse : SseEventBus<String>() {

    private val USERS_CHANNEL_KEY = "global-users"

    private val lock = ReentrantLock()
    private val eventHistory = mutableListOf<EventRecord>()

    data class EventRecord(
        val id: Int,
        val event: String,
        val data: Any,
        val timestamp: Instant = Instant.now()
    )

    @GetMapping("${Uris.USERS}/events")
    fun subscribe(
        @RequestHeader(value = "Last-Event-ID", required = false) lastEventId: String?
    ): SseEmitter {
        val emitter = createConnection(USERS_CHANNEL_KEY)

        if (lastEventId != null) {
            val lastId = lastEventId.toIntOrNull() ?: 0
            val missedEvents = lock.withLock {
                eventHistory.filter { it.id > lastId }
            }

            try {
                missedEvents.forEach { record ->
                    safeSend(
                        emitter,
                        SseEmitter.event()
                            .id(record.id.toString())
                            .name(record.event)
                            .data(record.data)
                    )
                }
            } catch (e: Exception) {
                // If replay fails, complete the emitter so the client reconnects
                emitter.completeWithError(e)
            }
        } else {
            // Optional: Send initial greeting
            safeSend(
                emitter,
                SseEmitter.event().name("connected").data("Connected to user updates")
            )
        }

        return emitter
    }

    fun broadcastUserEvent(event: String, data: Any) {
        lock.withLock {
            val eventId = (eventHistory.lastOrNull()?.id ?: 0) + 1
            eventHistory.add(EventRecord(eventId, event, data))
        }
        try {
            broadcast(USERS_CHANNEL_KEY, event, data)
        } catch (e: Exception) {
            logger.error("Error broadcasting user event", e)
        }
    }

    fun getHistory(): List<EventRecord> =
        lock.withLock { eventHistory.toList() }
}