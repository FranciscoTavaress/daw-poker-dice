package pt.isel.service

import jakarta.inject.Named
import pt.isel.domain.general.Id
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.user.User
import pt.isel.repo.RepositoryLobby
import pt.isel.repo.RepositoryUser


sealed class LobbyError {
    data object LobbyNameAlreadyUsed : LobbyError()
}
@Named
class LobbyService(
    private val repoLobby: RepositoryLobby,
    private val repoUser: RepositoryUser,
){

    fun createLobby(
        name: String,
        description: String,
        host: User,
        maxPlayers: Int,
        numRounds: Int
    ) : Either<LobbyError, Lobby> {

        return if (repoLobby.findByName(name) != null) {
            failure(LobbyError.LobbyNameAlreadyUsed)
        } else {
            success(repoLobby.createLobby(name, description, host, maxPlayers, numRounds))
        }
    }

    fun getAll() : List<Lobby> {
        return repoLobby.findAll()
    }

    fun deleteAll()  {
        repoLobby.clear()
    }
}