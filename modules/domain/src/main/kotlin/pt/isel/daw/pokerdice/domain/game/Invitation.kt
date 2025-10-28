package pt.isel.daw.pokerdice.domain.game

data class Invitation(
    val id: Int,
    val code: String,
    val createdBy: Int,
    val createdAt: Long,
    val expiresAt: Long,
    var usedBy: Int? = null,
    var usedAt: Long? = null,
    var isActive: Boolean = true,
)
