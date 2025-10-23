package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.LobbyPlayersInfo
import pt.isel.daw.pokerdice.domain.users.User
import java.util.UUID

interface LobbiesRepository {
    fun createLobby(
        name: String,
        description: String,
        host: User,
        expectedPlayers: Int,
        rounds: Int,
        initialBalance: Int,
        ante: Int,
    ): UUID

    fun updateLobbyState(
        lobbyId: UUID,
        state: Lobby.LobbyState,
    )

    fun findByName(name: String): Lobby?

    fun isLobbyNameTaken(name: String): Boolean

    fun findLobbyByUUID(lobbyId: UUID): Lobby?

    fun findAll(): List<Lobby>

    fun getLobbyInfo(lobbyId: UUID) : LobbyPlayersInfo?

    fun clear()
}
