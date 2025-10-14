package pt.isel.daw.pokerdice.repository.mem

import pt.isel.daw.pokerdice.domain.general.Description
import pt.isel.daw.pokerdice.domain.general.Name
import pt.isel.daw.pokerdice.domain.sketch.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import java.util.*


class RepositoryLobbyInMem : LobbiesRepository {
    private val lobbies = mutableListOf<Lobby>()

    override fun createLobby(
        name: String,
        description: String,
        host: User,
        expectedPlayers: Int,
        rounds: Int,
        initialBalance: Int,
        ante: Int
    ): UUID {
        val uuid = UUID.randomUUID()
        val lobby = Lobby(
            id = uuid,
            name = Name(name),
            description = Description(description),
            host = host,
            state = Lobby.LobbyState.WaitingForPlayers, // ou outro estado inicial que tiveres definido
            matchSettings = Lobby.MatchSettings(expectedPlayers, rounds, initialBalance, ante),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        lobbies.add(lobby)
        return uuid
    }


    override fun updateLobbyState(lobbyId: UUID, state: String) {
        val lobby = lobbies.find { it.id == lobbyId }
            ?: throw NoSuchElementException("Lobby com id $lobbyId não encontrado.")

        val newState = when (state.lowercase()) {
            "waiting" -> Lobby.LobbyState.WaitingForPlayers
            "full" -> Lobby.LobbyState.Full
            "started" -> Lobby.LobbyState.InMatch
            "closed" -> Lobby.LobbyState.ClosedByHost(lobby.host.id)
            else -> throw IllegalArgumentException("Estado inválido: $state")
        }

        lobby.state = newState
        lobby.updatedAt = System.currentTimeMillis()
    }



    override fun isLobbyNameTaken(name: String): Boolean {
        return lobbies.any { it.name.value == name }
    }


    override fun findLobbyByUUID(lobbyId: UUID): Lobby? {
        return lobbies.find { it.id == lobbyId }
    }

    override fun findAll(): List<Lobby> = lobbies.toList()


    override fun findByName(name: String): Lobby? {
        return lobbies.find { it.name.value == name }
    }

}