package pt.isel.daw.domain

import java.time.Instant


data class TokenExternalInfo(
    val tokenValue: String,
    val tokenExpiration: Instant,
)
