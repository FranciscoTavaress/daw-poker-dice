package pt.isel.daw.pokerdice.http.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.Uris
import pt.isel.daw.pokerdice.http.model.Problem
import pt.isel.daw.pokerdice.http.model.lobby.LobbyInputModel
import pt.isel.daw.pokerdice.http.model.lobby.LobbyOutputModel
import pt.isel.daw.pokerdice.services.LobbiesService
import pt.isel.daw.pokerdice.services.LobbyCreationError
import pt.isel.daw.pokerdice.services.LobbyJoinError
import pt.isel.daw.pokerdice.services.LobbyLeaveError
import pt.isel.daw.pokerdice.utils.Failure
import pt.isel.daw.pokerdice.utils.Success
import java.util.UUID

@RestController
class LobbyController(
    private val lobbiesService: LobbiesService
) {

    @PostMapping(Uris.Lobby.CREATE)
    fun createLobby(
        @RequestBody input: LobbyInputModel,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        val res = lobbiesService.createLobby(
            input.name,
            input.description,
            authUser.user,
            input.expectedPlayers,
            input.rounds,
            input.initialBalance,
            input.ante
        )

        return when (res) {
            is Success ->
                ResponseEntity
                    .status(HttpStatus.CREATED)
                    .header(
                        "Location",
                        Uris.Users.byUuid(res.value).toASCIIString(),
                    ).body("Lobby created successfully")

            is Failure ->
                when (res.value) {
                    LobbyCreationError.InvalidLobbyAttributes -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.LobbyAlreadyExists -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.InvalidLobbyDescription -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.UserAlreadyInLobby -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.LobbyNameAlreadyExists -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.InitialBalanceLessThanAnte -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.InvalidAnte -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.InvalidExpectedPlayers -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.InvalidInitialBalance -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.InvalidRounds -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                }
        }
    }

    @PostMapping(Uris.Lobby.JOIN)
    fun joinLobby(
        @PathVariable lobbyId: String,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        return when (val result = lobbiesService.join(UUID.fromString(lobbyId), authUser.user)) {
            is Success ->
                ResponseEntity
                    .status(HttpStatus.OK)
                    .body("Successfully joined lobby ${result.value}")

            is Failure ->
                when(result.value) {
                    LobbyJoinError.LobbyIsFull -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyJoinError.UserAlreadyInLobby -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyJoinError.LobbyNotFound -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyJoinError.LobbyIsNotWaiting -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                }

        }
    }


    @PutMapping(Uris.Lobby.LEAVE)
    fun leaveLobby(
        @PathVariable lobbyId: String,
        authUser: AuthenticatedUser
    ) : ResponseEntity<*> {
        return when(val result = lobbiesService.leaveLobby(UUID.fromString(lobbyId), authUser.user)) {
            is Success ->
                ResponseEntity
                    .status(HttpStatus.OK)
                    .body("Successfully left lobby ${result.value}")

            is Failure ->
                when(result.value) {
                    LobbyLeaveError.LobbyNotFound -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyLeaveError.UserIsNotInLobby -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                }
        }
    }


    @GetMapping(Uris.Lobby.LIST)
    fun getAllLobbies(): ResponseEntity<*> {
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(lobbiesService.getAll().map {
                LobbyOutputModel(
                    it.name.value,
                    it.description.value,
                    it.host.username,
                    it.state.toString(),
                    it.matchSettings
                )
            })
    }

}
