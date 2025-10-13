package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.sketch.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.Repository
import java.util.UUID

interface LobbiesRepository : Repository<Lobby> {

    fun createLobby(
        name: String,
        description: String,
        host: User,
        expectedPlayers: Int,
        rounds: Int,
        initialBalance: Int,
        ante: Int
    ) : UUID


    fun updateLobbyState(lobbyId: UUID, state: String)

    fun findByName(name: String): Lobby?

    fun isLobbyNameTaken(name: String) : Boolean

    fun findLobbyByUUID(lobbyId: UUID) : Lobby?

}