package pt.isel.daw.pokerdice.http.mappers

import org.springframework.http.ResponseEntity

typealias StatusCode = Int

class Problem(type: String) {
    val type = "https://github.com/isel-leic-daw/s2526i-52d-public/tree/main/code/poker-dice-service/docs/problems/$type"

    companion object {
        const val MEDIA_TYPE = "application/problem+json"

        fun response(
            status: Int,
            problem: Problem,
        ) = ResponseEntity.status(status)
            .header("Content-Type", MEDIA_TYPE)
            .body<Any>(problem)

        /** ------------------------------INTERNAL / AUTH------------------------------------------**/
        val internalServerError = Problem("internal-server-error")
        val userAlreadyExists = Problem("user-already-exists")
        val insecurePassword = Problem("insecure-password")
        val userOrPasswordAreInvalid = Problem("user-or-password-are-invalid")
        val invalidRequestContent = Problem("invalid-request-content")
        val invalidCredentials = Problem("invalid-credentials")
        val userNotFound = Problem("user-not-found")

        /** ------------------------------INVITATION CODE------------------------------------------**/
        val invalidInvitationCode = Problem("invalid-invitation-code")
        val invitationCodeAlreadyUsed = Problem("invitation-code-already-used")
        val invitationCodeExpired = Problem("invitation-code-expired")
        val tokenNotFound = Problem("token-not-found")

        /** ------------------------------LOBBY------------------------------------------**/
        val lobbyAlreadyExists = Problem("lobby-already-exists")
        val lobbyNameAlreadyExists = Problem("lobby-name-already-exists")
        val invalidLobbyDescription = Problem("invalid-lobby-description")
        val userAlreadyInLobby = Problem("user-already-in-lobby")
        val userIsNotInLobby = Problem("user-is-not-in-lobby")
        val lobbyNotFound = Problem("lobby-not-found")
        val lobbyIsFull = Problem("lobby-is-full")
        val lobbyIsNotWaiting = Problem("lobby-is-not-waiting")
        val lobbyClosed = Problem("lobby-closed")
        val lobbyNotFull = Problem("lobby-not-full")
        val userNotHost = Problem("user-not-host")
        val cannotLeaveDuringMatch = Problem("cannot-leave-during-match")

        /** ------------------------------LOBBY CREATION ATTRIBUTES------------------------------------------**/
        val invalidExpectedPlayers = Problem("invalid-expected-players")
        val invalidRounds = Problem("invalid-rounds")
        val invalidAnte = Problem("invalid-ante")
        val invalidInitialBalance = Problem("invalid-initial-balance")
        val initialBalanceLessThanAnt = Problem("initial-balance-less-than-ante")

        /** ------------------------------MATCH------------------------------------------**/
        val matchNotFound = Problem("match-not-found")
        val matchAlreadyFinished = Problem("match-already-finished")
        val matchAlreadyOngoing = Problem("match-already-ongoing")
        val updatingMatchPlayersFailed = Problem("updating-match-players-failed")

        /** ------------------------------PLAYER------------------------------------------**/
        val playerNotInMatch = Problem("player-not-in-match")
        val playerEliminated = Problem("player-eliminated")

        /** ------------------------------TURN / PLAY------------------------------------------**/
        val notPlayersTurn = Problem("not-players-turn")
        val alreadyUsedThreeTries = Problem("already-used-three-tries")
        val alreadyRolledInitial = Problem("already-rolled-initial")
        val hasNotRolledYet = Problem("has-not-rolled-yet")
        val invalidHoldInput = Problem("invalid-hold-input")

        /** ------------------------------ROUND------------------------------------------**/
        val noActiveRound = Problem("no-active-round")
        val roundAlreadyInProgress = Problem("round-already-in-progress")
        val roundAlreadyCompleted = Problem("round-already-completed")
        val notEnoughPlayersToStart = Problem("not-enough-players-to-start")
        val maxRoundsReached = Problem("max-rounds-reached")
        val distributionFailed = Problem("distribution-failed")
    }
}
