package pt.isel.daw.pokerdice.domain.users

data class User(
    val id: Int,
    val username: String,
    val passwordValidation: PasswordValidationInfo,
)
