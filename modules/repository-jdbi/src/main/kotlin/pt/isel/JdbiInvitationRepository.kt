package pt.isel

import kotlinx.datetime.Instant
import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.mapTo
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Invitation
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.repository.game.InvitationRepository

@Repository
class JdbiInvitationRepository(
    private val handle: Handle
) : InvitationRepository {

    override fun storeInvitation(code: String, createdBy: Int, expiresAt: Instant) {
        handle.createUpdate(
            """
            INSERT INTO dbo.Invitations (code, created_by, expires_at)
            VALUES (:code, :createdBy, :expiresAt)
            """.trimIndent()
        )
            .bind("code", code)
            .bind("createdBy", createdBy)
            .bind("expiresAt", expiresAt.toEpochMilliseconds())
            .execute()
    }

    // devolve null se não existir ou ja estiver usado/expirado
    override fun getValidInvitationByCode(code: String): Invitation? {
        val now = System.currentTimeMillis()
        return handle.createQuery(
        """
            SELECT code,
                   created_by,
                   created_at,
                   expires_at,
                   used_by,
                   used_at,
                   is_active
            FROM dbo.Invitations
            WHERE code = :code
              AND (used_by IS NULL)
              AND (expires_at >= :now)
              AND is_active = TRUE
            """.trimIndent()
        )
            .bind("code", code)
            .bind("now", now)
            .mapTo<Invitation>()
            .singleOrNull()
    }


    override fun markInvitationAsUsed(code: String, usedBy: Int) {
        handle.createUpdate(
            """
            UPDATE dbo.Invitations
            SET used_by = :usedBy,
                used_at = :now,
                is_active = FALSE
            WHERE code = :code
              AND used_by IS NULL
              AND is_active = TRUE
              AND expires_at >= :now
            """.trimIndent()
        )
            .bind("code", code)
            .bind("usedBy", usedBy)
            .bind("now", System.currentTimeMillis())
            .execute()
    }

}
