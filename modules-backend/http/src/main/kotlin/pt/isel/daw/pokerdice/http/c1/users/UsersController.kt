package pt.isel.daw.pokerdice.http.c1.users

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.Uris
import pt.isel.daw.pokerdice.http.mappers.handler
import pt.isel.daw.pokerdice.http.mappers.toHttp
import pt.isel.daw.pokerdice.http.model.AuthInvitation
import pt.isel.daw.pokerdice.http.model.UserInputModel
import pt.isel.daw.pokerdice.http.model.user.InvitationOutputModel
import pt.isel.daw.pokerdice.http.model.user.UserHomeOutputModel
import pt.isel.daw.pokerdice.http.model.user.UserTokenCreateOutputModel
import pt.isel.daw.pokerdice.services.game.*
import pt.isel.daw.pokerdice.utils.mapSuccess


@RestController
class UsersController(
    private val userService: UserService,
    private val usersSse: UsersSse,
) {

    /**Create Administrator*/
    @PostMapping(Uris.Users.CREATE_ADMIN)
    fun createAdminUserAccount(
        @RequestBody body: UserInputModel
    ): ResponseEntity<*> {
        val result = userService.createAdministrator(body.username, body.password)
            .mapSuccess { userId -> UserHomeOutputModel(userId, body.username) }

        return handler(result, HttpStatus.CREATED) { error -> error.toHttp() }
    }


    /**Create User*/
    @PostMapping(Uris.Users.CREATE_USER)
    fun createUserAccount(
        @RequestBody body: UserInputModel,
    ): ResponseEntity<*> {
        val result = userService.createUser(body.username, body.password, body.invitationCode!!)
            .mapSuccess { userId ->
                usersSse.broadcast(
                    "user-created",
                    mapOf("id" to userId, "username" to body.username)
                )
                UserHomeOutputModel(userId, body.username)
            }

        return handler(result, HttpStatus.CREATED) { error -> error.toHttp() }
    }


    /**Create Token**/
    @PostMapping(Uris.Users.TOKEN)
    fun token(
        @RequestBody body: UserInputModel
    ): ResponseEntity<*> {
        val result = userService.createToken(body.username, body.password)
            .mapSuccess { token -> UserTokenCreateOutputModel(token.tokenValue) }
        return handler(result, HttpStatus.OK) { error -> error.toHttp() }
    }


    @PostMapping(Uris.Users.LOGOUT)
    fun logout(
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        val result = userService.logout(authUser.user)
        return handler(result, HttpStatus.NO_CONTENT) { error -> error.toHttp() }
    }

    /**Create Invite*/
    @PostMapping(Uris.Users.INVITATION)
    fun createInvitation(
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        val result = userService.newInvite(authUser.user)
            .mapSuccess { code -> InvitationOutputModel(code) }
        return handler(result, HttpStatus.CREATED) { error -> error.toHttp() }
    }


    /**Get Specific User*/
    @GetMapping(Uris.Users.GET_BY_ID)
    fun getUserById(
        @PathVariable id: Int
    ): ResponseEntity<*> {
        val result = userService.getUserById(id)
        return handler(result, HttpStatus.OK) { error -> error.toHttp() }
    }

//    /**Get Me(logged in)*/
//    @GetMapping(Uris.Users.HOME)
//    fun getMyself(
//        authUser: AuthenticatedUser
//    ): ResponseEntity<*> = ResponseEntity.status(HttpStatus.OK).body(authUser.user)

    @GetMapping(Uris.Users.HOME)
    fun sessionCheck(
        authUser: AuthenticatedUser
    ): ResponseEntity<*> {
        val user = authUser.user
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(UserHomeOutputModel(user.id, user.username))
    }

    /**Get all Users*/
    @GetMapping(Uris.Users.ALL)
    fun getAllUsers(
    ): ResponseEntity<*> =
        ResponseEntity
            .status(HttpStatus.OK)
            .body(userService.getAllUsers())
}
