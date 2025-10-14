package pt.isel.daw.pokerdice.services.match

import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.repository.transaction.Transaction
import pt.isel.daw.pokerdice.utils.Either
import java.util.UUID

sealed class MatchPlayError {
    data object UserNotValid : MatchPlayError()
    data object MatchNotValid : MatchPlayError()
    data object HoldNotValid : MatchPlayError()
    data object RollingDices : MatchPlayError()
    data object UpdatingMatchTurn : MatchPlayError()
}
typealias MatchPlayResult = Either<MatchPlayError, UUID>


private const val N_OF_DICES = 6

fun MatchService.verifyPlayErrors(ts: Transaction, userId: UUID, matchId: UUID, holdDices: List<Int>): MatchPlayError? {
    val userRepo = ts.userRepository
    val matchRepo = ts.matchRepository
    val playerRepo = ts.playersRepository
    return when {
        playerRepo.isUserValid(userId) -> MatchPlayError.UserNotValid
        matchRepo.isMatchValid(matchId) -> MatchPlayError.MatchNotValid
        isHoldNotValid(holdDices) -> MatchPlayError.HoldNotValid
        else -> null
    }
}

fun MatchService.rolldices(ts: Transaction, userId: Int, matchId: UUID, holdDices: List<Int>): Unit? {
    return try {
        val lobbyId = ts.lobbiesRepository.getLobbyIdByMatchId(matchId) ?: return null
        val roundId = ts.handRepository.getCurrentRoundId(matchId) ?: return null
        val playerId = ts.handRepository.getPlayerId(userId, lobbyId) ?: return null
        val handRepo = ts.handRepository

        val newFaces = holdDices.map { Hand.newFace.symbol }.joinToString("")
        val newHand = getNewHand(ts,matchId,handRepo, playerId, roundId, holdDices, newFaces) ?: return null
        handRepo.insertNewHand(newHand.first, playerId, roundId, newHand.second)

    } catch (e: Exception) {
        null
    }
}

fun MatchService.updateMatchTurn(ts: Transaction, matchId: UUID): Unit? {
    val match = ts.matchRepository.getMatchById(matchId)
    //add available playerslogi c
    val nextTurn = if(match.turn + 1 !in (0..match.playersSequence.size) ) 0 else match.turn + 1
    ts.matchRepository.updateMatchTurn(matchId, nextTurn)
    ts.playersRepository.updatePlayerStatus()//TODO()
}

fun MatchService.updatePlayersAfterPlay(ts: Transaction, matchId: UUID): Unit? {
    //TODO()
}


private fun getNewHand(
    ts: Transaction,
    handRepo: HandRepository,
    matchId: UUID,
    playerId: Int, roundId: Int,
    holdDices: List<Int>,
    newFaces: String
): Pair<String,Int>? {
    if (holdDices.size < N_OF_DICES) {//Did not roll all dices
        val lastHand = handRepo.getLastHand(playerId, roundId) ?: return null
        var idx = 0
        lastHand.hand.mapIndexed { i, c ->
            if (i in holdDices) c else newFaces[idx++]
        }
        if(lastHand.nOfTries == 2){
            updateMatchTurn(ts, matchId)
        }
        return Pair(lastHand.hand, lastHand.nOfTries + 1)//when ==3  updateturnOn Match
    } else return Pair(newFaces,0)
}