package pt.isel.daw.domain

import pt.isel.daw.domain.User

class AuthenticatedUser(
    val user: User,
    val token: String,
)
