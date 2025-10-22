package pt.isel.daw.pokerdice.http.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.Uris
import pt.isel.daw.pokerdice.http.mappers.handler
import pt.isel.daw.pokerdice.http.mappers.toHttp
import pt.isel.daw.pokerdice.http.model.play.ReRollInputModel
import pt.isel.daw.pokerdice.services.game.MatchService
import java.util.UUID

@RestController
class MatchController(
    private val matchServices: MatchService,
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
    ): ResponseEntity<*> =
        handler(matchServices.play(UUID.fromString(matchId), authUser.user), HttpStatus.OK) {
                error ->
            error.toHttp()
        }


    @PostMapping(Uris.Match.PLAY_AGAIN)
    fun rollDiceAgain(
        @PathVariable matchId: String,
        @RequestBody holdDiceInput: ReRollInputModel,
        authUser: AuthenticatedUser,
    ): ResponseEntity<*> =
        handler(matchServices.play(UUID.fromString(matchId), authUser.user, holdDiceInput.holdDices), HttpStatus.OK) {
                error ->
            error.toHttp()
        }

    @PostMapping(Uris.Match.HOLD_DICES)
    fun holdDices(
        @PathVariable matchId: String,
        authUser: AuthenticatedUser,
    ): ResponseEntity<*> =
        handler(matchServices.endPlay(UUID.fromString(matchId), authUser.user), HttpStatus.OK) {
                error ->
            error.toHttp()
        }

    @GetMapping(Uris.Match.GET_HAND)
    fun getPlayerHand(
        @PathVariable matchId: String,
        authUser: AuthenticatedUser,
    ): ResponseEntity<*> =
        handler(matchServices.getPlayerHand(UUID.fromString(matchId), authUser.user), HttpStatus.OK) {
                error ->
            error.toHttp()
        }

    @GetMapping(Uris.Match.GET_HANDS)
    fun getPlayersHands(
        @PathVariable matchId: String,
        authUser: AuthenticatedUser,
    ): ResponseEntity<*> {
        TODO()
    }

    @PostMapping(Uris.Match.COMPLETE_ROUND)
    fun completeRound(
        @PathVariable matchId: String,
    ): ResponseEntity<*> =
        handler(matchServices.completeRound(UUID.fromString(matchId)), HttpStatus.OK) {
                error ->
            error.toHttp()
        }

    @PostMapping(Uris.Match.BEGIN_ROUND)
    fun startRound(
        @PathVariable matchId: String,
    ): ResponseEntity<*> =
        handler(matchServices.startRound(UUID.fromString(matchId)), HttpStatus.OK) {
                error ->
            error.toHttp()
        }
}
