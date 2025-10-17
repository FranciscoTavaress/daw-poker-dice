package pt.isel.daw.pokerdice.services.verification.errors

sealed class MatchError {

    sealed class Play : MatchError() {
        data object MatchNotFound : Play()
        data object MatchAlreadyFinished : Play()
        data object PlayerNotInThisMatch : Play()
        data object PlayerEliminated : Play()
        data object NoActiveRound : Play()
        data object NotPlayerTurn : Play()
        data object HasNotRollDiceYet : Play()
        data object AlreadyUsedThreeTries : Play()
        data object InvalidHoldDiceInput : Play()
        data object AlreadyRolledDice : Play()
    }

    sealed class Creation : MatchError() {
        data object LobbyNotFound : Creation()
        data object UserNotInLobby : Creation()
        data object UserNotHost : Creation()
        data object LobbyNotFull : Creation()
        data object LobbyClosed : Creation()
        data object MatchAlreadyOnGoing : Creation()
        data object UpdatingMatchPlayers : Creation()
    }

    sealed class CompleteRoundError {
        data object MatchNotFound : CompleteRoundError()
        data object NoActiveRound : CompleteRoundError()
        data object RoundNotFound : CompleteRoundError()
        data object RoundAlreadyCompleted : CompleteRoundError()
        data object GettingActivePlayers : CompleteRoundError()
        data object FindingWinner : CompleteRoundError()
        data object UpdatingRound : CompleteRoundError()
        data object DistributingPrize : CompleteRoundError()
        data object UpdatingMatch : CompleteRoundError()
    }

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
}
