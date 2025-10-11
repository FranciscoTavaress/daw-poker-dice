package pt.isel.daw.pokerdice.http.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import pt.isel.daw.pokerdice.http.Uris
import pt.isel.daw.pokerdice.http.model.Problem
import pt.isel.daw.pokerdice.http.model.lobby.LobbyInputModel
import pt.isel.daw.pokerdice.services.LobbiesService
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
    ): ResponseEntity<*> {
        val res = lobbiesService.createLobby(
            input.name,
            input.description,
            input.maxPlayers,
            input.numRounds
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
                    UserCreationError.InsecurePassword -> Problem.response(400, Problem.insecurePassword)
                    UserCreationError.UserAlreadyExists -> Problem.response(400, Problem.userAlreadyExists)
                }
    }
}
