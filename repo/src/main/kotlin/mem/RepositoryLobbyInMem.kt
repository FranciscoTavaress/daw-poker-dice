package pt.isel.repo.mem

import pt.isel.domain.general.Description
import pt.isel.domain.general.Id
import pt.isel.domain.general.Name
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.lobby.LobbyState
import pt.isel.domain.match.MatchSetup
import pt.isel.repo.RepositoryLobby

class RepositoryLobbyInMem : RepositoryLobby {
    private val lobbies = mutableListOf<Lobby>()


    override fun createLobby(
        name: Name,
        description: Description,
        matchSetup: MatchSetup
    ): Lobby = Lobby(Id(lobbies.size),name,description, LobbyState.Started,matchSetup)

    override fun findById(id: Int): Lobby? {
        TODO("Not yet implemented")
    }

    override fun listAvailableLobbies(): List<Lobby> {
        TODO("Not yet implemented")
    }

    override fun getPlayersInLobby(lobbyId: Int): List<Int> {
        TODO("Not yet implemented")
    }

    override fun findAll(): List<Lobby> {
        TODO("Not yet implemented")
    }

    override fun save(entity: Lobby) {
        TODO("Not yet implemented")
    }

    override fun deleteById(id: Int) {
        TODO("Not yet implemented")
    }

    override fun clear() {
        TODO("Not yet implemented")
    }


}
