package pt.isel.daw.pokerdice

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.domain.users.UsersDomain
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.services.errors.MatchError
import pt.isel.daw.pokerdice.services.game.MatchService
import pt.isel.daw.pokerdice.utils.Either
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.fail

@SpringJUnitConfig(TestConfig::class)
class MatchServiceTest {
    @Autowired
    private lateinit var matchService: MatchService

    @Autowired
    private lateinit var trxManager: TransactionManager

    @Autowired
    private lateinit var usersDomain: UsersDomain

    private lateinit var userHost: User
    private lateinit var userGuest: User
    private lateinit var lobbyId: UUID

    @BeforeEach
    fun setup() {
        trxManager.run { tx ->
            val usersRepo = tx.usersRepository
            val lobbyRepo = tx.lobbiesRepository
            val playersRepo = tx.playersRepository

            val passInfo1 = usersDomain.createPasswordValidationInformation("daww")
            val passInfo2 = usersDomain.createPasswordValidationInformation("daww")

            val id1 = usersRepo.storeUser("Host", passInfo1)
            val id2 = usersRepo.storeUser("Guest", passInfo2)

            userHost = User(id1, "Host", passInfo1)
            userGuest = User(id2, "Guest", passInfo2)

            lobbyId =
                lobbyRepo.createLobby(
                    name = "TestLobby",
                    description = "Lobby para testes",
                    host = userHost,
                    expectedPlayers = 2,
                    rounds = 5,
                    initialBalance = 100,
                    ante = 10,
                )

            playersRepo.createPlayer(userHost.id, lobbyId, balance = 100)
            playersRepo.createPlayer(userGuest.id, lobbyId, balance = 100)
            lobbyRepo.updateLobbyState(lobbyId, Lobby.LobbyState.Full)
        }
    }

    private fun unwrapRight(result: Either<*, *>): Any? {
        return when (result) {
            is Either.Right -> result.value
            is Either.Left -> fail("Esperava sucesso mas obtive erro: ${result.value}")
        }
    }

    @Test
    fun `createMatch should succeed when lobby is full and host creates match`() {
        val result = matchService.createMatch(userHost, lobbyId)
        assertIs<Either.Right<*>>(result)
        val matchId = unwrapRight(result) as UUID
        assertNotNull(matchId)
    }

    @Test
    fun `createMatch should fail if non-host tries to start match`() {
        val result = matchService.createMatch(userGuest, lobbyId)
        assertIs<Either.Left<*>>(result)
        assertEquals(MatchError.UserNotHost, result.value)
    }

    @Test
    fun `startRound should fail if no match exists`() {
        val fakeMatchId = UUID.randomUUID()
        val result = matchService.startRound(fakeMatchId)
        assertIs<Either.Left<*>>(result)
        assertEquals(MatchError.MatchNotFound, result.value)
    }

    @Test
    fun `startRound should succeed with two active players`() {
        val matchResult = matchService.createMatch(userHost, lobbyId)
        val matchId = unwrapRight(matchResult) as UUID

        val result = matchService.startRound(matchId)
        assertIs<Either.Right<*>>(result)
    }

    @Test
    fun `play should fail if player has not started a round`() {
        val matchResult = matchService.createMatch(userHost, lobbyId)
        val matchId = unwrapRight(matchResult) as UUID

        val result = matchService.play(matchId, userHost, emptyList())
        assertIs<Either.Left<*>>(result)
    }

    @Test
    fun `getPlayerHand should return failure if no active round`() {
        val matchResult = matchService.createMatch(userHost, lobbyId)
        val matchId = unwrapRight(matchResult) as UUID

        val result = matchService.getPlayerHand(matchId, userHost)
        assertIs<Either.Left<*>>(result)
        assertEquals(MatchError.NoActiveRound, result.value)
    }

    @Test
    fun `completeRound should fail if no active round`() {
        val matchResult = matchService.createMatch(userHost, lobbyId)
        val matchId = unwrapRight(matchResult) as UUID

        val result = matchService.completeRound(matchId)
        assertIs<Either.Left<*>>(result)
        assertEquals(MatchError.NoActiveRound, result.value)
    }

//    @Test
//    fun `revoke turn should end play successfully if everyone played`() {
//        val matchResult = matchService.createMatch(userHost, lobbyId)
//        val matchId = unwrapRight(matchResult) as UUID
//
//        // iniciar ronda
//        val roundStartResult = matchService.startRound(matchId)
//        unwrapRight(roundStartResult) // garante que não falhou
//
//        // primeiro jogador joga
//        val playResult = matchService.play(matchId, userHost, emptyList())
//        assertIs<Either.Right<*>>(playResult)
//
//        // terminar jogada
//        val endResult = matchService.endPlay(matchId, userHost)
//        assertIs<Either.Right<*>>(endResult)
//    }
}
