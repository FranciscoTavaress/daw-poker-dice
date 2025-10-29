package pt.isel.daw.pokerdice.http.controllers.users

import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.time.Instant
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

@RestController
class UsersSse {

    private val logger = LoggerFactory.getLogger(UsersSse::class.java)
    private val lock = ReentrantLock()

    // lista de ligações ativas
    private val listeners = mutableListOf<(String, Any) -> Unit>()

    // lista com histórico dos eventos enviados
    private val eventHistory = mutableListOf<EventRecord>()

    private var connectionCounter = 0

    private val executor =
        Executors.newScheduledThreadPool(1).also {
            it.scheduleAtFixedRate({ keepAlive() }, 10, 10, TimeUnit.SECONDS)
        }

    // estrutura de um evento guardado
    data class EventRecord(
        val id: Int,
        val event: String,
        val data: Any,
        val timestamp: Instant = Instant.now()
    )

    @GetMapping("/chelas-poker-dice/users/events")
    fun subscribe(
        @RequestHeader(value = "Last-Event-ID", required = false) lastEventId: String?
    ): SseEmitter {
        val connId = ++connectionCounter
        val emitter = SseEmitter(TimeUnit.HOURS.toMillis(1))

        logger.info("Client #$connId connected (Last-Event-ID=$lastEventId)")

        // reenviar eventos antigos se Last-Event-ID for fornecido
        if (lastEventId != null) {
            val lastId = lastEventId.toIntOrNull() ?: 0
            val missedEvents: List<EventRecord>
            lock.withLock {
                missedEvents = eventHistory.filter { it.id > lastId }
            }
            missedEvents.forEach { record ->
                emitter.send(
                    SseEmitter.event()
                        .name(record.event)
                        .id(record.id.toString())
                        .data(record.data)
                )
            }
        }

        val listener: (String, Any) -> Unit = { event, data ->
            try {
                emitter.send(SseEmitter.event().name(event).data(data))
            } catch (ex: Exception) {
                logger.info("Error sending to client #$connId: ${ex.message}")
                emitter.completeWithError(ex)
            }
        }

        addListener(listener)

        emitter.onCompletion { removeListener(listener) }
        emitter.onTimeout { removeListener(listener) }

        emitter.send(SseEmitter.event().name("connected").data("Connected to user updates"))
        return emitter
    }


    fun broadcast(event: String, data: Any) {
        val eventId: Int
        lock.withLock {
            eventId = (eventHistory.lastOrNull()?.id ?: 0) + 1
            eventHistory.add(EventRecord(eventId, event, data))
        }

        val snapshot: List<(String, Any) -> Unit>
        lock.withLock { snapshot = listeners.toList() }

        snapshot.forEach { listener ->
            try {
                listener(event, data)
            } catch (ex: Exception) {
                logger.info("Listener falhou: ${ex.message}")
            }
        }
        logger.info("Broadcasted '$event' (#$eventId) to ${snapshot.size} listeners")
    }

    fun getHistory(): List<EventRecord> =
        lock.withLock { eventHistory.toList() }

    private fun addListener(listener: (String, Any) -> Unit) =
        lock.withLock { listeners.add(listener) }

    private fun removeListener(listener: (String, Any) -> Unit) =
        lock.withLock { listeners.remove(listener) }

    private fun keepAlive() {
        val snapshot: List<(String, Any) -> Unit>
        lock.withLock { snapshot = listeners.toList() }
        snapshot.forEach { listener ->
            try {
                listener("ping", "")
            } catch (ex: Exception) {
                logger.info("Failed to send keep-alive: {}", ex.message)
            }
        }
    }

    @PreDestroy
    fun shutdown() {
        logger.info("Shutting down UsersSse executor")
        executor.shutdown()
    }
}
