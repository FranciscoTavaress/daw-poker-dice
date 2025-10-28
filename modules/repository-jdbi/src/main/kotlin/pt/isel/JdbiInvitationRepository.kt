package pt.isel

import kotlinx.datetime.Instant
import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.Jdbi
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Invitation
import pt.isel.daw.pokerdice.repository.game.InvitationRepository

@Repository
class JdbiInvitationRepository(
    private val handle: Handle
) : InvitationRepository {
    override fun storeInvitation(code: String, createdBy: Int, expiresAt: Instant) {
        TODO("Not yet implemented")
    }

    override fun getValidInvitationByCode(code: String): Invitation? {
        TODO("Not yet implemented")
    }

    override fun markInvitationAsUsed(code: String, usedBy: Int) {
        TODO("Not yet implemented")
    }

}
