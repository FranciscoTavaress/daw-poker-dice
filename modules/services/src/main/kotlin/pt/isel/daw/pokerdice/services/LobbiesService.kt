package pt.isel.daw.pokerdice.services

import jakarta.inject.Named
import pt.isel.daw.pokerdice.domain.game.LobbiesDomain
import pt.isel.daw.pokerdice.domain.sketch.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.LobbiesRepository
import pt.isel.daw.pokerdice.repository.Transaction
import pt.isel.daw.pokerdice.repository.TransactionManager
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success

sealed class LobbyCreationError {
    data object LobbyAlreadyExists : LobbyCreationError()
    data object LobbyNameAlreadyExists : LobbyCreationError()
    data object InvalidLobbyAttributes : LobbyCreationError()
    data object InvalidLobbyDescription : LobbyCreationError()
    data object UserAlreadyInLobby : LobbyCreationError()
}
typealias LobbyCreationResult = Either<LobbyCreationError, Int>

sealed class LobbyJoinError {
    data object UserAlreadyInLobby : LobbyJoinError()
    data object LobbyIsFull : LobbyJoinError()
}
typealias LobbyJoinResult = Either<LobbyJoinError, Int>

sealed class LobbyError {
    data object LobbyNotFound : LobbyError()
}

@Named
class LobbiesService(
    private val transactionManager: TransactionManager,
) {

    fun createLobby(
        name: String,
        description: String,
        host: User,
        expectedPlayers: Int,
        rounds: Int,
        ante: Int,
    ): LobbyCreationResult {
        return transactionManager.run { ts ->
            val lobbyRepo = ts.lobbiesRepository
            when {
                lobbyRepo.isUserInLobby(host) -> failure(LobbyCreationError.UserAlreadyInLobby)
                lobbyRepo.checkIfNameExists(name) -> failure(LobbyCreationError.LobbyNameAlreadyExists)
            }
            success(lobbyRepo.createLobby(name, description, host, expectedPlayers, rounds, ante))
        }
    }


    fun getAll() : List<Lobby> {
        return transactionManager.run {
            it.lobbiesRepository.findAll()
        }
    }


    fun getLobby(lobbyId: Int) : Either<LobbyError, Lobby> {
        return transactionManager.run { ts ->
            val lobbyRepo = ts.lobbiesRepository
            lobbyRepo.findById(lobbyId)?.let { lobby -> success(lobby) } ?: failure(LobbyError.LobbyNotFound)
        }
    }


    fun join(
        lobbyId: Int,
        user: User
    ): LobbyJoinResult = transactionManager.run { ts ->
        val lobbyRepo = ts.lobbiesRepository
        when {
            lobbyRepo.isUserInLobby(user) -> failure(LobbyJoinError.UserAlreadyInLobby)
            lobbyRepo.isLobbyFull(lobbyId) -> failure(LobbyJoinError.LobbyIsFull)
            else -> success(lobbyRepo.join(lobbyId, user))
        }
    }

    private fun LobbiesRepository.isUserInLobby(user: User): Boolean =
        this.findAll().any { it.currentPlayers.contains(user) }

    private fun LobbiesRepository.isLobbyFull(lobbyId: Int): Boolean =
        this.findById(lobbyId)?.state == Lobby.LobbyState.Full

    private fun LobbiesRepository.checkIfNameExists(name: String) : Boolean =
        this.findByName(name) != null

}