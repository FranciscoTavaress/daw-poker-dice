package pt.isel.daw.pokerdice.http.controllers.match

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import pt.isel.daw.pokerdice.domain.game.EvaluatedHand
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.Uris
import pt.isel.daw.pokerdice.http.mappers.handler
import pt.isel.daw.pokerdice.http.mappers.toHttp
import pt.isel.daw.pokerdice.http.model.play.HandResultOutput
import pt.isel.daw.pokerdice.http.model.play.InfoOutput
import pt.isel.daw.pokerdice.http.model.play.ReRollInputModel
import pt.isel.daw.pokerdice.services.game.MatchService
import pt.isel.daw.pokerdice.utils.Failure
import pt.isel.daw.pokerdice.utils.Success
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.UUID

@RestController
class MatchController(
    private val matchServices: MatchService,
    private val matchSse: MatchSse
) {
    @PostMapping(Uris.Match.CREATE)
    fun createMatch(
        @PathVariable lobbyId: String,
        authUser: AuthenticatedUser,
    ): ResponseEntity<*> =
        handler(matchServices.createMatch(authUser.user, UUID.fromString(lobbyId)), HttpStatus.CREATED) {
                error ->
            error.toHttp()
        }

    @PostMapping(Uris.Match.PLAY)
    fun rollDice(
        @PathVariable matchId: String,
        authUser: AuthenticatedUser,
    ): ResponseEntity<*> {
        val result = matchServices.play(UUID.fromString(matchId), authUser.user, holdDicePositions = null)

        val handResult =
            when (result) {
                is Success -> {
                    val hand = result.value
                    val data = HandResultOutput(hand.dice.map { it.face.name }, EvaluatedHand.convert(hand).rank.toString())
                    matchSse.broadcastToMatch(
                        UUID.fromString(matchId),
                        "player-roll",
                        mapOf(
                            "player" to authUser.user.username,
                            "hand" to data
                        )
                    )
                    success(data)
                }
                is Failure -> failure(result.value)
            }

        return handler(handResult, HttpStatus.OK) { error -> error.toHttp() }
    }

    @PostMapping(Uris.Match.PLAY_AGAIN)
    fun rollDiceAgain(
        @PathVariable matchId: String,
        @RequestBody holdDiceInput: ReRollInputModel,
        authUser: AuthenticatedUser,
    ): ResponseEntity<*> {
        val result = matchServices.play(UUID.fromString(matchId), authUser.user, holdDiceInput.holdDices)

        val handResult =
            when (result) {
                is Success -> {
                    val hand = result.value
                    success(HandResultOutput(hand.dice.map { it.face.name }, EvaluatedHand.convert(hand).rank.toString()))
                }
                is Failure -> failure(result.value)
            }

        return handler(handResult, HttpStatus.OK) { error -> error.toHttp() }
    }

    @PostMapping(Uris.Match.HOLD_DICES)
    fun holdDices(
        @PathVariable matchId: String,
        authUser: AuthenticatedUser,
    ): ResponseEntity<*> {
        val result = matchServices.endPlay(UUID.fromString(matchId), authUser.user)

        val handResult =
            when (result) {
                is Success -> {
                    val hand = result.value
                    val data = HandResultOutput(hand.dice.map { it.face.name }, EvaluatedHand.convert(hand).rank.toString())
                    matchSse.broadcastToMatch(
                        UUID.fromString(matchId),
                        "player-end-turn",
                        mapOf(
                            "player" to authUser.user.username,
                            "hand" to data
                        )
                    )
                    success(data)
                }
                is Failure -> failure(result.value)
            }

        return handler(handResult, HttpStatus.OK) { error -> error.toHttp() }
    }

    @PostMapping(Uris.Match.COMPLETE_ROUND)
    fun completeRound(
        @PathVariable matchId: String,
    ): ResponseEntity<*> {
        val messageResult =
            when (val result = matchServices.completeRound(UUID.fromString(matchId))) {
                is Success -> {
                    val info = InfoOutput(result.value)
                    matchSse.broadcastToMatch(
                        UUID.fromString(matchId),
                        "round-complete",
                        info
                    )
                    success(info)
                }

                is Failure -> failure(result.value)
            }

        return handler(messageResult, HttpStatus.OK) { error -> error.toHttp() }
    }

    @PostMapping(Uris.Match.BEGIN_ROUND)
    fun startRound(
        @PathVariable matchId: String,
    ): ResponseEntity<*> =
        handler(matchServices.startRound(UUID.fromString(matchId)), HttpStatus.OK) {
                error ->
            error.toHttp()
        }.also { resp ->
            if (resp.statusCode.is2xxSuccessful) {
                matchSse.broadcastToMatch(
                    UUID.fromString(matchId),
                    "round-start",
                    mapOf("matchId" to matchId)
                )
            }
        }

    @GetMapping(Uris.Match.HAND)
    fun getPlayerHand(
        @PathVariable matchId: String,
        authUser: AuthenticatedUser,
    ): ResponseEntity<*> =
        handler(matchServices.getPlayerHand(UUID.fromString(matchId), authUser.user), HttpStatus.OK) {
                error ->
            error.toHttp()
        }

    @GetMapping(Uris.Match.ROUND_INFO)
    fun getRoundPlayersInfo(
        @PathVariable matchId: String,
    ): ResponseEntity<*> =
        handler(matchServices.getRoundPlayersInfo(UUID.fromString(matchId)), HttpStatus.OK) {
                error ->
            error.toHttp()
        }
}
