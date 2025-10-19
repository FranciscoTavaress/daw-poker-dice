package pt.isel.daw.pokerdice.http.mappers

import pt.isel.daw.pokerdice.services.verification.errors.MatchError

private val matchErrorMap: Map<MatchError, Problem> =
    mapOf(
        /** ------------------------------GENERIC------------------------------------------**/
        MatchError.MatchNotFound to Problem.matchNotFound,
        MatchError.PlayerNotInThisMatch to Problem.playerNotInMatch,
        MatchError.PlayerEliminated to Problem.playerEliminated,
        MatchError.NoActiveRound to Problem.noActiveRound,
        MatchError.MatchAlreadyFinished to Problem.matchAlreadyFinished,
        /** ------------------------------PLAY / HAND------------------------------------------**/
        MatchError.NotPlayerTurn to Problem.notPlayersTurn,
        MatchError.HasNotRolledYet to Problem.hasNotRolledYet,
        MatchError.AlreadyRolledDice to Problem.alreadyRolledInitial,
        MatchError.AlreadyUsedThreeTries to Problem.alreadyUsedThreeTries,
        MatchError.InvalidHoldDiceInput to Problem.invalidHoldInput,
        /** ------------------------------BEGIN ROUND------------------------------------------**/
        MatchError.NotEnoughPlayersToStart to Problem.notEnoughPlayersToStart,
        MatchError.RoundAlreadyInProgress to Problem.roundAlreadyInProgress,
        MatchError.MaxRoundsReached to Problem.maxRoundsReached,
        /** ------------------------------CLOSE ROUND------------------------------------------**/
        MatchError.RoundAlreadyCompleted to Problem.roundAlreadyCompleted,
        MatchError.DistributingPrize to Problem.distributionFailed,
        /** ------------------------------CREATION------------------------------------------**/
        MatchError.LobbyNotFound to Problem.lobbyNotFound,
        MatchError.UserNotInLobby to Problem.userIsNotInLobby,
        MatchError.UserNotHost to Problem.userNotHost,
        MatchError.LobbyNotFull to Problem.lobbyNotFull,
        MatchError.LobbyClosed to Problem.lobbyClosed,
        MatchError.MatchAlreadyOngoing to Problem.matchAlreadyOngoing,
        MatchError.UpdatingMatchPlayers to Problem.updatingMatchPlayersFailed,
    )

/**
 * Converte um MatchError no par (status, Problem)
 */
fun MatchError.toHttp(): Pair<Int, Problem> = this.status to (matchErrorMap[this] ?: Problem.internalServerError)
