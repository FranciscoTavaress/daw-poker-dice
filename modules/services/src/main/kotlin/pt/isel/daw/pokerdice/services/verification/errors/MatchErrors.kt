package pt.isel.daw.pokerdice.services.verification.errors

sealed class MatchError(
    val code: String,
    val category: Category,
    val status: Int,
) {
    enum class Category { PLAY, HAND, BEGIN_ROUND, CLOSE_ROUND, CREATION, GENERIC }

    /** ------------------------------GENERIC------------------------------------------**/
    data object MatchNotFound : MatchError("MATCH_NOT_FOUND", Category.GENERIC, 404)

    data object PlayerNotInThisMatch : MatchError("PLAYER_NOT_IN_MATCH", Category.GENERIC, 403)

    data object PlayerEliminated : MatchError("PLAYER_ELIMINATED", Category.GENERIC, 409)

    data object NoActiveRound : MatchError("NO_ACTIVE_ROUND", Category.GENERIC, 409)

    data object MatchAlreadyFinished : MatchError("MATCH_ALREADY_FINISHED", Category.GENERIC, 409)

    /** ------------------------------PLAY / HAND------------------------------------------**/
    data object NotPlayerTurn : MatchError("NOT_PLAYER_TURN", Category.PLAY, 403)

    data object HasNotRolledYet : MatchError("HAS_NOT_ROLLED_YET", Category.HAND, 409)

    data object AlreadyRolledDice : MatchError("ALREADY_ROLLED_DICE", Category.PLAY, 409)

    data object AlreadyUsedThreeTries : MatchError("ALREADY_USED_THREE_TRIES", Category.PLAY, 409)

    data object InvalidHoldDiceInput : MatchError("INVALID_HOLD_INPUT", Category.PLAY, 400)

    /** ------------------------------BEGIN ROUND------------------------------------------**/
    data object NotEnoughPlayersToStart : MatchError("NOT_ENOUGH_PLAYERS", Category.BEGIN_ROUND, 409)

    data object RoundAlreadyInProgress : MatchError("ROUND_IN_PROGRESS", Category.BEGIN_ROUND, 409)

    data object MaxRoundsReached : MatchError("MAX_ROUNDS_REACHED", Category.BEGIN_ROUND, 409)

    data object NotEnoughActivePlayers : MatchError("NOT_ENOUGH_ACTIVE_PLAYERS", Category.BEGIN_ROUND, 409)

    data object HasReachedRoundsLimit : MatchError("HAS_REACHED_ROUNDS_LIMIT", Category.BEGIN_ROUND, 409)

    data object CreatingRound : MatchError("CREATING_ROUND", Category.BEGIN_ROUND, 500)

    data object UpdatingMatch : MatchError("UPDATING_MATCH", Category.BEGIN_ROUND, 500)

    /** ------------------------------CLOSE ROUND------------------------------------------**/
    data object RoundAlreadyCompleted : MatchError("ROUND_ALREADY_COMPLETED", Category.CLOSE_ROUND, 409)

    data object DistributingPrize : MatchError("DISTRIBUTION_FAILED", Category.CLOSE_ROUND, 500)

    data object MissingFinalHands : MatchError("MISSING_FINAL_HANDS", Category.CLOSE_ROUND, 500)

    /** ------------------------------CREATION------------------------------------------**/
    data object LobbyNotFound : MatchError("LOBBY_NOT_FOUND", Category.CREATION, 404)

    data object UserNotInLobby : MatchError("USER_NOT_IN_LOBBY", Category.CREATION, 403)

    data object UserNotHost : MatchError("USER_NOT_HOST", Category.CREATION, 403)

    data object LobbyNotFull : MatchError("LOBBY_NOT_FULL", Category.CREATION, 409)

    data object LobbyClosed : MatchError("LOBBY_CLOSED", Category.CREATION, 409)

    data object MatchAlreadyOngoing : MatchError("MATCH_ALREADY_ONGOING", Category.CREATION, 409)

    data object UpdatingMatchPlayers : MatchError("UPDATING_MATCH_PLAYERS", Category.CREATION, 500)
}

private fun testMatchError(le: MatchError) {
    val a = le.code
    val b = le.status
    val c = le.category
    println("$a $b $c")
}

fun main() {
    testMatchError(MatchError.MatchAlreadyOngoing)
}
