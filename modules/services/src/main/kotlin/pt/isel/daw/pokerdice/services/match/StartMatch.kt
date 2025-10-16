package pt.isel.daw.pokerdice.services.match

import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.Transaction
import pt.isel.daw.pokerdice.utils.Either
import java.util.UUID

sealed class MatchCreationError {
    data object LobbyNotFound : MatchCreationError()
    data object UserNotInLobby : MatchCreationError()
    data object UserNotHost : MatchCreationError()
    data object InsertingMatch : MatchCreationError()
    data object UpdatingMatchPlayers: MatchCreationError()
    data object InsertingRound: MatchCreationError()
}
typealias MatchCreationResult = Either<MatchCreationError, UUID>

fun MatchService.verifyStartMatchErrors(ts: Transaction, user: User, lobbyId: UUID): MatchCreationError? {
    val lobbyRepo = ts.lobbiesRepository
    return when{
        lobbyRepo.userNotInLobby(user.id, lobbyId) -> MatchCreationError.UserNotInLobby
        lobbyRepo.lobbyNotFound(lobbyId) -> MatchCreationError.LobbyNotFound
        else -> null
    }
}

fun MatchService.startNewMatch(ts: Transaction, lobbyId: UUID): UUID? {
    try {
        val playersRepo = ts.playersRepository
        val matchRepo = ts.matchRepository
        val randomPlayersSequence = playersRepo.getPlayersInLobby(lobbyId).shuffle()
        val newMatch: UUID = matchRepo.insertMatch(lobbyId, randomPlayersSequence) // the other 2 parameters == 0 allways when insertMatch
        return newMatch
    }catch (e:Exception){
        return null
    }
}

fun MatchService.updateNewMatchPlayers(ts: Transaction, lobbyId: UUID): Unit? {
    return try {
        val lobbyRepo = ts.lobbiesRepository
        val playersRepo = ts.playersRepository
        val ante = lobbyRepo.getLobbyAnte(lobbyId)
        val matchPlayers = playersRepo.getLobbyPlayers(lobbyId)
        playersRepo.updatePlayersStatusAndBalance(matchPlayers, "OnMatch", ante)
    }catch (e:Exception){
         null
    }
}

fun MatchService.startNewRound(ts: Transaction, lobbyId: UUID): Unit? {
    return try {
        val lobbyRepo = ts.lobbiesRepository
        val roundRepo = ts.roundRepository
        val matchId = lobbyRepo.getLobbyCurrentMatch(lobbyId) ?: return null
        roundRepo.insertNewRound(matchId, roundRepo)
    }catch (e:Exception){
        null
    }
}