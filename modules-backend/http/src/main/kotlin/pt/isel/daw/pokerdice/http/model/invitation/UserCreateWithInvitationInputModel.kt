package pt.isel.daw.pokerdice.http.model.invitation

data class UserCreateWithInvitationInputModel(
    val username: String,
    val password: String,
    val invitationCode: String,
)
