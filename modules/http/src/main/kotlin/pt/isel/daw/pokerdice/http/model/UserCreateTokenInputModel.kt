package pt.isel.daw.pokerdice.http.model

data class UserCreateTokenInputModel(
    val username: String,
    val password: String,
)
