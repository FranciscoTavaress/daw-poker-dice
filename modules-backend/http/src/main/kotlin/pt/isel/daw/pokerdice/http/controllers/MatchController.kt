package pt.isel.daw.pokerdice.http.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.Uris
import pt.isel.daw.pokerdice.http.controllers.MatchController.Events.MatchInit
import pt.isel.daw.pokerdice.http.mappers.handler
import pt.isel.daw.pokerdice.http.mappers.toHttp
import pt.isel.daw.pokerdice.http.model.play.ReRollInputModel
import pt.isel.daw.pokerdice.http.sse.LobbyInfoSse
import pt.isel.daw.pokerdice.http.sse.MatchSse
import pt.isel.daw.pokerdice.services.errors.MatchError
import pt.isel.daw.pokerdice.services.game.MatchService
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.mapSuccess
import java.util.*

@RestController
@RequestMapping("${Uris.PREFIX}/match")
class MatchController(
    private val matchServices: MatchService,
    val lobbyInfoSse: LobbyInfoSse,
    val matchSse: MatchSse,
) {

    @PostMapping("/lobby/{lobbyId}")
    fun startMatch(
        @PathVariable lobbyId: UUID,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> =
        matchServices
            .createMatch(authUser.user,lobbyId)
            .mapSuccess {  matchId ->
                lobbyInfoSse.broadcastToLobby(
                    lobbyId=lobbyId,
                    eventType = MatchInit.type,
                    payload = mapOf("matchId" to matchId)
                )
                MatchDto(matchId)
            }
            .responseHandler(HttpStatus.CREATED)

    @PostMapping("/play/{matchId}")
    fun rollDice(
        @PathVariable matchId: UUID,
        authUser: AuthenticatedUser
    ): ResponseEntity<*>{
        val play = matchServices.play(matchId, authUser.user, holdDicePositions = null)
        play.mapSuccess {
            updateInfoPayload(matchId).mapSuccess { payload ->
                matchSse.broadcastToMatch(
                    matchId = matchId,
                    eventType = Events.RollDices.type,
                    payload = payload
                )
            }
        }

        return play.responseHandler()
    }

    @PostMapping("/play/again/{matchId}")
    fun rollAgain(
        @PathVariable matchId: UUID,
        @RequestBody holdDiceInput: ReRollInputModel,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        val play = matchServices.play(matchId, authUser.user, holdDiceInput.holdDices)
        play.mapSuccess {
            updateInfoPayload(matchId).mapSuccess { payload ->
                matchSse.broadcastToMatch(
                    matchId = matchId,
                    eventType = Events.ReRollDices.type,
                    payload = payload
                )
            }
        }
        return play.responseHandler()
    }

    @PostMapping("/hold/{matchId}")
    fun holdDices(
        @PathVariable matchId: UUID,
        authUser: AuthenticatedUser
    ): ResponseEntity<*>{
        val hold = matchServices.endPlay(matchId, authUser.user)
        hold.mapSuccess {
            updateInfoPayload(matchId).mapSuccess { payload ->
                matchSse.broadcastToMatch(
                    matchId = matchId,
                    eventType = Events.HoldDices.type,
                    payload = payload
                )
            }
        }
        return hold.responseHandler()
    }

    @PostMapping("/round/complete/{matchId}")
    fun completeRound(@PathVariable matchId: UUID): ResponseEntity<*>{
        val match = matchServices.completeRound(matchId)
        match.mapSuccess { msg ->
            println("DEBUG: Controller received message from Service: '$msg'")
        }
        match.mapSuccess { msg ->
            updateInfoPayload(matchId, msg).mapSuccess { payload->
                matchSse.broadcastToMatch(
                    matchId = matchId,
                    eventType = Events.RoundClose.type,
                    payload = payload
                )
            }
        }
        return match.responseHandler()
    }

    @PostMapping("/round/begin/{matchId}")
    fun startRound(@PathVariable matchId: UUID): ResponseEntity<*> {
        val match = matchServices.startRound(matchId)
        match.mapSuccess {
            updateInfoPayload(matchId).mapSuccess { payload ->
                matchSse.broadcastToMatch(
                    matchId = matchId,
                    eventType = Events.RoundInit.type,
                    payload = payload
                )
            }
        }
        return match.responseHandler()
    }


    @GetMapping("/info/{matchId}")
    fun getMatchInfo(@PathVariable matchId: UUID): ResponseEntity<*> {
        return updateInfoPayload(matchId)
            .responseHandler()
    }

    @GetMapping("/{matchId}/events/subscribe")
    fun subscribeToMatchEvents(@PathVariable matchId: UUID): SseEmitter{
        return matchSse.subscribe(matchId,Events.Subscribed.type)
    }

    fun updateInfoPayload(matchId: UUID, msg: String?=null): Either<MatchError, Map<String, Any?>> = matchServices
        .getInfoToUpdate(matchId)
        .mapSuccess { info ->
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
                        //rerolls left
                    )
                },
                "message" to msg

            )

        }

    @GetMapping("/hand/{matchId}")
    fun getPlayerHand(@PathVariable matchId: UUID, authUser: AuthenticatedUser){
        TODO()
    }

    @GetMapping("/{matchId}/events")
    fun getMatchEvents(@PathVariable matchId: UUID){
        TODO()
    }

    sealed class Events(val type: String){
        data object Subscribed: Events("subscribed")
        data object MatchInit: Events("match-started")
        data object RoundInit: Events("round-started")
        data object RoundClose: Events("round-ended")
        data object RollDices: Events("roll-dices")
        data object ReRollDices: Events("re-roll-dices")
        data object HoldDices: Events("hold-dices")
    }

    //Dtos
    data class MatchDto(val matchId: UUID)

    private fun  <T> Either<MatchError, T>.responseHandler(
        successStatus: HttpStatus = HttpStatus.OK,
    ): ResponseEntity<*> {
        return handler(this, successStatus){error ->  error.toHttp()}
    }

}