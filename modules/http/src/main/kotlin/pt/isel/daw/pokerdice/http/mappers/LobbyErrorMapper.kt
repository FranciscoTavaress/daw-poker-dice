package pt.isel.daw.pokerdice.http.mappers

import pt.isel.daw.pokerdice.services.verification.errors.LobbyError



private val lobbyErrorMap: Map<LobbyError, Problem> = mapOf(
    /** ------------------------------CREATION------------------------------------------**/
    LobbyError.LobbyAlreadyExists         to Problem.lobbyAlreadyExists,
    LobbyError.LobbyNameAlreadyExists     to Problem.lobbyNameAlreadyExists,
    LobbyError.UserAlreadyInLobby         to Problem.userAlreadyInLobby,
    LobbyError.InvalidLobbyAttributes     to Problem.invalidRequestContent,
    LobbyError.InvalidLobbyDescription    to Problem.invalidLobbyDescription,
    LobbyError.InvalidExpectedPlayers     to Problem.invalidExpectedPlayers,
    LobbyError.InvalidRounds              to Problem.invalidRounds,
    LobbyError.InvalidAnte                to Problem.invalidAnte,
    LobbyError.InvalidInitialBalance      to Problem.invalidInitialBalance,
    LobbyError.InitialBalanceLessThanAnte to Problem.initialAnteLessThanAnt,

    /** ------------------------------JOIN------------------------------------------**/
    LobbyError.LobbyNotFound          to Problem.lobbyNotFound,
    LobbyError.LobbyIsFull            to Problem.lobbyIsFull,
    LobbyError.LobbyIsNotWaiting      to Problem.lobbyIsNotWaiting,
    LobbyError.UserAlreadyInLobbyJoin to Problem.userAlreadyInLobby,

    /** ------------------------------LEAVE------------------------------------------**/
    LobbyError.LobbyNotFoundLeave to Problem.lobbyNotFound,
    LobbyError.UserIsNotInLobby   to Problem.userIsNotInLobby
)

/**
 * Converte um LobbyError no par (status, Problem)
 */
fun LobbyError.toHttp(): Pair<Int, Problem> =
    this.status to (lobbyErrorMap[this] ?: Problem.internalServerError)

