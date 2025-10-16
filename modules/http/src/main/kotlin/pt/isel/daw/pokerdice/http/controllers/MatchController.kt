package pt.isel.daw.pokerdice.http.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.http.Uris
import pt.isel.daw.pokerdice.http.model.Problem
import pt.isel.daw.pokerdice.services.match.MatchCreationError
import pt.isel.daw.pokerdice.services.match.MatchService
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.Failure
import pt.isel.daw.pokerdice.utils.Success
import java.util.UUID


class MatchController(
    private val matchServices: MatchService
) {

    @PostMapping(Uris.Match.CREATE)
    fun createMatch(
        @PathVariable lobbyId: String,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        return when (val result = matchServices.createMatch(authUser.user, UUID.fromString(lobbyId))) {
            is Success ->
                ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body("Match created successfully")

            is Failure ->
                when (result.value) {
                    MatchCreationError.LobbyNotFound -> Problem.response(404, Problem.lobbyNotFound)
                    MatchCreationError.UserNotInLobby -> Problem.response(404, Problem.lobbyNotFound)
                    MatchCreationError.MatchAlreadyOnGoing -> Problem.response(404, Problem.lobbyNotFound)
                    MatchCreationError.LobbyNotFull -> Problem.response(404, Problem.lobbyNotFound)
                    MatchCreationError.LobbyClosed -> Problem.response(404, Problem.lobbyNotFound)
                    MatchCreationError.UserNotHost -> Problem.response(404, Problem.lobbyNotFound)
                    MatchCreationError.UpdatingMatchPlayers -> Problem.response(404, Problem.lobbyNotFound)
                }
        }
    }


    @PostMapping(Uris.Match.PLAY)
    fun rollDice(
        @PathVariable matchId: String,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        TODO()
    }

    @PostMapping(Uris.Match.PLAY_AGAIN)
    fun rollDiceAgain(
        @PathVariable matchId: String,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        TODO()
    }

    @PostMapping(Uris.Match.HOLD_DICES)
    fun holdDices(
        @PathVariable matchId: String,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        TODO()
    }

    @GetMapping(Uris.Match.GET_HAND)
    fun getPlayerHand(
        @PathVariable matchId: String,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        TODO()
    }

    @PostMapping(Uris.Match.COMPLETE_ROUND)
    fun completeRound(
        @PathVariable matchId: String
    ): ResponseEntity<*> {
        TODO()
    }


    @PostMapping(Uris.Match.BEGIN_ROUND)
    fun beginRound(
        @PathVariable matchId: String
    ): ResponseEntity<*> {
        TODO()
    }


}