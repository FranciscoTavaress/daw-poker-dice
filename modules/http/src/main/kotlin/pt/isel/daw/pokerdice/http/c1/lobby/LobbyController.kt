package pt.isel.daw.pokerdice.http.c1.lobby

//import org.springframework.http.HttpStatus
//import org.springframework.http.ResponseEntity
//import org.springframework.web.bind.annotation.GetMapping
//import org.springframework.web.bind.annotation.PathVariable
//import org.springframework.web.bind.annotation.PostMapping
//import org.springframework.web.bind.annotation.PutMapping
//import org.springframework.web.bind.annotation.RequestBody
//import org.springframework.web.bind.annotation.RestController
//import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
//import pt.isel.daw.pokerdice.http.Uris
//import pt.isel.daw.pokerdice.http.mappers.handler
//import pt.isel.daw.pokerdice.http.mappers.toHttp
//import pt.isel.daw.pokerdice.http.model.lobby.LobbyIdOutput
//import pt.isel.daw.pokerdice.http.model.lobby.LobbyInputModel
//import pt.isel.daw.pokerdice.http.model.lobby.LobbyOutputModel
//import pt.isel.daw.pokerdice.services.game.LobbiesService
//import pt.isel.daw.pokerdice.utils.mapSuccess
//import java.util.UUID
//
//@RestController
//class LobbyController(
//    private val lobbiesService: LobbiesService,
//    private val lobbySse: LobbySse
//) {
//    @PostMapping(Uris.Lobby.CREATE)
//    fun createLobby(
//        @RequestBody input: LobbyInputModel,
//        authUser: AuthenticatedUser,
//    ): ResponseEntity<*> {
//        val result =
//            lobbiesService.createLobby(
//                input.name,
//                input.description,
//                authUser.user,
//                input.expectedPlayers,
//                input.rounds,
//                input.initialBalance,
//                input.ante,
//            )
//
//        val output = result.mapSuccess { lobbyId -> LobbyIdOutput(lobbyId) }
//
//        return handler(output, HttpStatus.CREATED) { error -> error.toHttp() }
//    }
//
//    @PostMapping(Uris.Lobby.JOIN)
//    fun joinLobby(
//        @PathVariable lobbyId: UUID,
//        authUser: AuthenticatedUser,
//    ): ResponseEntity<*> {
//        val result = lobbiesService.join(lobbyId, authUser.user)
//            .mapSuccess { id ->
//                lobbySse.broadcastToLobby(lobbyId,
//                    "player-joined",
//                    mapOf("username" to authUser.user.username)
//                )
//                LobbyIdOutput(id)
//            }
//
//        return handler(result, HttpStatus.OK) { error ->
//            error.toHttp()
//        }
//    }
//
//
//    @PutMapping(Uris.Lobby.LEAVE)
//    fun leaveLobby(
//        @PathVariable lobbyId: UUID,
//        authUser: AuthenticatedUser,
//    ): ResponseEntity<*> {
//        val result = lobbiesService.leaveLobby(lobbyId, authUser.user)
//            .mapSuccess { id ->
//                lobbySse.broadcastToLobby(
//                    lobbyId,
//                    "player-left",
//                    mapOf("username" to authUser.user.username)
//                )
//                LobbyIdOutput(id)
//            }
//
//        return handler(result, HttpStatus.OK) { error ->
//            error.toHttp()
//        }
//    }
//
//
//
//    @GetMapping(Uris.Lobby.LOBBY_INFO)
//    fun getLobbyInformation(
//        @PathVariable lobbyId: UUID
//    ): ResponseEntity<*> =
//        handler(lobbiesService.getLobbyInfo(lobbyId), HttpStatus.OK) {
//                error ->
//            error.toHttp()
//        }
//
//    @GetMapping(Uris.Lobby.LIST)
//    fun getAllLobbies(): ResponseEntity<*> {
//        return ResponseEntity
//            .status(HttpStatus.OK)
//            .body(
//                lobbiesService.getAll().map {
//                    LobbyOutputModel(
//                        it.name.value,
//                        it.description.value,
//                        it.host.username,
//                        it.state.toString(),
//                        it.matchSettings,
//                    )
//                },
//            )
//    }
//}
