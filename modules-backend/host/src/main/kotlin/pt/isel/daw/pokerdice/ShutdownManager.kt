package pt.isel.daw.pokerdice

import jakarta.annotation.PreDestroy
import org.springframework.stereotype.Component
import pt.isel.daw.pokerdice.services.NeedsShutdowm

@Component
class ShutdownManager(
    private val needShutdown: List<NeedsShutdowm>,
) {
    @PreDestroy
    private fun preDestroy() {
        needShutdown.forEach {
            it.shutdown()
        }
    }
}
