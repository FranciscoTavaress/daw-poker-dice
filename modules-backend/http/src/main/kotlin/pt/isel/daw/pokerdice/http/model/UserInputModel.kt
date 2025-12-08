package pt.isel.daw.pokerdice.http.model

data class UserInputModel(
    val username: String,
    val password: String,
    val invitationCode: String? = null,
)