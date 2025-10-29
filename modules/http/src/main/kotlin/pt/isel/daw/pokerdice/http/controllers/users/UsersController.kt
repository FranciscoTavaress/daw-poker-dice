package pt.isel.daw.pokerdice.http.controllers.users

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.Uris
import pt.isel.daw.pokerdice.http.mappers.Problem
import pt.isel.daw.pokerdice.http.model.AuthInvitation
import pt.isel.daw.pokerdice.http.model.UserInputModel
import pt.isel.daw.pokerdice.services.game.*


@RestController
class UsersController(
    private val userService: UserService,
    private val usersSse: UsersSse,
) {

    /**Create Administrator*/
    @PostMapping(Uris.Users.CREATE_ADMIN)
    fun createAdminUserAccount(
        @RequestBody body: UserInputModel
    ): ResponseEntity<*>  =
        userService
            .createAdministrator(body.username, body.password)
            .fold(
                onSuccess = {
                    ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(it)
                },
                onFailure = { error ->
                    when (error) {
                        is CreateAdminError.UserAlreadyExists ->
                            Problem
                                .response(HttpStatus.BAD_REQUEST.value(), Problem.userAlreadyExists)

                        is CreateAdminError.InsecurePassword ->
                            Problem
                                .response(HttpStatus.CONFLICT.value(), Problem.insecurePassword)
                    }
                }
            )



    /**Create User*/
    @PostMapping(Uris.Users.CREATE_USER)
    fun createUserAccount(
        @RequestBody body: UserInputModel,
        authInvitation: AuthInvitation
    ): ResponseEntity<*> =
        userService
            .createUser(body.username, body.password, authInvitation.token)
            .fold(
                onSuccess = { userId ->
                    usersSse.broadcast(
                        "user-created",
                        mapOf("id" to userId, "username" to body.username)
                    )
                    ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(userId)
                },
                onFailure = { error ->
                    when (error) {
                        is CreateUserError.UserAlreadyExists ->
                            Problem.response(HttpStatus.BAD_REQUEST.value(), Problem.userAlreadyExists)

                        is CreateUserError.InsecurePassword ->
                            Problem.response(HttpStatus.CONFLICT.value(), Problem.insecurePassword)

                        is CreateUserError.InvalidInvitationCode ->
                            Problem.response(HttpStatus.BAD_REQUEST.value(), Problem.invalidInvitationCode)

                        is CreateUserError.InvitationCodeAlreadyUsed ->
                            Problem.response(HttpStatus.CONFLICT.value(), Problem.invitationCodeAlreadyUsed)

                        is CreateUserError.InvitationCodeExpired ->
                            Problem.response(HttpStatus.GONE.value(), Problem.invitationCodeExpired)
                    }
                }
            )


    /**Create Token**/
    @PostMapping(Uris.Users.TOKEN)
    fun token(
        @RequestBody body: UserInputModel
    ): ResponseEntity<*> =
        userService
            .createToken(body.username, body.password)
            .fold(
                onSuccess = { tokenInfo ->
                    ResponseEntity
                        .status(HttpStatus.OK)
                        .body(tokenInfo)
                },
                onFailure = { error ->
                    when (error) {
                        is TokenError.UserOrPasswordAreInvalid ->
                            Problem.response(HttpStatus.UNAUTHORIZED.value(), Problem.invalidCredentials)
                    }
                }
            )


    /**Create Logout*/
    @PostMapping(Uris.Users.LOGOUT)
    fun logout(
        authUser: AuthenticatedUser
    ): ResponseEntity<*> =
        userService
            .logout(authUser.user)
            .fold(
                onSuccess = {
                    ResponseEntity
                        .status(HttpStatus.NO_CONTENT)
                        .build<Any>()
                },
                onFailure = { error ->
                    when (error) {
                        is LogoutError.TokenNotFound ->
                            Problem.response(HttpStatus.NOT_FOUND.value(), Problem.tokenNotFound)
                    }
                }
            )

    /**Create Invite*/
    @PostMapping(Uris.Users.INVITATION)
    fun createInvitation(
        authUser: AuthenticatedUser
    ): ResponseEntity<*> =
        userService
            .newInvite(authUser.user)
            .fold(
                onSuccess = { invitationCode ->
                    ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(invitationCode)
                },
                onFailure = { error ->
                    ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .build<Any>()
                }
            )


    /**Get Specific User*/
    @GetMapping(Uris.Users.GET_BY_ID)
    fun getUserById(
        @PathVariable userId: Int
    ): ResponseEntity<*> =
        userService
            .getUserById(userId)
            .fold(
                onSuccess = { user ->
                    ResponseEntity
                        .status(HttpStatus.OK)
                        .body(user)
                },
                onFailure = { error ->
                    when (error) {
                        is GetUserError.UserNotFound ->
                            Problem.response(HttpStatus.NOT_FOUND.value(), Problem.userNotFound)
                    }
                }
            )

    /**Get Me(logged in)*/
    @GetMapping(Uris.Users.HOME)
    fun getMyself(
        authUser: AuthenticatedUser
    ): ResponseEntity<*> =
        userService
            .getUserById(authUser.user.id)
            .fold(
                onSuccess = { user ->
                    ResponseEntity
                        .status(HttpStatus.OK)
                        .body(user)
                },
                onFailure = { error ->
                    when (error) {
                        is GetUserError.UserNotFound ->
                            Problem.response(HttpStatus.NOT_FOUND.value(), Problem.userNotFound)
                    }
                }
            )

    /**Get all Users*/
    @GetMapping(Uris.Users.ALL)
    fun getAllUsers(
    ): ResponseEntity<*> =
        ResponseEntity
            .status(HttpStatus.OK)
            .body(userService.getAllUsers())
}
