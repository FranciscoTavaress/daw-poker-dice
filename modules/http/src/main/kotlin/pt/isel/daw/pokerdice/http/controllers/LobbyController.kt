package pt.isel.daw.pokerdice.http.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.Uris
import pt.isel.daw.pokerdice.http.model.Problem
import pt.isel.daw.pokerdice.http.model.lobby.LobbyInputModel
import pt.isel.daw.pokerdice.http.model.lobby.LobbyOutputModel
import pt.isel.daw.pokerdice.services.LobbiesService
import pt.isel.daw.pokerdice.services.LobbyCreationError
import pt.isel.daw.pokerdice.services.LobbyError
import pt.isel.daw.pokerdice.services.LobbyJoinError
import pt.isel.daw.pokerdice.utils.Failure
import pt.isel.daw.pokerdice.utils.Success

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
            input.ante
        )

        return when (res) {
            is Success ->
                ResponseEntity
                    .status(HttpStatus.CREATED)
                    .header(
                        "Location",
                        Uris.Users.byId(res.value).toASCIIString(),
                    ).body("Lobby created successfully")

            is Failure ->
                when (res.value) {
                    LobbyCreationError.InvalidLobbyAttributes -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.LobbyAlreadyExists -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.InvalidLobbyDescription -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.UserAlreadyInLobby -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.LobbyNameAlreadyExists -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                }
        }
    }

    @PutMapping(Uris.Lobby.JOIN)
    fun joinLobby(
        @PathVariable lobbyId: String,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        val result = lobbiesService.join(lobbyId.toInt(), authUser.user)
        return when (result) {
            is Success ->
                ResponseEntity
                    .status(HttpStatus.OK)
                    .body("Successfully joined lobby ${result.value}")

            is Failure ->
                when(result.value) {
                    LobbyJoinError.LobbyIsFull -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyJoinError.UserAlreadyInLobby -> Problem.response(401, Problem.userAlreadyExists) // TODO()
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
                    it.currentPlayers.map { player -> player.username }.toMutableList(),
                    it.matchSettings
                )
            })
    }


    @GetMapping(Uris.Lobby.GET_BY_ID)
    fun getSingleLobby(
        @PathVariable lobbyId: String
    ) : ResponseEntity<*> {
        val result = lobbiesService.getLobby(lobbyId.toInt())
        return when (result) {
            is Success -> ResponseEntity
                .status(HttpStatus.OK)
                .body(
                    LobbyOutputModel(
                        result.value.name.value,
                        result.value.description.value,
                        result.value.host.username,
                        result.value.state.toString(),
                        result.value.currentPlayers.map { player -> player.username }.toMutableList(),
                        result.value.matchSettings

                    )
                )

            is Failure ->
                when(result.value) {
                    LobbyError.LobbyNotFound -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                }
        }
    }

}
