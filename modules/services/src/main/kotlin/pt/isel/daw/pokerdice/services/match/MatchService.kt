package pt.isel.daw.pokerdice.services.match

import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.*

class MatchService(
    private val transactionManager: TransactionManager
) {
    private val maxNumberOfTries = 3

    fun startMatch(user: User, lobbyId: UUID): MatchCreationResult {
        return transactionManager.run { ts ->
            verifyStartMatchErrors(ts, user, lobbyId)?.let{ return@run failure(it) }
            val newMatchId = startNewMatch(ts, lobbyId) ?: return@run failure(MatchCreationError.InsertingMatch)
            updateNewMatchPlayers(ts,lobbyId) ?: return@run failure(MatchCreationError.UpdatingMatchPlayers)
            startNewRound(ts,lobbyId)?: return@run failure(MatchCreationError.InsertingRound)
            success(newMatchId)
        }
    }

    fun play(matchId: UUID, user: User, holdDices: List<Int> = emptyList()): MatchPlayResult {
        return transactionManager.run { ts ->
            verifyPlayErrors(ts, user.id, holdDices)?.let{return@run failure(it)}
            if(thereIsDiceToRoll(holdDices))
                rolldices(ts,user.id,matchId, holdDices)?.let{return@run failure(MatchPlayError.RollingDices)}
            else {
                updateMatchTurn(ts,matchId)?.let{return@run failure(MatchPlayError.UpdatingMatchTurn)}
            }
            updatePlayersAfterPlay(ts,matchId)?.let{return@run failure(MatchPlayError.UpdatingMatchTurn)}
        }
    }

    fun completeRound() {
        TODO()
    }

    private fun thereIsDiceToRoll(holdDices: List<Int>): Boolean =
        holdDices.size < nOfDices
}