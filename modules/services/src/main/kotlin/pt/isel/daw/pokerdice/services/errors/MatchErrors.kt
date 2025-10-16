package pt.isel.daw.pokerdice.services.errors



sealed class MatchCreationError {
    data object LobbyNotFound : MatchCreationError()
    data object UserNotInLobby : MatchCreationError()
    data object UserNotHost : MatchCreationError()
    data object LobbyNotFull : MatchCreationError()
    data object LobbyClosed : MatchCreationError()
    data object MatchAlreadyOnGoing : MatchCreationError()
    data object UpdatingMatchPlayers : MatchCreationError()
}

sealed class MatchPlayError {
    data object MatchNotFound : MatchPlayError()
    data object MatchAlreadyFinished : MatchPlayError()
    data object PlayerNotInThisMatch : MatchPlayError()
    data object NotPlayerTurn : MatchPlayError()
    data object NoActiveRound : MatchPlayError()
    data object AlreadyUsedThreeTries : MatchPlayError()
    data object PlayerEliminated : MatchPlayError()
    data object HasNotRollDiceYet : MatchPlayError()
    data object InvalidHoldDiceInput : MatchPlayError()
    data object AlreadyRolledDice : MatchPlayError()
}