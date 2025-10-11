package pt.isel.daw.pokerdice.domain.game

import org.springframework.stereotype.Component
import pt.isel.daw.pokerdice.domain.game.lobby.LobbiesDomainConfig

@Component
class LobbiesDomain(
    private val config: LobbiesDomainConfig,
) {
   fun checkDomainRules(): Boolean {

   }
}