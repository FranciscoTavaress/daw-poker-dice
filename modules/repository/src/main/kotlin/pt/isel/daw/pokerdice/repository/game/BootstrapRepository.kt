package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.Bootstrap

interface BootstrapRepository {
    fun getBootstrap(): Bootstrap

    fun setBootstrapped()

    fun clear()
}
