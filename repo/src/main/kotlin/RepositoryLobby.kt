package pt.isel.repo

import pt.isel.domain.general.Description
import pt.isel.domain.general.Name
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.user.AuthenticatedUser
import pt.isel.domain.user.User

interface RepositoryLobby : Repository<Lobby> {

    fun createLobby(
        name: String,
        description: String,
        host: User,
        maxPlayers: Int,
        numRounds: Int
    ) : Lobby

    fun joinLobby(
        lobbyId: Int,
        authUser: User
    ) : Lobby

    fun exitLobby(
        lobbyId: Int,
        authUser: User
    ): Unit

    fun findByName(name: String): Lobby?

    // fun findAllUsersInLobby()
}