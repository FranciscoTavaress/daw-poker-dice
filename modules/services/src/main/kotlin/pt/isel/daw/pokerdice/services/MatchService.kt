package pt.isel.daw.pokerdice.services

import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.*

class MatchService(
    private val transactionManager: TransactionManager
) {
    private val nOfDices = 6
    private val maxNumberOfTries = 3

    fun startMatch(user: User, lobbyId: UUID): MatchCreationResult {
        return transactionManager.run { ts ->
            val lobbiesRepo = ts.lobbiesRepository
            val matchRepo = ts.matchRepository
            val playersRepo = ts.playersRepository
            when {
                !lobbiesRepo.find(lobbyId) -> failure()
                !lobbiesRepo.isHost(user.id) -> failure()
                !lobbiesRepo.isReadyToStart(lobbyId) -> failure()
            }
            val newMatch = matchRepo.createMatch(lobbyId)
            playersRepo.updateWaitingPlayersStatus(lobbyId, state = "Playing")
            success(newMatch)
        }
    }

    fun play(holdDices: List<Int>, matchId: UUID, user: User): MatchPlayResult {
        return transactionManager.run { ts ->
            val matchRepo = ts.matchRepository
            val playersRepo = ts.playersRepository
            val playersHandRepo = ts.playersHandsRepository
            val playerId = playersRepo.getPlayer(user.id)
            when {
                holdDices.isNotValid() -> failure()
                matchRepo.doesNotExists(matchId) -> failure()
                matchRepo.getState() != "playing" -> failure() // TODO()
                matchRepo.isNotPlayerTurn(playerId) -> failure()
            }
            if (holdDices.size < nOfDices) { // else hold All Dices
                val diceToRoll = (0..<nOfDices).filter { it !in holdDices }
                val newFaces = roll(diceToRoll)
                if (holdDices.isNotEmpty()) { // else rolled all dices
                    val lastHand = playersHandRepo.getLastHand(matchId)
                    newFaces.mapIndexed{idx, face -> if (face=='_') lastHand[idx] else face}
                }
                playersHandRepo.insertHand(newFaces, matchId, playerId)
            }
            val lastPlay = playersHandRepo.getLast(playerId,matchId)
            if (holdDices.size == nOfDices || lastPlay.nOfTry == maxNumberOfTries) {
                matchRepo.updateMatch()
            }
            // hold all dices or played three times
            // update turn && update round
            // create rounds & update balance
        }
    }

    fun completeRound() {
        TODO()
    }


    private fun roll(diceToRoll: List<Int>)=
        (0..<nOfDices).map { if (it in diceToRoll) Hand.newFace else '_' }.joinToString()


    private fun List<Int>.isNotValid(): Boolean {
        val verifyNumbersLessThanZero = this.find { it < 0 }
        // TODO()
    }

}