package pt.isel.daw.pokerdice.http.model

import org.springframework.http.ResponseEntity
import java.net.URI

class Problem(type: String) {
    val type = "https://github.com/isel-leic-daw/s2223i-51d-51n-public/tree/main/code/tic-tac-tow-service/docs/problems/$type"

    companion object {
        const val MEDIA_TYPE = "application/problem+json"

        fun response(status: Int, problem: Problem) =
            ResponseEntity.status(status)
                .header("Content-Type", MEDIA_TYPE)
                .body<Any>(problem)

        // problemas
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

    }

}
