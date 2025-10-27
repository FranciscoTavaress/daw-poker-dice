package pt.isel.daw.pokerdice.services.game

import org.springframework.stereotype.Service
import pt.isel.daw.pokerdice.domain.game.Invitation
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.time.Instant
import java.util.UUID

sealed class InvitationError {
    data object InvitationNotFound : InvitationError()

    data object InvitationUsed : InvitationError()

    data object InvitationExpired : InvitationError()

    data object CouldNotBeCreated : InvitationError()
}
typealias CreateInvitationResult = Either<InvitationError, String>
typealias ValidateInvitationResult = Either<InvitationError, Invitation>
/*
@Service
open class InvitationService(
    private val transactionManager: TransactionManager,
) {
    fun createInvitation(
        createdBy: Int,
        expiresInHours: Int = 24,
    ): CreateInvitationResult {
        return transactionManager.run { ts ->
            val invitationRepo = ts.invitationRepository
            val code = generateInvitationCode()
            val now = Instant.now().toEpochMilli()
            val expiresAt = now + (expiresInHours * 60 * 60 * 1000)

            val invitation =
                Invitation(
                    code = code,
                    createdBy = createdBy,
                    createdAt = now,
                    expiresAt = expiresAt,
                )
            val created = invitationRepo.create(invitation) ?: return@run failure(InvitationError.CouldNotBeCreated)

            success(created)
        }
    }

    fun validateInvitation(code: String): ValidateInvitationResult {
        return transactionManager.run { ts ->
            val invitation =
                ts.invitationRepository.findByCode(code)
                    ?: return@run failure(InvitationError.InvitationNotFound)
            when {
                !invitation.isActive ->
                    return@run failure(InvitationError.InvitationUsed)

                invitation.usedBy != null ->
                    return@run failure(InvitationError.InvitationUsed)

                Instant.now().toEpochMilli() > invitation.expiresAt ->
                    return@run failure(InvitationError.InvitationExpired)

                else -> success(invitation)
            }
        }
    }

    fun useInvitation(
        code: String,
        usedBy: Int,
    ) {
        return transactionManager.run { ts ->
            ts.invitationRepository.markAsUsed(code, usedBy, Instant.now().toEpochMilli())
        }
    }

    fun isSystemBootstrapped(): Boolean {
        return transactionManager.run { ts ->
            ts.bootstrapRepository.getBootstrap().isBootstrapped
        }
    }

    fun bootstrapSystem() {
        return transactionManager.run { ts ->
            ts.bootstrapRepository.setBootstrapped()
        }
    }

    private fun generateInvitationCode(): String = UUID.randomUUID().toString().substring(0, 8).uppercase()
}*/
