package pt.isel.daw.pokerdice.repository.game

import kotlinx.datetime.Instant
import pt.isel.daw.pokerdice.domain.game.Invitation

interface InvitationRepository {
    fun storeInvitation(code: String, createdBy: Int, expiresAt: Instant)
    fun getValidInvitationByCode(code: String): Invitation?
    fun markInvitationAsUsed(code: String, usedBy: Int)
}