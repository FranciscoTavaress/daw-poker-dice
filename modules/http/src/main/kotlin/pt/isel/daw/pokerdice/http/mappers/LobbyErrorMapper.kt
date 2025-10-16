package pt.isel.daw.pokerdice.http.mappers

import pt.isel.daw.pokerdice.services.errors.LobbyCreationError
import pt.isel.daw.pokerdice.services.errors.LobbyJoinError
import pt.isel.daw.pokerdice.services.errors.LobbyLeaveError


/** ------------------------------LOBBY CREATION------------------------------------------**/
private val createErrorMap: Map<LobbyCreationError, Pair<StatusCode, Problem>> = mapOf(
    LobbyCreationError.LobbyAlreadyExists       to (409 to Problem.lobbyAlreadyExists),
    LobbyCreationError.LobbyNameAlreadyExists   to (409 to Problem.lobbyNameAlreadyExists),
    LobbyCreationError.UserAlreadyInLobby       to (409 to Problem.userAlreadyInLobby),
    LobbyCreationError.InvalidLobbyAttributes   to (400 to Problem.invalidRequestContent),
    LobbyCreationError.InvalidLobbyDescription  to (400 to Problem.invalidLobbyDescription),
    LobbyCreationError.InvalidExpectedPlayers   to (400 to Problem.invalidExpectedPlayers),
    LobbyCreationError.InvalidRounds            to (400 to Problem.invalidRounds),
    LobbyCreationError.InvalidAnte              to (400 to Problem.invalidAnte),
    LobbyCreationError.InvalidInitialBalance    to (400 to Problem.invalidInitialBalance),
    LobbyCreationError.InitialBalanceLessThanAnte to (400 to Problem.initialAnteLessThanAnt)
)

fun LobbyCreationError.toHttp(): Pair<StatusCode, Problem> =
    createErrorMap[this] ?: (500 to Problem.internalServerError)



/** ------------------------------JOIN LOBBY------------------------------------------**/
private val joinErrorMap: Map<LobbyJoinError, Pair<StatusCode, Problem>> = mapOf(
    LobbyJoinError.LobbyNotFound      to (404 to Problem.lobbyNotFound),
    LobbyJoinError.LobbyIsFull        to (409 to Problem.lobbyIsFull),
    LobbyJoinError.UserAlreadyInLobby to (409 to Problem.userAlreadyInLobby),
    LobbyJoinError.LobbyIsNotWaiting  to (409 to Problem.lobbyIsNotWaiting)
)

fun LobbyJoinError.toHttp(): Pair<StatusCode, Problem> =
    joinErrorMap[this] ?: (500 to Problem.internalServerError)


/** ------------------------------LEAVE LOBBY------------------------------------------**/
private val lobbyLeaveErrorMap: Map<LobbyLeaveError, Pair<StatusCode, Problem>> = mapOf(
    LobbyLeaveError.LobbyNotFound     to (404 to Problem.lobbyNotFound),
    LobbyLeaveError.UserIsNotInLobby  to (409 to Problem.userIsNotInLobby)
)

fun LobbyLeaveError.toHttp(): Pair<StatusCode, Problem> =
    lobbyLeaveErrorMap[this] ?: (500 to Problem.internalServerError)

