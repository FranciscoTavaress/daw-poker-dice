package pt.isel.daw.pokerdice.services.verification

import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.services.verification.errors.MatchError

object MatchVerifier {

    fun startRound(match: Match, lobby: Lobby, matchPlayers: Array<MatchPlayers>): MatchError.OpenRound? {
        return when {
            match.isCompleted -> MatchError.OpenRound.MatchAlreadyCompleted
            lobby.state != Lobby.LobbyState.InMatch -> MatchError.OpenRound.LobbyNotInMatchState
            matchPlayers.isEmpty() -> MatchError.OpenRound.NoActivePlayers
            matchPlayers.size < 2 -> MatchError.OpenRound.NotEnoughPlayersToStart
            match.currentRound != null && match.currentRound!! >= match.totalRounds -> MatchError.OpenRound.MaxRoundsReached
            match.currentRound != null && isRoundInProgress(match) -> MatchError.OpenRound.RoundAlreadyInProgress
            else -> null
        }
    }

    private fun isRoundInProgress(match: Match): Boolean {
        // Assuming a round is in progress if currentRound is set and the match is started
        return match.currentRound != null && match.isStarted
    }
}