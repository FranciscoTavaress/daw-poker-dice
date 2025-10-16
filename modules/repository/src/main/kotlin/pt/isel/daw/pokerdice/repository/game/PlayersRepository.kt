package pt.isel.daw.pokerdice.repository.game

import pt.isel.daw.pokerdice.domain.sketch.Player
import java.util.UUID

interface PlayersRepository {
    fun createPlayer(userId: Int, lobbyId: UUID, balance: Int): UUID

    fun leaveLobby(userId: Int, lobbyId: UUID)

    fun isUserInAnyLobby(userId: Int): Boolean

    fun isUserInThisLobby(userId: Int, lobbyId: UUID): Boolean

    fun countPlayerInLobby(lobbyId: UUID): Int

    fun markPlayersAsPlaying(lobbyId: UUID)
}