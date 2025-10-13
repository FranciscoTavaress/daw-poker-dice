package pt.isel.daw.pokerdice.services

import jakarta.inject.Named
import pt.isel.daw.pokerdice.domain.annotations.SimpleName
import pt.isel.daw.pokerdice.domain.sketch.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import pt.isel.daw.pokerdice.repository.game.PlayerRepository
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.*
import kotlin.run

sealed class LobbyCreationError {
    data object LobbyAlreadyExists : LobbyCreationError()
    data object LobbyNameAlreadyExists : LobbyCreationError()
    data object InvalidLobbyAttributes : LobbyCreationError()
    data object InvalidLobbyDescription : LobbyCreationError()
    data object UserAlreadyInLobby : LobbyCreationError()
    data object InvalidExpectedPlayers : LobbyCreationError()
    data object InvalidRounds : LobbyCreationError()
    data object InvalidAnte : LobbyCreationError()
    data object InvalidInitialBalance : LobbyCreationError()
    data object InitialBalanceLessThanAnte : LobbyCreationError()
}
typealias LobbyCreationResult = Either<LobbyCreationError, UUID>

sealed class LobbyJoinError {
    data object UserAlreadyInLobby : LobbyJoinError()
    data object LobbyIsFull : LobbyJoinError()
}
typealias LobbyJoinResult = Either<LobbyJoinError, UUID>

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
        initialBalance: Int,
        ante: Int,
    ): LobbyCreationResult {
        return transactionManager.run { ts ->
            val lobbyRepo = ts.lobbiesRepository
            val playerRepo = ts.playerRepository

            when {
                playerRepo.isUserInAnyLobby(host.id) -> failure(LobbyCreationError.UserAlreadyInLobby)
                //lobbyRepo.checkIfNameExists(name) -> failure(LobbyCreationError.LobbyNameAlreadyExists)
                expectedPlayers < 2 -> failure(LobbyCreationError.InvalidExpectedPlayers)
                rounds <= 0 -> failure(LobbyCreationError.InvalidRounds)
                ante <= 0 -> failure(LobbyCreationError.InvalidAnte)
                initialBalance <= 0 -> failure(LobbyCreationError.InvalidInitialBalance)
                initialBalance < ante -> failure(LobbyCreationError.InitialBalanceLessThanAnte)
            }

            // criar lobby
            val lobbyId = lobbyRepo.createLobby(
                name,
                description,
                host,
                expectedPlayers,
                rounds,
                initialBalance,
                ante
            )

            // criar player
            val playerId = playerRepo.createPlayer(
                host.id,
                lobbyId,
                initialBalance
            )

            success(lobbyId)
        }
    }

//    fun join(
//        lobbyId: UUID,
//        user: User
//    ): LobbyJoinResult = transactionManager.run { ts ->
//        val lobbyRepo = ts.lobbiesRepository
//        val playerRepo = ts.playerRepository
//        when {
//            playerRepo.isUserInAnyLobby(user.id) -> failure(LobbyJoinError.UserAlreadyInLobby)
//            lobbyRepo.isLobbyFull(lobbyId) -> failure(LobbyJoinError.LobbyIsFull)
//            else -> success(lobbyRepo.join(lobbyId, user))
//        }
//    }

    fun join(
        lobbyId: UUID,
        user: User
    ): LobbyJoinResult {
        TODO()
    }

    fun getAll() : List<Lobby> {
        return transactionManager.run {
            it.lobbiesRepository.findAll()
        }
    }

    fun getLobby(id: Int) {
        TODO()
    }

    private fun LobbiesRepository.checkIfNameExists(name: String) : Boolean =
        this.findByName(name) != null
}