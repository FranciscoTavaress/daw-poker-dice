package pt.isel.daw.pokerdice.http.controller

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.Uris
import pt.isel.daw.pokerdice.http.model.Problem
import pt.isel.daw.pokerdice.http.model.lobby.LobbyInputModel
import pt.isel.daw.pokerdice.http.model.lobby.LobbyOutputModel
import pt.isel.daw.pokerdice.services.LobbiesService
import pt.isel.daw.pokerdice.services.LobbyCreationError
import pt.isel.daw.pokerdice.services.UserCreationError
import pt.isel.daw.pokerdice.utils.Failure
import pt.isel.daw.pokerdice.utils.Success

@RestController
class LobbyController(
    private val lobbiesService: LobbiesService
) {

    @PostMapping(Uris.Lobby.CREATE)
    fun create(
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
                ResponseEntity.status(201)
                    .header(
                        "Location",
                        Uris.Users.byId(res.value).toASCIIString(),
                    ).build<Unit>()

            is Failure ->
                when (res.value) {
                    LobbyCreationError.InvalidLobbyAttributes -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.LobbyAlreadyExists -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                    LobbyCreationError.InvalidLobbyDescription -> Problem.response(401, Problem.userAlreadyExists) // TODO()
                }
        }
    }


    @GetMapping(Uris.Lobby.LIST)
    fun getAllLobbies(): ResponseEntity<*> {
        return ResponseEntity
            .status(HttpStatus.OK)
            .header(
                "Location",
                "/api/lobbies",
            )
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


}
