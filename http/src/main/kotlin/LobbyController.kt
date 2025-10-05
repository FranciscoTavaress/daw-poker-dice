package pt.isel.http

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import pt.isel.domain.lobby.Lobby
import pt.isel.http.model.LobbyInput
import pt.isel.http.model.Problem
import pt.isel.service.*


@RestController
class LobbyController(
    private val lobbyService: LobbyService
) {


    @PostMapping("/api/lobbies")
    fun createLobby(
        @RequestBody lobbyInput: LobbyInput
    ) : ResponseEntity<*> {
        val result: Either<LobbyError, Lobby> =
            lobbyService
                .createLobby(lobbyInput.name, lobbyInput.description, lobbyInput.matchSetup)

        return when (result) {
            is Success ->
                ResponseEntity
                    .status(HttpStatus.CREATED)
                    .header(
                        "Location",
                        "/api/lobbies/${result.value.id}",
                    ).build<Unit>()

            is Failure ->
                when (result.value) {
                    is LobbyError.LobbyNameAlreadyUsed ->
                        Problem.EmailAlreadyInUse.response(
                            HttpStatus.CONFLICT,
                        )
                }
        }
    }
}