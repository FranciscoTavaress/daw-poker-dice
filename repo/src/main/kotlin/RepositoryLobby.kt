package pt.isel.repo

import pt.isel.domain.general.Description
import pt.isel.domain.general.Name
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.match.MatchSetup

interface RepositoryLobby : Repository<Lobby> {


    fun createLobby(
        name: String,
        description: String,
        matchSetup: String,
    ) : Lobby


    override fun findById(id: Int): Lobby?

    fun findByName(name: String): Lobby?
}