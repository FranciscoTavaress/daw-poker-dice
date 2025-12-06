package pt.isel.daw.pokerdice.http.model.invitation

data class InvitationCreateOutputModel(
    val code: String,
    val invitationLink: String,
    val expiresAt: Long,
)
