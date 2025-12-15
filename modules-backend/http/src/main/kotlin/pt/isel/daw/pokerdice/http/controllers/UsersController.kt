package pt.isel.daw.pokerdice.http.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.controllers.helpers.Uris
import pt.isel.daw.pokerdice.http.controllers.sse.UsersSse
import pt.isel.daw.pokerdice.http.mappers.handler
import pt.isel.daw.pokerdice.http.mappers.toHttp
import pt.isel.daw.pokerdice.http.model.UserInputModel
import pt.isel.daw.pokerdice.http.model.user.InvitationOutputModel
import pt.isel.daw.pokerdice.http.model.user.UserHomeOutputModel
import pt.isel.daw.pokerdice.http.model.user.UserTokenCreateOutputModel
import pt.isel.daw.pokerdice.services.game.UserService
import pt.isel.daw.pokerdice.utils.mapSuccess


@RestController
@RequestMapping(Uris.USERS)
class UsersController(
    private val userService: UserService,
    private val usersSse: UsersSse,
) {

    @PostMapping("/admin")
    fun createAdminUserAccount(
        @RequestBody body: UserInputModel
    ): ResponseEntity<*> {
        val result = userService.createAdministrator(body.username, body.password)
            .mapSuccess { userId -> UserHomeOutputModel(userId, body.username) }

        return handler(result, HttpStatus.CREATED) { error -> error.toHttp() }
    }

    @PostMapping
    fun createUserAccount(
        @RequestBody body: UserInputModel,
    ): ResponseEntity<*> {
        val result = userService.createUser(body.username, body.password, body.invitationCode!!)
            .mapSuccess { userId ->
                usersSse.broadcastUserEvent(
                    "user-created",
                    mapOf("id" to userId, "username" to body.username)
                )
                UserHomeOutputModel(userId, body.username)
            }

        return handler(result, HttpStatus.CREATED) { error -> error.toHttp() }
    }


    @PostMapping("/login")
    fun token(
        @RequestBody body: UserInputModel
    ): ResponseEntity<*> {
        val result = userService.createToken(body.username, body.password)
            .mapSuccess { token -> UserTokenCreateOutputModel(token.tokenValue) }
        return handler(result, HttpStatus.OK) { error -> error.toHttp() }
    }


    @PostMapping("/logout")
    fun logout(
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        val result = userService.logout(authUser.user)
        return handler(result, HttpStatus.NO_CONTENT) { error -> error.toHttp() }
    }

    @PostMapping("/invitation")
    fun createInvitation(
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        val result = userService.newInvite(authUser.user)
            .mapSuccess { code -> InvitationOutputModel(code) }
        return handler(result, HttpStatus.CREATED) { error -> error.toHttp() }
    }


    @GetMapping("/{id}")
    fun getUserById(
        @PathVariable id: Int
    ): ResponseEntity<*> {
        val result = userService.getUserById(id)
        return handler(result, HttpStatus.OK) { error -> error.toHttp() }
    }

    @GetMapping("/me")
    fun sessionCheck(
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        val user = authUser.user
        val status = userService.getPlayerStatusId(user)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                mapOf(
                    "id" to user.id,
                    "username" to user.username,
                    "lobbyId" to status?.first,
                    "matchId" to status?.second,
                )
            )
    }

    @GetMapping("me/stats")
    fun userStats(
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        val user = authUser.user
        val stats = userService.getPlayerStats(user)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(stats)
    }

    @GetMapping("/all")
    fun getAllUsers(
    ): ResponseEntity<*> =
        ResponseEntity
            .status(HttpStatus.OK)
            .body(userService.getAllUsers())
}
