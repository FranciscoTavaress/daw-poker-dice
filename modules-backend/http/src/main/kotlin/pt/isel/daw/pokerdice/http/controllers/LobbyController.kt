package pt.isel.daw.pokerdice.http.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.controllers.helpers.Uris
import pt.isel.daw.pokerdice.http.controllers.LobbyController.Events.LobbyInit
import pt.isel.daw.pokerdice.http.controllers.broadcasts.broadcastLobbyAvailability
import pt.isel.daw.pokerdice.http.controllers.broadcasts.broadcastNewLobby
import pt.isel.daw.pokerdice.http.controllers.broadcasts.broadcastPlayerEvent
import pt.isel.daw.pokerdice.http.controllers.broadcasts.broadcastPlayerLeaveEvent
import pt.isel.daw.pokerdice.http.mappers.handler
import pt.isel.daw.pokerdice.http.mappers.toHttp
import pt.isel.daw.pokerdice.http.controllers.sse.LobbiesSse
import pt.isel.daw.pokerdice.http.controllers.sse.LobbiesSse.LobbyDto
import pt.isel.daw.pokerdice.http.controllers.sse.LobbyInfoSse
import pt.isel.daw.pokerdice.services.errors.LobbyError
import pt.isel.daw.pokerdice.services.game.LobbiesService
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.mapSuccess
import java.util.*

@RestController
@RequestMapping(Uris.LOBBIES)
class LobbyController(
    val lobbiesService: LobbiesService,
    val lobbyInfoSse: LobbyInfoSse,
    val lobbiesSse: LobbiesSse
) {

    @PostMapping
    fun createLobby(
        @RequestBody input: LobbyInput,
        authUser: AuthenticatedUser,
    ): ResponseEntity<*> =
        lobbiesService
            .createLobby(
                name = input.name,
                description = input.description,
                host = authUser.user,
                expectedPlayers = input.expectedPlayers,
                rounds = input.rounds,
                initialBalance = input.initialBalance,
                ante = input.ante
            )
            .mapSuccess { id ->
                broadcastNewLobby(id)
                LobbyDto(id)
            }
            .responseHandler(HttpStatus.CREATED)


    @PostMapping("/join/{lobbyId}")
    fun joinLobby(
        @PathVariable lobbyId: UUID,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> =
        lobbiesService
            .join(lobbyId, authUser.user)
            .mapSuccess { id ->
                broadcastPlayerEvent(id,Events.Join,authUser)
                broadcastLobbyAvailability(id)
                LobbyDto(id)
            }
            .responseHandler()

    @PutMapping("/leave/{lobbyId}")
    fun leaveLobby(
        @PathVariable lobbyId: UUID,
        authUser: AuthenticatedUser
    ): ResponseEntity<*> =
        lobbiesService
            .leaveLobby(lobbyId, authUser.user)
            .mapSuccess { res ->
                broadcastPlayerLeaveEvent(res,Events.Leave,authUser)
                broadcastLobbyAvailability(res.first)
                LobbyDto(res.first)
            }
            .responseHandler()



    @GetMapping
    fun getLobbies(): ResponseEntity<*> =
        ResponseEntity
            .status(HttpStatus.OK)
            .body(
                lobbiesService.getAll()
                    .filter { it.state is Lobby.LobbyState.WaitingForPlayers }
                    .map {
                        LobbyDto(
                            id = it.id.toString(),
                            name = it.name.value,
                            hostName = it.host.username,
                            maxRounds = it.matchSettings.maxRounds
                        )
                    }
            )


    @GetMapping("/info/{lobbyId}")
    fun getLobbyInformation(
        @PathVariable lobbyId: UUID
        ): ResponseEntity<*> =
           handler(lobbiesService.getLobbyInfo(lobbyId), HttpStatus.OK) {
                    error ->
                error.toHttp()
        }

    @GetMapping("/check")
    fun checkUser(authUser: AuthenticatedUser): ResponseEntity<*> {
        val res =lobbiesService.checkState(authUser)
        val body = mapOf("status" to res?.first , "id" to res?.second)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(body)
    }


    @GetMapping("/{lobbyId}")
    fun getLobby(@PathVariable lobbyId: UUID): ResponseEntity<*> =
        lobbiesService.getLobbyInfo(lobbyId).responseHandler()


    //SSE Event Types
    sealed class Events(val type: String){
        data object LobbiesInit: Events("lobbies-init")
        data object LobbyInit: Events("lobby-init")
        data object Join: Events("player-joined")
        data object Leave: Events("player-left")
        data object LobbyNonAvailable: Events("lobby-non-available")
        data object LobbyCreated: Events("lobby-added")
    }

    //Dtos
    data class LobbyDto(val lobbyId: UUID)

    data class LobbyInput(
        val name: String,
        val description: String,
        val expectedPlayers: Int,
        val rounds: Int,
        val initialBalance: Int,
        val ante: Int,
    )

    private fun  <T> Either<LobbyError, T>.responseHandler(
        successStatus: HttpStatus = HttpStatus.OK,
    ): ResponseEntity<*> {
        return handler(this, successStatus){error ->  error.toHttp()}
    }

}