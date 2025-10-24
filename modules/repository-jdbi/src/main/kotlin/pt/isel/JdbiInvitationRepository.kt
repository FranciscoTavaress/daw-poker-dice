package pt.isel

import org.jdbi.v3.core.Jdbi
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Invitation
import pt.isel.daw.pokerdice.repository.game.InvitationRepository

@Repository
class JdbiInvitationRepository(
    private val jdbi: Jdbi,
) : InvitationRepository {
    override fun create(invitation: Invitation): String? {
        return jdbi.withHandle<String?, Exception> { handle ->
            handle.createUpdate(
                """
                INSERT INTO dbo.Invitations (code, created_by, created_at, expires_at, is_active)
                VALUES (:code, :createdBy, :createdAt, :expiresAt, :isActive)
                """,
            )
                .bind("code", invitation.code)
                .bind("createdBy", invitation.createdBy)
                .bind("createdAt", invitation.createdAt)
                .bind("expiresAt", invitation.expiresAt)
                .bind("isActive", invitation.isActive)
                .executeAndReturnGeneratedKeys("code")
                .mapTo(String::class.java)
                .one()
        }
    }

    override fun findByCode(code: String): Invitation? {
        return jdbi.withHandle<Invitation?, Exception> { handle ->
            handle.createQuery(
                """
                SELECT code, created_by, created_at, expires_at, used_by, used_at, is_active
                FROM dbo.Invitations 
                WHERE code = :code
                """,
            )
                .bind("code", code)
                .mapTo(Invitation::class.java)
                .findOne()
                .orElse(null)
        }
    }

    override fun markAsUsed(
        code: String,
        usedBy: Int,
        time: Long,
    ) {
        jdbi.useTransaction<Exception> { handle ->
            handle.createUpdate(
                """
                UPDATE dbo.Invitations 
                SET used_by = :usedBy, used_at = :usedAt, is_active = false
                WHERE code = :code
                """,
            )
                .bind("usedBy", usedBy)
                .bind("usedAt", time)
                .bind("code", code)
                .execute()
        }
    }

    override fun clear() {
        jdbi.useHandle<Exception> { handle ->
            handle.createUpdate("DELETE FROM dbo.Invitations")
                .execute()
        }
    }
}
