package pt.isel.daw.pokerdice.services.errors

sealed class UserError(
    val code: String,
    val category: Category,
    val status: Int
) {

    enum class Category { ADMIN_CREATION, USER_CREATION, AUTH, LOGOUT, QUERY, INVITE }

    /** ------------------------------ CREATE ADMIN ---------------------------------- **/
    data object UserAlreadyExists : UserError("USER_ALREADY_EXISTS", Category.ADMIN_CREATION, 409)
    data object InsecurePassword : UserError("INSECURE_PASSWORD", Category.ADMIN_CREATION, 400)

    /** ------------------------------ CREATE USER ----------------------------------- **/
    data object UserAlreadyExistsOnSignup : UserError("USER_ALREADY_EXISTS", Category.USER_CREATION, 409)
    data object InsecurePasswordOnSignup : UserError("INSECURE_PASSWORD", Category.USER_CREATION, 400)
    data object InvalidInvitationCode : UserError("INVALID_INVITATION_CODE", Category.USER_CREATION, 400)
    data object InvitationCodeAlreadyUsed : UserError("INVITATION_CODE_ALREADY_USED", Category.USER_CREATION, 409)
    data object InvitationCodeExpired : UserError("INVITATION_CODE_EXPIRED", Category.USER_CREATION, 410)

    /** ------------------------------ AUTH / TOKEN ---------------------------------- **/
    data object UserOrPasswordAreInvalid : UserError("USER_OR_PASSWORD_INVALID", Category.AUTH, 401)

    /** ------------------------------ LOGOUT ---------------------------------------- **/
    data object TokenNotFound : UserError("TOKEN_NOT_FOUND", Category.LOGOUT, 404)

    /** ------------------------------ QUERY ----------------------------------------- **/
    data object UserNotFound : UserError("USER_NOT_FOUND", Category.QUERY, 404)

    /** ------------------------------ INVITE  ------------------------ **/

    // por fazer

}