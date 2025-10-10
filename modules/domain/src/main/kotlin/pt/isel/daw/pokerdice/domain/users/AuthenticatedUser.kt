package pt.isel.daw.pokerdice.domain.users

class AuthenticatedUser(
    val user: User,
    val token: String,
)
