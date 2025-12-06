package pt.isel.daw.pokerdice.http.c1.lobbies

//import jakarta.annotation.PreDestroy
//import org.slf4j.LoggerFactory
//import org.springframework.web.bind.annotation.GetMapping
//import org.springframework.web.bind.annotation.RestController
//import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
//import pt.isel.daw.pokerdice.domain.game.Lobby
//import pt.isel.daw.pokerdice.services.game.LobbiesService
//import java.util.concurrent.Executors
//import java.util.concurrent.TimeUnit
//import java.util.concurrent.locks.ReentrantLock
//import kotlin.concurrent.withLock
//import pt.isel.daw.pokerdice.http.model.lobby.LobbyOutputModel
//
//@RestController
//class LobbiesSse(
//    private val lobbiesService: LobbiesService
//) {
//
//    private val logger = LoggerFactory.getLogger(LobbiesSse::class.java)
//
//
//    private data class Listener(
//        val id: Int,
//        val emitter: SseEmitter
//    )
//
//    private val listeners = mutableListOf<Listener>()
//    private val lock = ReentrantLock()
//    private var connectionCounter = 0
//
//
//    private val executor = Executors.newScheduledThreadPool(1).also {
//        it.scheduleAtFixedRate(
//            { broadcastLobbyList() },
//            0,
//            5,
//            TimeUnit.SECONDS
//        )
//    }
//
//
//    private fun broadcastLobbyList() {
//        val snapshot: List<Listener>
//        lock.withLock {
//            snapshot = listeners.toList()
//        }
//
//        if (snapshot.isEmpty()) return
//
//        try {
//            // Fetch the actual data (same logic as your Controller's GET list)
//            val lobbies = lobbiesService.getAll().map {
//                if(it.state is Lobby.LobbyState.WaitingForPlayers) {
//                    LobbyDto(
//                        it.id.toString(),
//                        it.name.value,
//                        it.host.username,
//                        it.matchSettings.maxRounds,
//                    )
//                }
//            }
//
//            logger.info("Broadcasting lobby list to {} listeners", snapshot.size)
//
//            snapshot.forEach { listener ->
//                try {
//                    listener.emitter.send(
//                        SseEmitter.event()
//                            .name("lobby-list-update")
//                            .data(lobbies) // Spring automatically serializes this to JSON
//                    )
//                } catch (ex: Exception) {
//                    // If sending fails, the onCompletion/onTimeout usually handles removal,
//                    // but we log here just in case.
//                    logger.debug("Failed to send to listener ${listener.id}: ${ex.message}")
//                }
//            }
//        } catch (e: Exception) {
//            logger.error("Error fetching lobbies for broadcast", e)
//        }
//    }
//
//    @GetMapping("/chelas-poker-dice/lobbies/events")
//    fun subscribe(): SseEmitter {
//        val connId = ++connectionCounter
//        val emitter = SseEmitter(TimeUnit.HOURS.toMillis(1))
//
//        logger.info("Client connected to LOBBIES stream (conn #$connId)")
//
//        val listener = Listener(connId, emitter)
//
//        lock.withLock { listeners.add(listener) }
//
//
//        emitter.onCompletion {
//            logger.info("Client disconnected (conn #$connId)")
//            removeListener(listener)
//        }
//        emitter.onTimeout {
//            logger.info("Client timeout (conn #$connId)")
//            removeListener(listener)
//        }
//
//
//        try {
//            val initialLobbies = lobbiesService.getAll().map {
//                if(it.state is Lobby.LobbyState.WaitingForPlayers){
//                    LobbyDto(
//                        it.id.toString(),
//                        it.name.value,
//                        it.host.username,
//                        it.matchSettings.maxRounds,
//                    )
//                }
//            }
//            emitter.send(
//                SseEmitter.event()
//                    .name("connected")
//                    .data(initialLobbies)
//            )
//        } catch (e: Exception) {
//            emitter.completeWithError(e)
//        }
//
//        return emitter
//    }
//
//    private fun removeListener(listener: Listener) =
//        lock.withLock { listeners.remove(listener) }
//
//    @PreDestroy
//    fun destroy() {
//        executor.shutdown()
//    }
//
//
//    data class LobbyDto(
//        val id: String,
//        val name: String,
//        val hostName: String,
//        val maxRounds: Int,
//    )
//}