package pt.isel.daw.pokerdice.services.lobby

import jakarta.inject.Named
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.services.errors.LobbyCreationError
import pt.isel.daw.pokerdice.services.errors.LobbyJoinError
import pt.isel.daw.pokerdice.services.errors.LobbyLeaveError
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.*

typealias LobbyCreationResult = Either<LobbyCreationError, UUID>
typealias LobbyJoinResult = Either<LobbyJoinError, UUID>
typealias LobbyLeaveResult = Either<LobbyLeaveError, UUID>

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
            val playerRepo = ts.playersRepository

            val error = when {
                playerRepo.isPlayerInAnyLobby(host.id) -> LobbyCreationError.UserAlreadyInLobby
                lobbyRepo.isLobbyNameTaken(name) -> LobbyCreationError.LobbyNameAlreadyExists
                expectedPlayers < 2 -> LobbyCreationError.InvalidExpectedPlayers
                rounds <= 0 ->  LobbyCreationError.InvalidRounds
                ante <= 0 -> LobbyCreationError.InvalidAnte
                initialBalance <= 0 -> LobbyCreationError.InvalidInitialBalance
                initialBalance < ante -> LobbyCreationError.InitialBalanceLessThanAnte
                else -> null
            }

            error?.let { return@run failure(it)}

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

            return@run success(lobbyId)
        }
    }


    fun join(
        lobbyId: UUID,
        user: User
    ) : LobbyJoinResult {
        return transactionManager.run { ts ->
            val lobbyRepo = ts.lobbiesRepository
            val playerRepo = ts.playersRepository

            val lobby = lobbyRepo.findLobbyByUUID(lobbyId)
                ?: return@run failure(LobbyJoinError.LobbyNotFound)

            val numOfCurrentPlayers = playerRepo.countPlayerInLobby(lobbyId)

            val error = when {
                playerRepo.isPlayerInAnyLobby(user.id) -> LobbyJoinError.UserAlreadyInLobby
                lobby.state !is Lobby.LobbyState.WaitingForPlayers -> LobbyJoinError.LobbyIsNotWaiting
                numOfCurrentPlayers >= lobby.matchSettings.maxPlayers -> LobbyJoinError.LobbyIsFull
                else -> null
            }

            error?.let { return@run failure(it)}

            val created = playerRepo.createPlayer(
                user.id,
                lobbyId,
                lobby.matchSettings.initialBalance
            )

            // Atualizar o estado do lobby para "full" se atingir o máximo de jogadores
            if(numOfCurrentPlayers + 1 == lobby.matchSettings.maxPlayers){
                lobbyRepo.updateLobbyState(lobbyId, "full") //Lobby.LobbyState.Full
            }

            return@run success(created)
        }
    }


    fun leaveLobby(
        lobbyId: UUID,
        user: User
    ) : LobbyLeaveResult {
        return transactionManager.run { ts ->
            val lobbyRepo = ts.lobbiesRepository
            val playerRepo = ts.playersRepository

            val lobby = lobbyRepo.findLobbyByUUID(lobbyId)
                ?: return@run failure(LobbyLeaveError.LobbyNotFound)

            if(!(playerRepo.isPlayerInThisLobby(user.id, lobbyId))) {
                return@run failure(LobbyLeaveError.UserIsNotInLobby)
            }

            playerRepo.leaveLobby(user.id, lobbyId)

            if(user.id == lobby.host.id) {
                lobbyRepo.updateLobbyState(lobbyId, "closed")
                // notificar os outros jogadores ( fazer depois )
            } else if (lobby.state == Lobby.LobbyState.Full) {
                lobbyRepo.updateLobbyState(lobbyId, "waiting")
            }

            return@run success(lobbyId)
        }
    }


    fun getAll() : List<Lobby> {
        return transactionManager.run { ts ->
            ts.lobbiesRepository.findAll()
        }
    }

}