package pt.isel.daw.pokerdice.http.mappers

import pt.isel.daw.pokerdice.services.errors.UserError

private val userErrorMap: Map<UserError, Problem> =
    mapOf(
        // Admin Creation
        UserError.UserAlreadyExists to Problem.userAlreadyExists,
        UserError.InsecurePassword to Problem.insecurePassword,

        // User Creation
        UserError.UserAlreadyExistsOnSignup to Problem.userAlreadyExists,
        UserError.InsecurePasswordOnSignup to Problem.insecurePassword,
        UserError.InvalidInvitationCode to Problem.invalidInvitationCode,
        UserError.InvitationCodeAlreadyUsed to Problem.invitationCodeAlreadyUsed,
        UserError.InvitationCodeExpired to Problem.invitationCodeExpired,

        // Auth / Token
        UserError.UserOrPasswordAreInvalid to Problem.userOrPasswordAreInvalid,

        // Logout
        UserError.TokenNotFound to Problem.tokenNotFound,

        // Query
        UserError.UserNotFound to Problem.userNotFound,
    )

/**
 * Converte um UserError num par (status, Problem)
 */
fun UserError.toHttp(): Pair<Int, Problem> =
    this.status to (userErrorMap[this] ?: Problem.internalServerError)