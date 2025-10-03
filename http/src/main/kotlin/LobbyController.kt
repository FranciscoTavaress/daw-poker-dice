package pt.isel.http

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import pt.isel.domain.lobby.Lobby
import pt.isel.service.LobbyService


@RestController
class LobbyController(
    private val lobbyService: LobbyService
) {


    @PostMapping("/api/lobbies")
    fun createLobby(
        @RequestBody lobby: Lobby
    ) : ResponseEntity<*> {
        val user =
            lobbyService
                .createLobby(lobby.name,lobby.description,lobby.matchSetup)

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .header(
                "Location",
                "/api/lobbies/${lobby.id}",
            ).build<Unit>()
    }
}