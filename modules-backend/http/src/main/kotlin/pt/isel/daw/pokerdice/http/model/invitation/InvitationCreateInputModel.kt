package pt.isel.daw.pokerdice.http.model.invitation

data class InvitationCreateInputModel(
    val expiresInHours: Int = 24,
)

fun main() {
    val x = InvitationCreateInputModel()
    println(x.expiresInHours)
}
