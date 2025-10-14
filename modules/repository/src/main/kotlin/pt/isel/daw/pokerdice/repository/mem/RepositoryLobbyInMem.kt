package pt.isel.daw.pokerdice.repository.mem

import pt.isel.daw.pokerdice.domain.general.Description
import pt.isel.daw.pokerdice.domain.general.Name
import pt.isel.daw.pokerdice.domain.sketch.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import java.util.*


class RepositoryLobbyInMem : LobbiesRepository {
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
        val name = Name(name)
        val description = Description(description)

        val currPlayers = mutableListOf<User>()
        currPlayers.add(host)

        val matchSetup = MatchSetup(maxPlayers, numRounds)
        val state = Lobby.LobbyState.WaitingForPlayers

        return Lobby(id, name, description, host, state, currPlayers, matchSetup).also {
            lobbies.add(it)
        }
    }

    override fun joinLobby(lobbyId: Int, authUser: User): Lobby {
        val lobby = lobbies.first { it.id.value == lobbyId }
        lobby.currentPlayers.add(authUser)
        if (isLobbyFull(lobby))
            lobby.state = Lobby.LobbyState.FullLobby

        return lobby
    }



    override fun exitLobby(lobbyId: Int, authUser: User): Unit {
        val lobby = lobbies.find { it.id.value == lobbyId }
        if (isUserTheHost(lobby, authUser)) {
            lobby!!.state = Lobby.LobbyState.Closed//signall all players that the lobby is closed
            //maybe remove the lobby from the list, you can have the lobby but is closed (History)
        }
        lobby!!.currentPlayers.remove(authUser)
    }




    override fun findById(id: Int): Lobby? {
        return lobbies.find { it.id.value == id }
    }

    override fun createLobby(
        name: String,
        description: String,
        host: User,
        expectedPlayers: Int,
        rounds: Int,
        initialBalance: Int,
        ante: Int
    ): UUID {
        TODO("Not yet implemented")
    }

    override fun updateLobbyState(lobbyId: UUID, state: String) {
        TODO("Not yet implemented")
    }

    override fun findByName(name: String): Lobby? {
        return lobbies.find { it.name.value == name }
    }

    override fun isLobbyNameTaken(name: String): Boolean {
        TODO("Not yet implemented")
    }

    override fun findLobbyByUUID(lobbyId: UUID): Lobby? {
        TODO("Not yet implemented")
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