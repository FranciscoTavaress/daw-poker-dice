package pt.isel.daw.pokerdice.repository.memory

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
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


    private val clock: Clock = Clock.System
    private val idCounter: AtomicInteger = AtomicInteger(1)

    override fun storeInvitation(code: String, createdBy: Int, expiresAt: Instant) {
        val invitation = Invitation(
            id = idCounter.getAndIncrement(),
            code = code,
            createdBy = createdBy,
            usedBy = null,
            expiresAt = expiresAt.toEpochMilliseconds(),
            createdAt = clock.now().toEpochMilliseconds(),
            usedAt = null,
            isActive = true,
        )
        invitations.add(invitation)
    }

    override fun getValidInvitationByCode(code: String): Invitation? {
        val now = clock.now().toEpochMilliseconds()

        return invitations.find { invitation ->
            invitation.code == code &&
                    invitation.usedBy == null &&
                    invitation.expiresAt >= now
        }
    }

    override fun markInvitationAsUsed(code: String, usedBy: Int) {
        val invitationIndex = invitations.indexOfFirst { it.code == code }
        if (invitationIndex != -1) {
            val invitation = invitations[invitationIndex]
            invitations[invitationIndex] = invitation.copy(usedBy = usedBy)
        }
    }

}
