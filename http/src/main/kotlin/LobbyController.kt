package pt.isel.http

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.user.AuthenticatedUser
import pt.isel.http.model.lobby.LobbyInput
import pt.isel.http.model.Problem
import pt.isel.http.model.lobby.LobbyOutput
import pt.isel.service.*


@RestController
class LobbyController(
    private val lobbyService: LobbyService
) {


    @PostMapping("/api/lobbies")
    fun createLobby(
        @RequestBody lobbyInput: LobbyInput,
        authUser: AuthenticatedUser
    ) : ResponseEntity<*> {
        val result: Either<LobbyError, Lobby> =
            lobbyService
                .createLobby(lobbyInput.name, lobbyInput.description, authUser.user, lobbyInput.maxPlayers, lobbyInput.numRounds)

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

    @DeleteMapping("/api/lobbies")
    fun deleteAllLobbies() : ResponseEntity<*> {
        lobbyService.deleteAll()
        return ResponseEntity
            .status(HttpStatus.OK)
            .header(
                "Location",
                "/api/lobbies",
            ).body("All lobbies deleted")
    }

    @GetMapping("/api/lobbies")
    fun getAllLobbies() : ResponseEntity<*> {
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
                    it.state.toString(),
                    it.currentPlayers.map { player -> player.name }.toMutableList(),
                    it.matchSetup)
            })
    }


}