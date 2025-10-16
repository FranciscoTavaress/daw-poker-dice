package pt.isel.daw.pokerdice.http.mappers

import org.springframework.http.ResponseEntity

typealias StatusCode = Int

class Problem(type: String) {
    val type = "https://github.com/isel-leic-daw/s2223i-51d-51n-public/tree/main/code/tic-tac-tow-service/docs/problems/$type"

    companion object {
        const val MEDIA_TYPE = "application/problem+json"

        fun response(status: Int, problem: Problem) =
            ResponseEntity.status(status)
                .header("Content-Type", MEDIA_TYPE)
                .body<Any>(problem)

        // problemas
        val internalServerError = Problem("internal-server-error")
        val userAlreadyExists = Problem("user-already-exists")
        val insecurePassword = Problem("insecure-password")
        val userOrPasswordAreInvalid = Problem("user-or-password-are-invalid")
        val invalidRequestContent = Problem("invalid-request-content")
        val lobbyAlreadyExists = Problem("lobby-already-exists")
        val invalidLobbyDescription = Problem("invalid-lobby-description")
        val userAlreadyInLobby = Problem("user-already-in-lobby")
        val lobbyNameAlreadyExists = Problem("lobby-name-already-exists")
        val initialAnteLessThanAnt = Problem("initial-ante-less-than")
        val invalidAnte = Problem("invalid-ante")
        val invalidExpectedPlayers = Problem("invalid-expected-players")
        val invalidInitialBalance = Problem("invalid-initial-balance")
        val invalidRounds = Problem("invalid-rounds")
        val lobbyIsFull = Problem("lobby-is-full")
        val lobbyNotFound = Problem("lobby-not-found")
        val lobbyIsNotWaiting = Problem("lobby-is-not-waiting")
        val userIsNotInLobby = Problem("user-is-not-in-lobby")
        val lobbyClosed = Problem("lobby-closed")
        val lobbyNotFull = Problem("lobby-not-full")
        val userNotHost = Problem("user-not-host")
        val matchNotFound = Problem("match-not-found")
        val matchAlreadyFinished = Problem("match-already-finished")
        val playerNotInMatch = Problem("player-not-in-match")
        val playerEliminated = Problem("player-eliminated")
        val noActiveRound = Problem("no-active-round")
        val notPlayersTurn = Problem("not-players-turn")
        val alreadyUsedThreeTries = Problem("already-used-three-tries")
        val alreadyRolledInitial = Problem("already-rolled-initial")
        val hasNotRolledYet = Problem("has-not-rolled-yet")
        val invalidHoldInput = Problem("invalid-hold-input")
        val matchAlreadyOngoing = Problem("match-already-ongoing")
        val updatingMatchPlayersFailed = Problem("updating-match-players-failed")

    }

}