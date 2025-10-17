package pt.isel.daw.pokerdice.services.verification

import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.domain.game.MatchPlayers

sealed class StartRoundError {
    data object FindingMatch : StartRoundError()
    data object FindingLobby : StartRoundError()
    data object GettingActiveMatchPlayers : StartRoundError()
    data object UpdatingBalance : StartRoundError()
    data object NotEnoughPlayersToStart : StartRoundError()
    data object CreatingRound : StartRoundError()
    data object UpdatingMatch : StartRoundError()
    data object MatchAlreadyCompleted : StartRoundError()
    data object LobbyNotInMatchState : StartRoundError()
    data object NoActivePlayers : StartRoundError()
    data object MaxRoundsReached : StartRoundError()
    data object RoundAlreadyInProgress : StartRoundError()
}

object MatchVerifier {

    fun startRound(match: Match, lobby: Lobby, matchPlayers: Array<MatchPlayers>): StartRoundError? {
        return when {
            match.isCompleted -> StartRoundError.MatchAlreadyCompleted
            lobby.state != Lobby.LobbyState.InMatch -> StartRoundError.LobbyNotInMatchState
            matchPlayers.isEmpty() -> StartRoundError.NoActivePlayers
            matchPlayers.size < 2 -> StartRoundError.NotEnoughPlayersToStart
            match.currentRound != null && match.currentRound!! >= match.totalRounds -> StartRoundError.MaxRoundsReached
            match.currentRound != null && isRoundInProgress(match) -> StartRoundError.RoundAlreadyInProgress
            else -> null
        }
    }

    private fun isRoundInProgress(match: Match): Boolean {
        // Assuming a round is in progress if currentRound is set and the match is started
        return match.currentRound != null && match.isStarted
    }
}