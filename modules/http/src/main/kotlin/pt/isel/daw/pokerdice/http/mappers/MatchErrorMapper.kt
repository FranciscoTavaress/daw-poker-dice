package pt.isel.daw.pokerdice.http.mappers

import pt.isel.daw.pokerdice.services.errors.MatchCreationError
import pt.isel.daw.pokerdice.services.errors.MatchPlayError

/** ------------------------------MATCH CREATION------------------------------------------**/
private val createErrorMap: Map<MatchCreationError, Pair<StatusCode, Problem>> = mapOf(
    MatchCreationError.LobbyNotFound        to (404 to Problem.lobbyNotFound),
    MatchCreationError.UserNotInLobby       to (403 to Problem.userIsNotInLobby),
    MatchCreationError.UserNotHost          to (403 to Problem.userNotHost),
    MatchCreationError.LobbyNotFull         to (409 to Problem.lobbyNotFull),
    MatchCreationError.LobbyClosed          to (409 to Problem.lobbyClosed),
    MatchCreationError.MatchAlreadyOnGoing  to (409 to Problem.matchAlreadyOngoing),
    MatchCreationError.UpdatingMatchPlayers to (500 to Problem.updatingMatchPlayersFailed)
)

fun MatchCreationError.toHttp() : Pair<StatusCode, Problem> =
    createErrorMap[this] ?: (500 to Problem.internalServerError)


/** ------------------------------MATCH PLAY------------------------------------------**/
private val playErrorMap: Map<MatchPlayError, Pair<StatusCode, Problem>> = mapOf(
    MatchPlayError.MatchNotFound          to (404 to Problem.matchNotFound),
    MatchPlayError.PlayerNotInThisMatch   to (403 to Problem.playerNotInMatch),
    MatchPlayError.PlayerEliminated       to (403 to Problem.playerEliminated),
    MatchPlayError.MatchAlreadyFinished   to (409 to Problem.matchAlreadyFinished),
    MatchPlayError.NoActiveRound          to (409 to Problem.noActiveRound),
    MatchPlayError.NotPlayerTurn          to (409 to Problem.notPlayersTurn),
    MatchPlayError.AlreadyUsedThreeTries  to (409 to Problem.alreadyUsedThreeTries),
    MatchPlayError.AlreadyRolledDice      to (409 to Problem.alreadyRolledInitial),
    MatchPlayError.HasNotRollDiceYet      to (409 to Problem.hasNotRolledYet),
    MatchPlayError.InvalidHoldDiceInput   to (400 to Problem.invalidHoldInput)
)

fun MatchPlayError.toHttp() : Pair<StatusCode, Problem> =
    playErrorMap[this] ?: (500 to Problem.internalServerError   )

