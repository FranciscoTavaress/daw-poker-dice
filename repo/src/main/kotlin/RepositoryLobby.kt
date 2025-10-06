package pt.isel.repo

import pt.isel.domain.general.Description
import pt.isel.domain.general.Name
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.user.User

interface RepositoryLobby : Repository<Lobby> {

    fun createLobby(
        name: String,
        description: String,
        host: User,
        maxPlayers: Int,
        numRounds: Int
    ) : Lobby

    fun findByName(name: String): Lobby?
}