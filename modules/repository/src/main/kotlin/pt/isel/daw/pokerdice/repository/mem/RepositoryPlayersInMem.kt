package pt.isel.daw.pokerdice.repository.mem

import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import java.util.*

class RepositoryPlayersInMem: PlayersRepository{
    override fun createPlayer(userId: Int, lobbyId: UUID, balance: Int): UUID {
        TODO("Not yet implemented")
    }

    override fun findByUserIdInMatch(
        userId: Int,
        matchId: UUID
    ): Player? {
        TODO("Not yet implemented")
    }

    override fun leaveLobby(userId: Int, lobbyId: UUID) {
        TODO("Not yet implemented")
    }

    override fun isPlayerInAnyLobby(userId: Int): Boolean {
        TODO("Not yet implemented")
    }

    override fun isPlayerInThisLobby(userId: Int, lobbyId: UUID): Boolean {
        TODO("Not yet implemented")
    }

    override fun countPlayerInLobby(lobbyId: UUID): Int {
        TODO("Not yet implemented")
    }

    override fun markPlayersAsPlaying(lobbyId: UUID) {
        TODO("Not yet implemented")
    }

    override fun findPlayerByUUID(playerId: Int): Player? {
        TODO("Not yet implemented")
    }

    override fun updatePlayerBalance(playerId: Int, newBalance: Int) {
        TODO("Not yet implemented")
    }

    override fun updatePlayerState(playerId: Int, state: String) {
        TODO("Not yet implemented")
    }

    override fun updateGameState(playerId: Int, newState: String) {
        TODO("Not yet implemented")
    }

    override fun setAllGameState(matchId: UUID, state: String) {
        TODO("Not yet implemented")
    }

    override fun refundAnte(matchId: UUID, ante: Int) {
        TODO("Not yet implemented")
    }

    override fun getActivePlayersOrdered(matchId: UUID): List<ActivePlayerMatch> {
        TODO("Not yet implemented")
    }

    override fun excludePlayers(matchId: UUID, playerIds: List<Int>) {
        TODO("Not yet implemented")
    }

    override fun debitBalances(
        matchId: UUID,
        playersIds: List<Int>,
        ante: Int
    ) {
        TODO("Not yet implemented")
    }

    override fun resetPlayerStates(lobbyId: UUID) {
        TODO("Not yet implemented")
    }

}