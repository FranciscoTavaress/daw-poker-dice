package pt.isel.http.controller

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.user.AuthenticatedUser
import pt.isel.http.Uris
import pt.isel.http.model.lobby.LobbyInput
import pt.isel.http.model.Problem
import pt.isel.http.model.lobby.LobbyOutput
import pt.isel.service.*
import java.net.URI


@RestController
class LobbyController(
    private val lobbyService: LobbyService
) {
    @PostMapping(Uris.Lobby.CREATE)
    fun createLobby(
        @RequestBody lobbyInput: LobbyInput,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        val result: Either<LobbyError, Lobby> =
            lobbyService
                .createLobby(
                    lobbyInput.name,
                    lobbyInput.description,
                    authUser.user,
                    lobbyInput.maxPlayers,
                    lobbyInput.numRounds
                )

        return when (result) {
            is Success ->
                ResponseEntity
                    .status(HttpStatus.CREATED)
                    .header(
                        "Location",
                        "/api/lobbies/${result.value.id.value}",
                    ).body("Lobby created successfully")

            is Failure ->
                failureHandler(result)
        }
    }

    @PutMapping(Uris.Lobby.JOIN)
    fun joinLobby(
        @PathVariable lobbyId: String,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        return when (val result: Either<LobbyError, Lobby> = lobbyService.joinLobby(lobbyId.toInt(), authUser.user)) {
            is Success ->
                ResponseEntity
                    .status(HttpStatus.OK)
                    .header(
                        "Location",
                        "/api/lobbies/join/${result.value.id.value}",
                    ).body("You have successfully joined the lobby $lobbyId!")

            is Failure ->
                failureHandler(result)
        }
    }

    @PutMapping(Uris.Lobby.EXIT)
    fun exitLobby(
        @PathVariable lobbyId: String,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        //Forced success
        val result: Either.Right<Unit> = lobbyService.exitLobby(lobbyId.toInt(), authUser.user)
        return ResponseEntity
            .status(HttpStatus.OK)
            .header(
                "Location",
                "/api/lobbies/exit/${lobbyId}"
            )
            .body(result)//"You have successfully exited the lobby $lobbyId!"

    }


    @DeleteMapping(Uris.Lobby.DELETE)
    fun deleteAllLobbies(): ResponseEntity<*> {
        lobbyService.deleteAll()
        return ResponseEntity
            .status(HttpStatus.OK)
            .header(
                "Location",
                "/api/lobbies",
            ).body("All lobbies deleted")
    }


    @GetMapping(Uris.Lobby.GET_ALL)
    fun getAllLobbies(): ResponseEntity<*> {
        return ResponseEntity
            .status(HttpStatus.OK)
            .header(
                "Location",
                "/api/lobbies",
            )
            .body(lobbyService.getAll().map {
                LobbyOutput(
                    it.name.value,
                    it.description.value,
                    it.host.name,
                    it.state.toString(),
                    it.currentPlayers.map { player -> player.name }.toMutableList(),
                    it.matchSetup
                )
            })
    }


    private fun failureHandler(result: Either.Left<LobbyError>) =
        when (result.value) {
            is LobbyError.LobbyNameAlreadyUsed ->
                Problem.EmailAlreadyInUse.response(
                    HttpStatus.CONFLICT
                )

            is LobbyError.UserAlreadyInLobby ->
                Problem.UserAlreadyInLobby.response(
                    HttpStatus.CONFLICT
                )

            is LobbyError.LobbyIsFull ->
                Problem.LobbyIsFull.response(
                    HttpStatus.UNAUTHORIZED
                )

            is LobbyError.LobbyIsNotWaiting ->
                Problem.LobbyIsNotWaiting.response(
                    HttpStatus.BAD_REQUEST
                )
        }

}