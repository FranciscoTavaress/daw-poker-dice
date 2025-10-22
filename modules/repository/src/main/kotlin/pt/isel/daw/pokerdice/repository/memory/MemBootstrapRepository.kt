package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.Bootstrap
import pt.isel.daw.pokerdice.repository.game.BootstrapRepository

@Repository
@Profile("in-memory")
open class MemBootstrapRepository(
    private val bootstrap: MutableList<Bootstrap>,
) : BootstrapRepository {
    init {
        // Initialize with default bootstrap state if empty
        if (bootstrap.isEmpty()) {
            bootstrap.add(Bootstrap(isBootstrapped = false))
        }
    }

    override fun getBootstrap(): Bootstrap {
        return bootstrap.firstOrNull() ?: Bootstrap(isBootstrapped = false)
    }

    override fun setBootstrapped() {
        if (bootstrap.isEmpty()) {
            bootstrap.add(Bootstrap(isBootstrapped = true))
        } else {
            bootstrap[0] = Bootstrap(isBootstrapped = true)
        }
    }

    override fun clear() {
        bootstrap.clear()
        // Reinitialize with default state
        bootstrap.add(Bootstrap(isBootstrapped = false))
    }
}
