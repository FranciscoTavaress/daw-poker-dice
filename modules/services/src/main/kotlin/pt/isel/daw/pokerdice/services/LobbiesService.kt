package pt.isel.daw.pokerdice.services

import jakarta.inject.Named
import pt.isel.daw.pokerdice.domain.game.LobbiesDomain
import pt.isel.daw.pokerdice.domain.sketch.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.TransactionManager
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.success

sealed class LobbyCreationError {
    data object LobbyAlreadyExists : LobbyCreationError()
    data object InvalidLobbyAttributes : LobbyCreationError()
    data object InvalidLobbyDescription : LobbyCreationError()
}

typealias LobbyCreationResult = Either<LobbyCreationError, Int>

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
        return transactionManager.run {
            val lobbiesRepository = it.lobbiesRepository
            success(lobbiesRepository.createLobby(name, description, host, expectedPlayers, rounds, ante))
        }
    }

    fun getAll() : List<Lobby> {
        return transactionManager.run {
            it.lobbiesRepository.findAll()
        }
    }







//    private fun isUserInLobby(user: User): Boolean {
//        return transactionManager.run {
//            val lobbiesRepository = it.lobbiesRepository
//            val lobbies = lobbiesRepository.findAll()
//            lobbies.find { çit.currentPlayers.contains(user) } ?: false
//            true
//        }
//    }
//
//    private fun isLobbyNotWaiting(lobbyId: Int): Boolean {
//        val lobbies = repoLobby.findById(lobbyId) ?: return false
//        return lobbies.state != LobbyState.WaitingForPlayers
//    }
//
//    private fun isLobbyFull(lobbyId: Int): Boolean {
//        val lobbies = repoLobby.findById(lobbyId) ?: return false
//        return lobbies.state == LobbyState.FullLobby
//    }
//
//    private fun checkIfNameExists(name: String) = repoLobby.findByName(name) != null
//


}