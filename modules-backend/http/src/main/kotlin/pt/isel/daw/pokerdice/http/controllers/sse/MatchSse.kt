package pt.isel.daw.pokerdice.http.controllers.sse

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import pt.isel.daw.pokerdice.http.controllers.MatchController.Events
import pt.isel.daw.pokerdice.http.controllers.helpers.Uris
import pt.isel.daw.pokerdice.http.controllers.helpers.toFacesString
import pt.isel.daw.pokerdice.services.game.MatchService
import pt.isel.daw.pokerdice.utils.mapSuccess
import java.util.*

@RestController
class MatchSse(
    private val matchServices: MatchService
): SseEventBus<UUID>() {

    @GetMapping("${Uris.MATCH}/{matchId}/events/subscribe")
    fun subscribe(@PathVariable matchId: UUID, evenType:String = Events.Subscribed.type): SseEmitter{
        val emitter = createConnection(matchId)
        try {
            val snapshot = matchServices.getInfoToUpdate(matchId)
            val payload= snapshot.mapSuccess { info ->
                mapOf(
                    "matchId" to info.match.id,
                    "matchStatus" to info.match.status.toDbValue(),
                    "matchIsStarted" to info.match.isStarted,
                    "matchIsCompleted" to info.match.isCompleted,
                    "lobbyId" to info.lobby.id,
                    "lobbyName" to info.lobby.name,
                    "ante" to info.match.ante,
                    "totalRounds" to info.match.totalRounds,
                    "currRound" to info.info?.roundIdx,
                    "roundBet" to info.info?.totalBet,
                    "players" to info.info?.players?.map { player ->
                        mapOf(
                            "name" to player.username,
                            "hand" to player.hand.toString().toFacesString(),
                            "rank" to player.handRank,
                            "balance" to player.balance,
                            "state" to player.gameState.toString(),
                            "rerollsLeft" to 3-player.numOfPlays
                        )
                    }
                )
            }
            safeSend(
                emitter,
                SseEmitter.event()
                    .name(evenType)
                    .data(payload)
            )
        }catch (e: Exception) {
            emitter.completeWithError(e)
        }

        return emitter
    }

    fun broadcastToMatch(matchId: UUID, eventType: String, payload: Any) {
        if (getListenerCount(matchId) == 0) return
        try {
            broadcast(matchId, eventType, payload)
        } catch (e: Exception) {
            logger.error("Error broadcasting match", e)
        }

    }
}