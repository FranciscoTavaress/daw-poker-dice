package pt.isel.daw.pokerdice.services

import jakarta.inject.Named
import pt.isel.daw.pokerdice.domain.game.LobbiesDomain
import pt.isel.daw.pokerdice.repository.TransactionManager
import pt.isel.daw.pokerdice.utils.Either

sealed class LobbyCreationError {
    data object LobbyAlreadyExists : LobbyCreationError()
    data object InvalidLobbyAtributes : LobbyCreationError()
    data object InvalidLobbyDescription : LobbyCreationError()
}
typealias LobbyCreationResult = Either<LobbyCreationError, Int>

@Named
class LobbiesService(
    private val transactionManager: TransactionManager,
    private val lobbiesDomain: LobbiesDomain,
) {

    fun createUser(
        name: String,
        description: String,
        expectedPlayers: Int,
        rounds: Int,
        ante: Int,
    ): LobbyCreationResult {

    }
}