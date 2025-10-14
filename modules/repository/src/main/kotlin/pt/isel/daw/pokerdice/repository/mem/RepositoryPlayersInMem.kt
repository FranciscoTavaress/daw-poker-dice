package pt.isel.daw.pokerdice.repository.mem

import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import java.util.*

class RepositoryPlayersInMem: PlayersRepository{
    override fun createPlayer(userId: Int, lobbyId: UUID, balance: Int): UUID {
        TODO("Not yet implemented")
    }

    override fun leaveLobby(userId: Int, lobbyId: UUID) {
        TODO("Not yet implemented")
    }

    override fun isUserInAnyLobby(userId: Int): Boolean {
        TODO("Not yet implemented")
    }

    override fun isUserInThisLobby(userId: Int, lobbyId: UUID): Boolean {
        TODO("Not yet implemented")
    }

    override fun countPlayerInLobby(lobbyId: UUID): Int {
        TODO("Not yet implemented")
    }

}