package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.sketch.Player
import pt.isel.daw.pokerdice.repository.Repository
import java.util.UUID

interface PlayerRepository : Repository<Player> {

    fun createPlayer(userId: Int, lobbyId: UUID, balance: Int): UUID


    fun isUserInAnyLobby(id: Int): Boolean
}