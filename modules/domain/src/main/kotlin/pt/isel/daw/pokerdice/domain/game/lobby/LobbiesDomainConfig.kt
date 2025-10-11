package pt.isel.daw.pokerdice.domain.game.lobby

import pt.isel.daw.pokerdice.domain.annotations.SimpleDescription
import pt.isel.daw.pokerdice.domain.annotations.SimpleName
import pt.isel.daw.pokerdice.domain.annotations.SimpleNumber
import pt.isel.daw.pokerdice.domain.annotations.validateAnnotations


data class LobbiesDomainConfig(
    @SimpleName val name: String,
    @SimpleDescription val description: String,
    @SimpleNumber(2) val expectedPlayers: Int,
    @SimpleNumber val rounds: Int,
    @SimpleNumber val ante: Int,
) {
    init {
        validateAnnotations(this)
    }
}
