package pt.isel.daw.pokerdice.services.match

import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.*


sealed class MatchCreationError {
    data object LobbyNotFound : MatchCreationError()
    data object UserNotInLobby : MatchCreationError()
    data object UserNotHost : MatchCreationError()
    data object LobbyNotFull : MatchCreationError()
    data object LobbyClosed : MatchCreationError()
    data object MatchAlreadyOnGoing : MatchCreationError()
    data object UpdatingMatchPlayers : MatchCreationError()
}
typealias MatchCreationResult = Either<MatchCreationError, UUID>


class MatchService(
    private val transactionManager: TransactionManager
) {
    private val maxNumberOfTries = 3


    fun createMatch(
        user: User,
        lobbyId: UUID
    ) : MatchCreationResult = transactionManager.run { ts ->
        val lobbyRepo  = ts.lobbiesRepository
        val playerRepo = ts.playersRepository
        val matchRepo  = ts.matchRepository

        val lobby = lobbyRepo.findLobbyByUUID(lobbyId)
            ?: return@run failure(MatchCreationError.LobbyNotFound)

        val currentPlayers = playerRepo.countPlayerInLobby(lobbyId)

        val error = when {
            lobby.state.equals("closed")                            -> MatchCreationError.LobbyClosed
            lobby.state.equals("started")                           -> MatchCreationError.MatchAlreadyOnGoing
            !lobby.state.equals("full")                             -> MatchCreationError.LobbyNotFull
            !playerRepo.isUserInThisLobby(user.id, lobbyId) -> MatchCreationError.UserNotInLobby
            lobby.host.id != user.id                                -> MatchCreationError.UserNotHost
            currentPlayers != lobby.matchSettings.maxPlayers        -> MatchCreationError.LobbyNotFull
            else -> null
        }
        error?.let { return@run failure(it) }

        val matchId = matchRepo.createMatch(
            lobbyId      = lobbyId,
            totalRounds  = lobby.matchSettings.maxRounds,
            ante         = lobby.matchSettings.ante,
            currentRound = null,
            turnPlayerId = null
        )

        val insertedSeats = matchRepo.fillPlayersSeat(
            matchId = matchId,
            lobbyId = lobbyId,
            hostId  = user.id
        )

        if (insertedSeats != currentPlayers) {
            return@run failure(MatchCreationError.UpdatingMatchPlayers)
        }

        playerRepo.markPlayersAsPlaying(lobbyId)
        lobbyRepo.updateLobbyState(lobbyId, "started")

        success(matchId)
    }




//    fun createMatch(user: User, lobbyId: UUID): MatchCreationResult {
//        return transactionManager.run { ts ->
//            val lobby = ts.lobbiesRepository.findLobbyByUUID(lobbyId)
//            verifyStartMatchErrors(ts, user, lobbyId)?.let{ return@run failure(it) }
//            val newMatchId = startNewMatch(ts, lobbyId) ?: return@run failure(MatchCreationError.InsertingMatch)
//            updateNewMatchPlayers(ts,lobbyId) ?: return@run failure(MatchCreationError.UpdatingMatchPlayers)
//            startNewRound(ts,lobbyId)?: return@run failure(MatchCreationError.InsertingRound)
//            success(newMatchId)
//        }
//    }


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