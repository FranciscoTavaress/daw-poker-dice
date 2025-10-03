package pt.isel.repo

import pt.isel.domain.general.Description
import pt.isel.domain.general.Name
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.match.MatchSetup

interface RepositoryLobby : Repository<Lobby> {


    fun createLobby(
        name: Name,
        description: Description,
        matchSetup: MatchSetup,
    ) : Lobby


    override fun findById(id: Int): Lobby?

    fun listAvailableLobbies(): List<Lobby>

    fun getPlayersInLobby(lobbyId: Int): List<Int>
}