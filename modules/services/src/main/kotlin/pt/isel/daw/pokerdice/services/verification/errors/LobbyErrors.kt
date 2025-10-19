package pt.isel.daw.pokerdice.services.verification.errors

sealed class LobbyError(
    val code: String,
    val category: Category,
    val status: Int,
) {
    enum class Category { CREATION, JOIN, LEAVE }

    /** ------------------------------CREATION------------------------------------------**/
    data object LobbyAlreadyExists : LobbyError("LOBBY_ALREADY_EXISTS", Category.CREATION, 409)

    data object LobbyNameAlreadyExists : LobbyError("LOBBY_NAME_ALREADY_EXISTS", Category.CREATION, 409)

    data object InvalidLobbyAttributes : LobbyError("INVALID_LOBBY_ATTRIBUTES", Category.CREATION, 400)

    data object InvalidLobbyDescription : LobbyError("INVALID_LOBBY_DESCRIPTION", Category.CREATION, 400)

    data object UserAlreadyInLobby : LobbyError("USER_ALREADY_IN_LOBBY", Category.CREATION, 409)

    data object InvalidExpectedPlayers : LobbyError("INVALID_EXPECTED_PLAYERS", Category.CREATION, 400)

    data object InvalidRounds : LobbyError("INVALID_ROUNDS", Category.CREATION, 400)

    data object InvalidAnte : LobbyError("INVALID_ANTE", Category.CREATION, 400)

    data object InvalidInitialBalance : LobbyError("INVALID_INITIAL_BALANCE", Category.CREATION, 400)

    data object InitialBalanceLessThanAnte : LobbyError("INITIAL_BALANCE_LESS_THAN_ANTE", Category.CREATION, 400)

    /** ------------------------------JOIN------------------------------------------**/
    data object UserAlreadyInLobbyJoin : LobbyError("USER_ALREADY_IN_LOBBY", Category.JOIN, 409)

    data object LobbyIsFull : LobbyError("LOBBY_IS_FULL", Category.JOIN, 409)

    data object LobbyNotFound : LobbyError("LOBBY_NOT_FOUND", Category.JOIN, 404)

    data object LobbyIsNotWaiting : LobbyError("LOBBY_IS_NOT_WAITING", Category.JOIN, 409)

    /** ------------------------------LEAVE------------------------------------------**/
    data object LobbyNotFoundLeave : LobbyError("LOBBY_NOT_FOUND", Category.LEAVE, 404)

    data object UserIsNotInLobby : LobbyError("USER_IS_NOT_IN_LOBBY", Category.LEAVE, 403)

    data object CannotLeaveDuringMatch : LobbyError("CANNOT_LEAVE_DURING_MATCH", Category.LEAVE, 403)
}

private fun testLobbyError(le: LobbyError) {
    val a = le.code
    val b = le.status
    val c = le.category
    println("$a $b $c")
}

fun main() {
    testLobbyError(LobbyError.LobbyAlreadyExists)
}
