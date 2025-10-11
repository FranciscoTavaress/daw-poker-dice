package pt.isel.daw.pokerdice.http.model.user

data class UserCreateTokenInputModel(
    val username: String,
    val password: String,
)
