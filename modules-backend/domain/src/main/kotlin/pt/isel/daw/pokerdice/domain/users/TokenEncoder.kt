package pt.isel.daw.pokerdice.domain.users

interface TokenEncoder {
    fun createValidationInformation(token: String): TokenValidationInfo
}
