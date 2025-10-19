package pt.isel.daw.pokerdice.services

import org.springframework.stereotype.Service
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.services.verification.errors.LobbyError
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.*

typealias LobbyCreationResult = Either<LobbyError, UUID>
typealias LobbyJoinResult = Either<LobbyError, UUID>
typealias LobbyLeaveResult = Either<LobbyError, UUID>

@Service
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
                playerRepo.isPlayerInAnyLobby(host.id) -> LobbyError.UserAlreadyInLobby
                lobbyRepo.isLobbyNameTaken(name) -> LobbyError.LobbyNameAlreadyExists
                expectedPlayers < 2 -> LobbyError.InvalidExpectedPlayers
                rounds <= 0 ->  LobbyError.InvalidRounds
                ante <= 0 -> LobbyError.InvalidAnte
                initialBalance <= 0 -> LobbyError.InvalidInitialBalance
                initialBalance < ante -> LobbyError.InitialBalanceLessThanAnte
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
                ?: return@run failure(LobbyError.LobbyNotFound)

            val numOfCurrentPlayers = playerRepo.countPlayerInLobby(lobbyId)

            val error = when {
                playerRepo.isPlayerInAnyLobby(user.id) -> LobbyError.UserAlreadyInLobby
                lobby.state !is Lobby.LobbyState.WaitingForPlayers -> LobbyError.LobbyIsNotWaiting
                numOfCurrentPlayers >= lobby.matchSettings.maxPlayers -> LobbyError.LobbyIsFull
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
                ?: return@run failure(LobbyError.LobbyNotFound)

            if(!(playerRepo.isPlayerInThisLobby(user.id, lobbyId))) {
                return@run failure(LobbyError.UserIsNotInLobby)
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