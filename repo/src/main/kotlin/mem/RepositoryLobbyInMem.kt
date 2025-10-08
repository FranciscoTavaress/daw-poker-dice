package pt.isel.repo.mem

import pt.isel.domain.general.Description
import pt.isel.domain.general.Id
import pt.isel.domain.general.Name
import pt.isel.domain.lobby.Lobby
import pt.isel.domain.lobby.LobbyState
import pt.isel.domain.match.MatchSetup
import pt.isel.domain.user.User
import pt.isel.repo.RepositoryLobby

class RepositoryLobbyInMem : RepositoryLobby {
    private val lobbies = mutableListOf<Lobby>()
    private var idCounter = 0

    override fun createLobby(
        name: String,
        description: String,
        host: User,
        maxPlayers: Int,
        numRounds: Int
    ): Lobby {
        val id = Id(idCounter++)
        val lobbyName = Name(name)
        val lobbyDescription = Description(description)

        val currPlayers = mutableListOf<User>()
        currPlayers.add(host)

        val matchSetup = MatchSetup(maxPlayers, numRounds)
        val state = LobbyState.WaitingForPlayers

        return Lobby(id, lobbyName, lobbyDescription, host, state, currPlayers, matchSetup).also {
            lobbies.add(it)
        }
    }

    override fun joinLobby(lobbyId: Int, authUser: User): Lobby {
        val lobby = lobbies.first { it.id.value == lobbyId }
        lobby.currentPlayers.add(authUser)
        if (isLobbyFull(lobby))
            lobby.state = LobbyState.FullLobby

        return lobby
    }



    override fun exitLobby(lobbyId: Int, authUser: User): Unit {
        val lobby = lobbies.find { it.id.value == lobbyId }
        if (isUserTheHost(lobby, authUser)) {
            lobby!!.state = LobbyState.Closed
            //signall all players that the lobby is closed
            //maybe remove the lobby from the list, you can have the lobby but is closed (History)
        }
        lobby!!.currentPlayers.remove(authUser)
    }




    override fun findById(id: Int): Lobby? {
        return lobbies.find { it.id.value == id }
    }

    override fun findByName(name: String): Lobby? {
        return lobbies.find { it.name.value == name }
    }

    override fun findAll(): List<Lobby> {
        return lobbies.toList()
    }

    override fun save(entity: Lobby) {
        lobbies.removeIf { it.id == entity.id }
        lobbies.add(entity)
    }

    override fun deleteById(id: Int) {
        TODO("Not yet implemented")
    }

    override fun clear() {
        lobbies.clear()
    }

    private fun isLobbyFull(lobby: Lobby): Boolean = lobby.currentPlayers.size == lobby.matchSetup.maxPlayers
    private fun isUserTheHost(lobby: Lobby?, authUser: User): Boolean = lobby!!.host.id == authUser.id
}
