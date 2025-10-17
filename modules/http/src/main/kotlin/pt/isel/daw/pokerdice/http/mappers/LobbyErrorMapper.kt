package pt.isel.daw.pokerdice.http.mappers

import pt.isel.daw.pokerdice.services.verification.errors.LobbyError

/** ------------------------------LOBBY CREATION------------------------------------------**/
private val createErrorMap: Map<LobbyError.Creation, Pair<StatusCode, Problem>> = mapOf(
    LobbyError.Creation.LobbyAlreadyExists       to (409 to Problem.lobbyAlreadyExists),
    LobbyError.Creation.LobbyNameAlreadyExists   to (409 to Problem.lobbyNameAlreadyExists),
    LobbyError.Creation.UserAlreadyInLobby       to (409 to Problem.userAlreadyInLobby),
    LobbyError.Creation.InvalidLobbyAttributes   to (400 to Problem.invalidRequestContent),
    LobbyError.Creation.InvalidLobbyDescription  to (400 to Problem.invalidLobbyDescription),
    LobbyError.Creation.InvalidExpectedPlayers   to (400 to Problem.invalidExpectedPlayers),
    LobbyError.Creation.InvalidRounds            to (400 to Problem.invalidRounds),
    LobbyError.Creation.InvalidAnte              to (400 to Problem.invalidAnte),
    LobbyError.Creation.InvalidInitialBalance    to (400 to Problem.invalidInitialBalance),
    LobbyError.Creation.InitialBalanceLessThanAnte to (400 to Problem.initialAnteLessThanAnt)
)

fun LobbyError.Creation.toHttp(): Pair<StatusCode, Problem> =
    createErrorMap[this] ?: (500 to Problem.internalServerError)



/** ------------------------------JOIN LOBBY------------------------------------------**/
private val joinErrorMap: Map<LobbyError.Join, Pair<StatusCode, Problem>> = mapOf(
    LobbyError.Join.LobbyNotFound      to (404 to Problem.lobbyNotFound),
    LobbyError.Join.LobbyIsFull        to (409 to Problem.lobbyIsFull),
    LobbyError.Join.UserAlreadyInLobby to (409 to Problem.userAlreadyInLobby),
    LobbyError.Join.LobbyIsNotWaiting  to (409 to Problem.lobbyIsNotWaiting)
)

fun LobbyError.Join.toHttp(): Pair<StatusCode, Problem> =
    joinErrorMap[this] ?: (500 to Problem.internalServerError)


/** ------------------------------LEAVE LOBBY------------------------------------------**/
private val lobbyLeaveErrorMap: Map<LobbyError.Leave, Pair<StatusCode, Problem>> = mapOf(
    LobbyError.Leave.LobbyNotFound     to (404 to Problem.lobbyNotFound),
    LobbyError.Leave.UserIsNotInLobby  to (409 to Problem.userIsNotInLobby)
)

fun LobbyError.Leave.toHttp(): Pair<StatusCode, Problem> =
    lobbyLeaveErrorMap[this] ?: (500 to Problem.internalServerError)

