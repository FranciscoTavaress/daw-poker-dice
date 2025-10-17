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

    sealed class CloseRound : MatchError(){
        data object MatchNotFound : CloseRound()
        data object NoActiveRound : CloseRound()
        data object RoundNotFound : CloseRound()
        data object RoundAlreadyCompleted : CloseRound()
        data object GettingActivePlayers : CloseRound()
        data object FindingWinner : CloseRound()
        data object UpdatingRound : CloseRound()
        data object DistributingPrize : CloseRound()
        data object UpdatingMatch : CloseRound()
    }

    sealed class OpenRound: MatchError() {
        data object FindingMatch : OpenRound()
        data object FindingLobby : OpenRound()
        data object GettingActiveMatchPlayers : OpenRound()
        data object UpdatingBalance : OpenRound()
        data object NotEnoughPlayersToStart : OpenRound()
        data object CreatingRound : OpenRound()
        data object UpdatingMatch : OpenRound()
        data object MatchAlreadyCompleted : OpenRound()
        data object LobbyNotInMatchState : OpenRound()
        data object NoActivePlayers : OpenRound()
        data object MaxRoundsReached : OpenRound()
        data object RoundAlreadyInProgress : OpenRound()
    }
}
