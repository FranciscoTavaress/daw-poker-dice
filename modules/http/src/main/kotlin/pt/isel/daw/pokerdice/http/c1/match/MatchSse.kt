//package pt.isel.daw.pokerdice.http.c1.match
//
//
//import jakarta.annotation.PreDestroy
//import org.slf4j.LoggerFactory
//import org.springframework.web.bind.annotation.GetMapping
//import org.springframework.web.bind.annotation.PathVariable
//import org.springframework.web.bind.annotation.RequestHeader
//import org.springframework.web.bind.annotation.RestController
//import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
//import java.util.UUID
//import java.util.concurrent.Executors
//import java.util.concurrent.TimeUnit
//import java.util.concurrent.locks.ReentrantLock
//import kotlin.concurrent.withLock
//
//
//@RestController
//class MatchSse {
//
//    private val logger = LoggerFactory.getLogger(MatchSse::class.java)
//
//    private val lock = ReentrantLock()
//    private val listeners = mutableListOf<Listener>()
//    private val eventHistory = mutableListOf<EventRecord>()
//    private var connectionCounter = 0
//
//    private val executor =
//        Executors.newScheduledThreadPool(1).also {
//            it.scheduleAtFixedRate({ keepAlive() }, 10, 10, TimeUnit.SECONDS)
//        }
//
//
//    private data class Listener(val matchId: UUID, val callback: (String, Any) -> Unit)
//
//
//    private data class EventRecord(val id: Int, val matchId: UUID, val event: String, val data: Any)
//
//
//
//    @GetMapping("/api/matches/{matchId}/events")
//    fun subscribe(
//        @PathVariable matchId: String,
//        @RequestHeader(value = "Last-Event-ID", required = false) lastEventId: String?
//    ): SseEmitter {
//        val connId = ++connectionCounter
//        val matchUUID = UUID.fromString(matchId)
//        val emitter = SseEmitter(TimeUnit.HOURS.toMillis(1))
//
//        logger.info("Client connected to match $matchId (conn #$connId, LastEventId=$lastEventId)")
//
//        if (lastEventId != null) {
//            val lastId = lastEventId.toIntOrNull() ?: 0
//            val missedEvents: List<EventRecord>
//            lock.withLock {
//                missedEvents = eventHistory.filter { it.matchId == matchUUID && it.id > lastId }
//            }
//            missedEvents.forEach { record ->
//                emitter.send(
//                    SseEmitter.event()
//                        .name(record.event)
//                        .id(record.id.toString())
//                        .data(record.data)
//                )
//            }
//        }
//
//        // criar listener específico deste cliente
//        val callback: (String, Any) -> Unit = { event, data ->
//            try {
//                emitter.send(SseEmitter.event().name(event).data(data))
//            } catch (ex: Exception) {
//                logger.info("Error sending to match $matchId: ${ex.message}")
//                emitter.completeWithError(ex)
//            }
//        }
//
//        addListener(Listener(matchUUID, callback))
//
//        emitter.onCompletion {
//            logger.info("Client disconnected from match $matchId (conn #$connId)")
//            removeListener(matchUUID, callback)
//        }
//
//        emitter.onTimeout {
//            logger.info("Client timeout on match $matchId (conn #$connId)")
//            removeListener(matchUUID, callback)
//        }
//
//        emitter.send(
//            SseEmitter.event()
//                .name("connected")
//                .data("Connected to match $matchId (conn #$connId)")
//        )
//
//        return emitter
//    }
//
//
//    fun broadcastToMatch(matchId: UUID, event: String, data: Any) {
//        val eventId: Int
//        lock.withLock {
//            eventId = (eventHistory.lastOrNull()?.id ?: 0) + 1
//            eventHistory.add(EventRecord(eventId, matchId, event, data))
//        }
//
//        // snapshot dos listeners do match
//        val snapshot: List<Listener>
//        lock.withLock {
//            snapshot = listeners.filter { it.matchId == matchId }.toList()
//        }
//
//        // enviar fora do lock
//        snapshot.forEach { listener ->
//            try {
//                listener.callback(event, data)
//            } catch (ex: Exception) {
//                logger.info("Listener falhou (match $matchId): ${ex.message}")
//            }
//        }
//        logger.info("Broadcasted '$event' (#$eventId) to ${snapshot.size} listeners for match $matchId")
//    }
//
//    private fun keepAlive() {
//        val snapshot: List<Listener>
//        lock.withLock { snapshot = listeners.toList() }
//
//        logger.info("Sending keep-alive to {} listeners", snapshot.size)
//        snapshot.forEach { listener ->
//            try {
//                listener.callback("ping", "")
//            } catch (ex: Exception) {
//                logger.info("Failed to send keep-alive: {}", ex.message)
//            }
//        }
//    }
//
//    private fun addListener(listener: Listener) =
//        lock.withLock { listeners.add(listener) }
//
//    private fun removeListener(matchId: UUID, callback: (String, Any) -> Unit) =
//        lock.withLock { listeners.removeIf { it.matchId == matchId && it.callback == callback } }
//
//
//    @PreDestroy
//    fun destroy() {
//        logger.info("Shutting down MatchSse executor")
//        executor.shutdown()
//    }
//}
