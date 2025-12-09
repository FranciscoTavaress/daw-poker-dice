package pt.isel.daw.pokerdice.services.game

import org.springframework.stereotype.Service
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.LobbyPlayersInfo
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.services.errors.LobbyError
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.UUID

typealias LobbyCreationResult = Either<LobbyError, UUID>
typealias LobbyJoinResult = Either<LobbyError, UUID>
typealias LobbyLeaveResult = Either<LobbyError, Pair<UUID, Boolean>>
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
        return transactionManager.run {
            val error =
                when {
                    playersRepository.isPlayerInAnyLobby(host.id) -> LobbyError.UserAlreadyInLobby
                    lobbiesRepository.isLobbyNameTaken(name) -> LobbyError.LobbyNameAlreadyExists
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
                lobbiesRepository.createLobby(
                    name,
                    description,
                    host,
                    expectedPlayers,
                    rounds,
                    initialBalance,
                    ante,
                )
            playersRepository.createPlayer(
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
        return transactionManager.run {

            val lobby =
                lobbiesRepository.findLobbyByUUID(lobbyId)
                    ?: return@run failure(LobbyError.LobbyNotFound)

            val numOfCurrentPlayers = playersRepository.countPlayersInLobby(lobbyId)

            val error =
                when {
                    playersRepository.isPlayerInAnyLobby(user.id) -> LobbyError.UserAlreadyInLobby
                    lobby.state !is Lobby.LobbyState.WaitingForPlayers -> LobbyError.LobbyIsNotWaiting
                    numOfCurrentPlayers >= lobby.matchSettings.maxPlayers -> LobbyError.LobbyIsFull
                    else -> null
                }

            error?.let { return@run failure(it) }

            val created =
                playersRepository.createPlayer(
                    user.id,
                    lobbyId,
                    lobby.matchSettings.initialBalance,
                )

            // Atualizar o estado do lobby para "full" se atingir o mÃ¡ximo de jogadores
            if (numOfCurrentPlayers + 1 == lobby.matchSettings.maxPlayers) {
                lobbiesRepository.updateLobbyState(lobbyId, Lobby.LobbyState.Full)
            }

            return@run success(lobbyId)
        }
    }

    fun leaveLobby(
        lobbyId: UUID,
        user: User,
    ): LobbyLeaveResult {
        return transactionManager.run {

            val lobby =
                lobbiesRepository.findLobbyByUUID(lobbyId)
                    ?: return@run failure(LobbyError.LobbyNotFound)

            if (!(playersRepository.isPlayerInThisLobby(user.id, lobbyId))) {
                return@run failure(LobbyError.UserIsNotInLobby)
            }

            val activeMatch = matchRepository.findActiveByLobby(lobbyId)
            if (activeMatch != null) {
                return@run failure(LobbyError.CannotLeaveDuringMatch)
            }

            playersRepository.leaveLobby(user.id, lobbyId)
            var isActive = true
            if (user.id == lobby.host.id) {
                isActive = false
                lobbiesRepository.updateLobbyState(lobbyId, Lobby.LobbyState.ClosedByHost(user.id))
                playersRepository.updateAllPlayersState(
                    lobbyId,
                    Player.PlayerState.PlayerOffline,
                    Player.GameState.NotInGame
                )
            } else if (lobby.state == Lobby.LobbyState.Full) {
                lobbiesRepository.updateLobbyState(lobbyId, Lobby.LobbyState.WaitingForPlayers)
            }

            return@run success(Pair(lobbyId,isActive))
        }
    }

    fun getLobbyPlayersName(id: UUID): List<String>?{
        return transactionManager.run {
            playersRepository.getLobbyPlayersName(id)
        }
    }

    fun getLobbyInfo(lobbyId: UUID): LobbyInfoResult = transactionManager.run {
        val lobbyInfo =
            lobbiesRepository.getLobbyInfo(lobbyId)
                ?: return@run failure(LobbyError.LobbyNotFound)

        success(lobbyInfo)
    }

    fun getLobby(lid: UUID): Lobby? = transactionManager.run {
        lobbiesRepository.findLobbyByUUID(lid)
    }

    fun getAll(): List<Lobby> = transactionManager.run {
        lobbiesRepository.findAll()
    }

    fun checkState(authUser: AuthenticatedUser): Pair<String, String>? =
        transactionManager.run {
            return@run playersRepository.getNonOfflineState(authUser.user.id)
        }

}