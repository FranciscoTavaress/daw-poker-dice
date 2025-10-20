package pt.isel.daw.pokerdice.http.model.invitation

data class InvitationCreateInputModel(
    val expiresInHours: Int = 24 // default 24 hours
)