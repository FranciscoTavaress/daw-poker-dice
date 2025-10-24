package pt.isel

import org.jdbi.v3.core.Jdbi
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Bootstrap
import pt.isel.daw.pokerdice.repository.game.BootstrapRepository

@Repository
class JdbiBootsStrapRepository(private val jdbi: Jdbi) : BootstrapRepository {
    override fun getBootstrap(): Bootstrap {
        return jdbi.withHandle<Bootstrap, Exception> { handle ->
            // Try to get existing bootstrap record
            val result =
                handle.createQuery("SELECT is_bootstrapped FROM dbo.Bootstrap WHERE id = 1")
                    .mapTo(Boolean::class.java)
                    .findOne()

            if (result.isPresent) {
                Bootstrap(isBootstrapped = result.get())
            } else {
                // If no record exists, create one with default value
                handle.createUpdate("INSERT INTO dbo.Bootstrap (id, is_bootstrapped) VALUES (1, false)")
                    .execute()
                Bootstrap(isBootstrapped = false)
            }
        }
    }

    override fun setBootstrapped() {
        jdbi.useHandle<Exception> { handle ->
            // Update or insert the bootstrap record
            val updated =
                handle.createUpdate("UPDATE dbo.Bootstrap SET is_bootstrapped = true WHERE id = 1")
                    .execute()

            // If no record was updated, insert a new one
            if (updated == 0) {
                handle.createUpdate("INSERT INTO dbo.Bootstrap (id, is_bootstrapped) VALUES (1, true)")
                    .execute()
            }
        }
    }

    override fun clear() {
        jdbi.useHandle<Exception> { handle ->
            handle.createUpdate("DELETE FROM dbo.Bootstrap")
                .execute()
        }
    }
}
