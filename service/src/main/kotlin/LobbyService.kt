package pt.isel.service

import jakarta.inject.Named
import pt.isel.domain.lobby.Lobby
import pt.isel.repo.RepositoryLobby



sealed class LobbyError {
    data object LobbyNameAlreadyUsed : LobbyError()
}
@Named
class LobbyService(
    private val repoLobby: RepositoryLobby,
){

    fun createLobby(
        name: String,
        description: String,
        matchSetup: String,
    ) : Either<LobbyError, Lobby> {

        return if (repoLobby.findByName(name) != null) {
            failure(LobbyError.LobbyNameAlreadyUsed)
        } else {
            success(repoLobby.createLobby(name, description, matchSetup))
        }
    }

    fun getAll() : List<Lobby> {
        return repoLobby.findAll()
    }

    fun deleteAll()  {
        repoLobby.clear()
    }
}