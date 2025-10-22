package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Invitation
import pt.isel.daw.pokerdice.repository.game.InvitationRepository
import java.util.concurrent.atomic.AtomicInteger

@Repository
@Profile("in-memory")
open class MemInvitationRepository(
    private val invitations: MutableList<Invitation>,
) : InvitationRepository {
    private val idCounter = AtomicInteger(1)

    override fun create(invitation: Invitation): String? {
        val code = "INV${idCounter.getAndIncrement().toString().padStart(6, '0')}"
        val newInvitation = invitation.copy(code = code)
        val i = invitations.find { it.code == newInvitation.code } ?: return null
        return i.code
    }

    override fun findByCode(code: String): Invitation? {
        return invitations.find { it.code == code }
    }

    override fun markAsUsed(
        code: String,
        usedBy: Int,
        time: Long,
    ) {
        val i = findByCode(code) ?: return
        i.usedBy = usedBy
        i.usedAt = time
        i.isActive = false
    }

    override fun clear() {
        invitations.clear()
        idCounter.set(1)
    }
}
