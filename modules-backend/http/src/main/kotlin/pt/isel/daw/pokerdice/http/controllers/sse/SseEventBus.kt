package pt.isel.daw.pokerdice.http.controllers.sse

import jakarta.annotation.PreDestroy
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

abstract class SseEventBus<K> {

    protected val logger: Logger = LoggerFactory.getLogger(this::class.java)
    private val listeners = ConcurrentHashMap<K, CopyOnWriteArrayList<SseEmitter>>()
    private val connectionCounter = AtomicInteger(0)

    private val scheduler = Executors.newSingleThreadScheduledExecutor().also {
        it.scheduleAtFixedRate({
            try {
                sendKeepAlive()
            } catch (e: Throwable) {
                logger.error("KeepAlive failed", e)
            }
        }, 2, 2, TimeUnit.SECONDS)
    }

    protected fun createConnection(key: K, timeoutHours: Long = 1): SseEmitter {
        val connId = connectionCounter.incrementAndGet()
        val emitter = SseEmitter(TimeUnit.HOURS.toMillis(timeoutHours))

        listeners.computeIfAbsent(key) { CopyOnWriteArrayList() }.add(emitter)
        logger.info("[SSE] Client connected. Key: $key | ConnID: $connId")

        val cleanup = {
            logger.info("[SSE] Client disconnected. Key: $key | ConnID: $connId")
            removeEmitter(key, emitter)
        }
        emitter.onCompletion(cleanup)
        emitter.onTimeout(cleanup)
        emitter.onError { cleanup() }

        // MUDANÇA: Usa o safeSend
        safeSend(emitter, SseEmitter.event().name("connected").data("Connected (ConnID: $connId)"))

        return emitter
    }

    fun broadcast(key: K, eventName: String, data: Any) {
        val keyListeners = listeners[key] ?: return

        val deadEmitters = mutableListOf<SseEmitter>()
        keyListeners.forEach { emitter ->
            if (!safeSend(emitter, SseEmitter.event().name(eventName).data(data))) {
                deadEmitters.add(emitter)
            }
        }
        if (deadEmitters.isNotEmpty()) removeEmitters(key, deadEmitters)
    }

    private fun sendKeepAlive() {
        listeners.forEach { (key, list) ->
            if (list.isNotEmpty()) {
                val deadEmitters = mutableListOf<SseEmitter>()
                val now = System.currentTimeMillis()

                list.forEach { emitter ->

                    if (!safeSend(emitter, SseEmitter.event().comment("keep-alive: $now"))) {
                        deadEmitters.add(emitter)
                    }
                }
                if (deadEmitters.isNotEmpty()) removeEmitters(key, deadEmitters)
            }
        }
    }

    protected fun safeSend(emitter: SseEmitter, event: SseEmitter.SseEventBuilder): Boolean {
        return try {
            synchronized(emitter) {
                emitter.send(event)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun removeEmitter(key: K, emitter: SseEmitter) {
        listeners.compute(key) { _, list ->
            list?.remove(emitter)
            // If list is empty after removal, return null to remove the Key from the Map
            if (list == null || list.isEmpty()) null else list
        }
    }
    private fun removeEmitters(key: K, emitters: List<SseEmitter>) {
        listeners.compute(key) { _, list ->
            list?.removeAll(emitters)
            if (list == null || list.isEmpty()) null else list
        }
    }
    protected fun getListenerCount(key: K): Int = listeners[key]?.size ?: 0

    @PreDestroy
    fun shutdown() {
        logger.info("Shutting down Service Sent Event executor")
        scheduler.shutdown()
        listeners.values.forEach { list ->
            list.forEach { it.complete() }
        }
    }
}