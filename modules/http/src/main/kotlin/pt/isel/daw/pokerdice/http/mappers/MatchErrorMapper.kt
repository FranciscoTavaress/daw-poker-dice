package pt.isel.daw.pokerdice.http.mappers


import pt.isel.daw.pokerdice.services.verification.errors.MatchError


/** ------------------------------MATCH CREATION------------------------------------------**/
private val createErrorMap: Map<MatchError.Creation, Pair<StatusCode, Problem>> = mapOf(
    MatchError.Creation.LobbyNotFound        to (404 to Problem.lobbyNotFound),
    MatchError.Creation.UserNotInLobby       to (403 to Problem.userIsNotInLobby),
    MatchError.Creation.UserNotHost          to (403 to Problem.userNotHost),
    MatchError.Creation.LobbyNotFull         to (409 to Problem.lobbyNotFull),
    MatchError.Creation.LobbyClosed          to (409 to Problem.lobbyClosed),
    MatchError.Creation.MatchAlreadyOnGoing  to (409 to Problem.matchAlreadyOngoing),
    MatchError.Creation.UpdatingMatchPlayers to (500 to Problem.updatingMatchPlayersFailed)
)

fun MatchError.Creation.toHttp() : Pair<StatusCode, Problem> =
    createErrorMap[this] ?: (500 to Problem.internalServerError)


/** ------------------------------MATCH PLAY------------------------------------------**/
private val playErrorMap: Map<MatchError.Play, Pair<StatusCode, Problem>> = mapOf(
    MatchError.Play.MatchNotFound          to (404 to Problem.matchNotFound),
    MatchError.Play.PlayerNotInThisMatch   to (403 to Problem.playerNotInMatch),
    MatchError.Play.PlayerEliminated       to (403 to Problem.playerEliminated),
    MatchError.Play.MatchAlreadyFinished   to (409 to Problem.matchAlreadyFinished),
    MatchError.Play.NoActiveRound          to (409 to Problem.noActiveRound),
    MatchError.Play.NotPlayerTurn          to (409 to Problem.notPlayersTurn),
    MatchError.Play.AlreadyUsedThreeTries  to (409 to Problem.alreadyUsedThreeTries),
    MatchError.Play.AlreadyRolledDice      to (409 to Problem.alreadyRolledInitial),
    MatchError.Play.HasNotRollDiceYet      to (409 to Problem.hasNotRolledYet),
    MatchError.Play.InvalidHoldDiceInput   to (400 to Problem.invalidHoldInput)
)

fun MatchError.Play.toHttp() : Pair<StatusCode, Problem> =
    playErrorMap[this] ?: (500 to Problem.internalServerError   )

