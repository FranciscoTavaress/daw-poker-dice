package pt.isel.daw.pokerdice.repository

import pt.isel.daw.pokerdice.domain.sketch.Lobby
import pt.isel.daw.pokerdice.domain.users.User

interface LobbiesRepository : Repository<Lobby> {

    fun createLobby(
        name: String,
        description: String,
        host: User,
        expectedPlayers: Int,
        rounds: Int,
        ante: Int
    ) : Int

    fun joinLobby(
        lobbyId: Int,
        authUser: User
    ) : Lobby

    fun exitLobby(
        lobbyId: Int,
        authUser: User
    ): Unit

    fun findByName(name: String): Lobby?
}