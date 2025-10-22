package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.Invitation

interface InvitationRepository {
    fun create(invitation: Invitation): String?

    fun findByCode(code: String): Invitation?

    fun markAsUsed(
        code: String,
        usedBy: Int,
        time: Long,
    )

    fun clear()
}
