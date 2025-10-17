package pt.isel.daw.pokerdice.services.errors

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
}
