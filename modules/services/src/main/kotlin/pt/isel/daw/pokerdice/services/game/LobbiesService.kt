package pt.isel.daw.pokerdice.services.game

import org.springframework.stereotype.Service
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.LobbyPlayersInfo
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.services.errors.LobbyError
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.UUID

typealias LobbyCreationResult = Either<LobbyError, UUID>
typealias LobbyJoinResult = Either<LobbyError, UUID>
typealias LobbyLeaveResult = Either<LobbyError, UUID>
typealias LobbyInfoResult = Either<LobbyError, LobbyPlayersInfo>

@Service
open class LobbiesService(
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

            val error =
                when {
                    playerRepo.isPlayerInAnyLobby(host.id) -> LobbyError.UserAlreadyInLobby
                    lobbyRepo.isLobbyNameTaken(name) -> LobbyError.LobbyNameAlreadyExists
                    expectedPlayers < 2 -> LobbyError.InvalidExpectedPlayers
                    rounds <= 0 -> LobbyError.InvalidRounds
                    ante <= 0 -> LobbyError.InvalidAnte
                    initialBalance <= 0 -> LobbyError.InvalidInitialBalance
                    initialBalance < ante -> LobbyError.InitialBalanceLessThanAnte
                    else -> null
                }

            error?.let { return@run failure(it) }

            // criar lobby
            val lobbyId =
                lobbyRepo.createLobby(
                    name,
                    description,
                    host,
                    expectedPlayers,
                    rounds,
                    initialBalance,
                    ante,
                )
            playerRepo.createPlayer(
                host.id,
                lobbyId,
                initialBalance,
            )
            return@run success(lobbyId)
        }
    }

    fun join(
        lobbyId: UUID,
        user: User,
    ): LobbyJoinResult {
        return transactionManager.run { ts ->
            val lobbyRepo = ts.lobbiesRepository
            val playerRepo = ts.playersRepository

            val lobby =
                lobbyRepo.findLobbyByUUID(lobbyId)
                    ?: return@run failure(LobbyError.LobbyNotFound)

            val numOfCurrentPlayers = playerRepo.countPlayersInLobby(lobbyId)

            val error =
                when {
                    playerRepo.isPlayerInAnyLobby(user.id) -> LobbyError.UserAlreadyInLobby
                    lobby.state !is Lobby.LobbyState.WaitingForPlayers -> LobbyError.LobbyIsNotWaiting
                    numOfCurrentPlayers >= lobby.matchSettings.maxPlayers -> LobbyError.LobbyIsFull
                    else -> null
                }

            error?.let { return@run failure(it) }

            val created =
                playerRepo.createPlayer(
                    user.id,
                    lobbyId,
                    lobby.matchSettings.initialBalance,
                )

            // Atualizar o estado do lobby para "full" se atingir o máximo de jogadores
            if (numOfCurrentPlayers + 1 == lobby.matchSettings.maxPlayers) {
                lobbyRepo.updateLobbyState(lobbyId, Lobby.LobbyState.Full)
            }

            return@run success(lobbyId)
        }
    }

    fun leaveLobby(
        lobbyId: UUID,
        user: User,
    ): LobbyLeaveResult {
        return transactionManager.run { ts ->
            val lobbyRepo = ts.lobbiesRepository
            val playerRepo = ts.playersRepository
            val matchRepo = ts.matchRepository

            val lobby =
                lobbyRepo.findLobbyByUUID(lobbyId)
                    ?: return@run failure(LobbyError.LobbyNotFound)

            if (!(playerRepo.isPlayerInThisLobby(user.id, lobbyId))) {
                return@run failure(LobbyError.UserIsNotInLobby)
            }

            val activeMatch = matchRepo.findActiveByLobby(lobbyId)
            if (activeMatch != null) {
                return@run failure(LobbyError.CannotLeaveDuringMatch)
            }
            playerRepo.leaveLobby(user.id, lobbyId)

            if (user.id == lobby.host.id) {
                lobbyRepo.updateLobbyState(lobbyId, Lobby.LobbyState.ClosedByHost(user.id))
                // TODO("Notificar os outros jogadores")
            } else if (lobby.state == Lobby.LobbyState.Full) {
                lobbyRepo.updateLobbyState(lobbyId, Lobby.LobbyState.WaitingForPlayers)
            }

            return@run success(lobbyId)
        }
    }

    fun getLobbyInfo(lobbyId: UUID): LobbyInfoResult =
        transactionManager.run { ts ->
            val lobbyRepo = ts.lobbiesRepository

            val lobbyInfo =
                lobbyRepo.getLobbyInfo(lobbyId)
                    ?: return@run failure(LobbyError.LobbyNotFound)

            success(lobbyInfo)
        }

    fun getAll(): List<Lobby> {
        return transactionManager.run { ts ->
            ts.lobbiesRepository.findAll()
        }
    }
}
