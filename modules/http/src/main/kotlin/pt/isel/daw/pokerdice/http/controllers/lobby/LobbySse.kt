package pt.isel.daw.pokerdice.http.controllers.lobby


import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.*
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

@RestController
class LobbySse {

    // cliente conectado ao lobby
    private data class Listener(
        val lobbyId: UUID,
        val callback: () -> Unit
    )

    // adicionamos logger para testar
    private val logger = LoggerFactory.getLogger(LobbySse::class.java)

    private val listeners = mutableListOf<Listener>()
    private val lock = ReentrantLock()
    private var connectionCounter = 0

    // executor único para gerir os keep-alives (e futuros eventos globais)
    private val executor =
        Executors.newScheduledThreadPool(1).also {
            it.scheduleAtFixedRate({ keepAlive() }, 10, 10, TimeUnit.SECONDS)
        }


    @GetMapping("/chelas-poker-dice/lobbies/{lobbyId}/events")
    fun subscribe(
        @PathVariable lobbyId: String,
        @RequestHeader(value = "Last-Event-ID", required = false) lastEventId: String?,
    ): SseEmitter {
        val connId = ++connectionCounter
        val emitter = SseEmitter(TimeUnit.HOURS.toMillis(1))

        val lobbyUuid = UUID.fromString(lobbyId)
        logger.info("Client connected to lobby $lobbyUuid (conn #$connId, lastEventId=$lastEventId)")

        val startEventCounter =
            if (lastEventId != null) lastEventId.toInt() % 1000 + 1 else 1

        val listenerCallback = makeListener(connId, emitter, lobbyUuid, startEventCounter)

        addListener(Listener(lobbyUuid, listenerCallback))

        emitter.onCompletion {
            logger.info("Client disconnected from lobby $lobbyUuid (conn #$connId)")
            removeListener(Listener(lobbyUuid, listenerCallback))
        }

        emitter.onTimeout {
            logger.info("Client timeout from lobby $lobbyUuid (conn #$connId)")
            removeListener(Listener(lobbyUuid, listenerCallback))
        }

        emitter.send(
            SseEmitter.event()
                .name("connected")
                .data("Connected to lobby $lobbyUuid (connection #$connId)")
        )

        return emitter
    }


    private fun makeListener(
        connId: Int,
        emitter: SseEmitter,
        lobbyId: UUID,
        startEventCounter: Int
    ): () -> Unit {
        var eventCounter = startEventCounter
        return {
            try {
                val sseEventId = connId * 1000 + eventCounter
                val eventData = "Lobby $lobbyId | Keep-alive (event #$eventCounter, conn #$connId)"
                emitter.send(
                    SseEmitter.event()
                        .name("ping")
                        .id(sseEventId.toString())
                        .data(eventData)
                )
                eventCounter++
            } catch (ex: Exception) {
                logger.info("Error sending event to $lobbyId: ${ex.message}")
                emitter.completeWithError(ex)
            }
        }
    }

    private fun addListener(listener: Listener) =
        lock.withLock { listeners.add(listener) }

    private fun removeListener(listener: Listener) =
        lock.withLock { listeners.removeIf { it.lobbyId == listener.lobbyId && it.callback == listener.callback } }


    private fun keepAlive() {
        val snapshot: List<Listener>
        lock.withLock {
            snapshot = listeners.toList()  // copiar listeners de forma segura
        }

        logger.info("Sending keep-alive to {} listeners", snapshot.size)
        snapshot.forEach {
            try {
                it.callback()
            } catch (ex: Exception) {
                logger.info("Failed to send keep-alive: {}", ex.message)
            }
        }
    }



    fun broadcastToLobby(lobbyId: UUID, eventName: String, data: Any) {
        val targets: List<Listener>
        lock.withLock {
            targets = listeners.filter { it.lobbyId == lobbyId }
        }
        logger.info("Broadcasting $eventName to ${targets.size} listeners of lobby $lobbyId")
        targets.forEach { listener ->
            try {
                listener.callback
            } catch (ex: Exception) {
                logger.info("Failed to broadcast to $lobbyId: {}", ex.message)
            }
        }
    }

    @PreDestroy
    fun destroy() {
        logger.info("Shutting down LobbySsE executor")
        executor.shutdown()
    }
}
