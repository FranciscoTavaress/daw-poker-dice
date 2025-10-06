package pt.isel.service

import jakarta.inject.Named
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.lobby.LobbyState
import pt.isel.domain.user.User
import pt.isel.repo.RepositoryLobby
import pt.isel.repo.RepositoryUser


sealed class LobbyError {
    data object LobbyNameAlreadyUsed : LobbyError()
    data object UserAlreadyInLobby: LobbyError()
    data object LobbyIsNotWaiting: LobbyError()
    data object LobbyIsFull: LobbyError()
}

@Named
class LobbyService(
    private val repoLobby: RepositoryLobby
){
    fun createLobby(
        name: String,
        description: String,
        host: User,
        maxPlayers: Int,
        numRounds: Int
    ) : Either<LobbyError, Lobby> {
        return when {
            isUserInLobby(host) -> failure(LobbyError.UserAlreadyInLobby);
            checkIfNameExists(name) -> failure(LobbyError.UserAlreadyInLobby);
            else -> success(repoLobby.createLobby(name, description, host, maxPlayers, numRounds))
        }
    }

    fun joinLobby(lobbyId: Int, user: User): Either<LobbyError, Lobby> {
        return when {
            isUserInLobby(user) -> failure(LobbyError.UserAlreadyInLobby);
            isLobbyNotWaiting(lobbyId) -> failure(LobbyError.LobbyIsNotWaiting);
            isLobbyFull(lobbyId) -> failure(LobbyError.LobbyIsFull);
            else -> success(repoLobby.joinLobby(lobbyId,user))
        }
    }

    // nao trata dos erros, apenas experimentar se exit funciona
    fun exitLobby(lobbyId: Int,user: User): Either.Right<Unit> {
        return success(repoLobby.exitLobby(lobbyId, user))
    }


    fun getAll() : List<Lobby> {
        return repoLobby.findAll()
    }

    fun deleteAll()  {
        repoLobby.clear()
    }
    
    private fun isUserInLobby(user: User): Boolean {
        val lobbies = repoLobby.findAll()
        lobbies.forEach { if (it.currentPlayers.contains(user)) return true }
        return false
    }

    private fun isLobbyNotWaiting(lobbyId: Int): Boolean {
        val lobbies = repoLobby.findById(lobbyId) ?: return false
        return lobbies.state != LobbyState.WaitingForPlayers
    }

    private fun isLobbyFull(lobbyId: Int): Boolean {
        val lobbies = repoLobby.findById(lobbyId) ?: return false
        return lobbies.state == LobbyState.FullLobby
    }

    private fun checkIfNameExists(name: String) = repoLobby.findByName(name) != null

}