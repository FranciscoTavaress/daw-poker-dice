package pt.isel.daw.pokerdice

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.controllers.LobbyController
import pt.isel.daw.pokerdice.http.model.lobby.LobbyInputModel
import pt.isel.daw.pokerdice.http.model.lobby.LobbyOutputModel
import pt.isel.daw.pokerdice.repository.game.BootstrapRepository
import pt.isel.daw.pokerdice.repository.game.InvitationRepository
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import pt.isel.daw.pokerdice.repository.game.MatchPlayersRepository
import pt.isel.daw.pokerdice.repository.game.MatchRepository
import pt.isel.daw.pokerdice.repository.game.PlayerHandsRepository
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import pt.isel.daw.pokerdice.repository.game.RoundsRepository
import pt.isel.daw.pokerdice.repository.game.UsersRepository
import pt.isel.daw.pokerdice.repository.transaction.MemTransactionManager
import pt.isel.daw.pokerdice.services.game.UsersService
import pt.isel.daw.pokerdice.utils.Either
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@ActiveProfiles("in-memory")
@SpringJUnitConfig(TestConfig::class)
class LobbyControllerTests {
    @Autowired lateinit var playersRepository: PlayersRepository

    @Autowired lateinit var roundsRepository: RoundsRepository

    @Autowired lateinit var usersRepository: UsersRepository

    @Autowired lateinit var matchRepository: MatchRepository

    @Autowired lateinit var bootstrapRepository: BootstrapRepository

    @Autowired lateinit var matchPlayersRepository: MatchPlayersRepository

    @Autowired lateinit var playerHandsRepository: PlayerHandsRepository

    @Autowired lateinit var lobbiesRepository: LobbiesRepository

    @Autowired lateinit var invitationRepository: InvitationRepository

    @Autowired lateinit var lobbyController: LobbyController

    @Autowired lateinit var usersService: UsersService

    @Autowired lateinit var trxManager: MemTransactionManager

    @BeforeEach
    fun cleanup() {
        trxManager.run {
            usersRepository.clear()
            playersRepository.clear()
            matchRepository.clear()
            roundsRepository.clear()
            matchPlayersRepository.clear()
            bootstrapRepository.clear()
            bootstrapRepository.clear()
            invitationRepository.clear()
            lobbiesRepository.clear()
            playerHandsRepository.clear()
        }
    }

    private fun createAuthenticatedUser(
        username: String,
        password: String = "password123",
    ): AuthenticatedUser {
        val userResult = usersService.createUser(username, password)
        assertTrue(userResult is Either.Right<*>, "User creation should succeed")
        (userResult as Either.Right<Int>).value

        val tokenResult = usersService.createToken(username, password)
        assertTrue(tokenResult is Either.Right<*>, "Token creation should succeed")
        val tokenInfo = (tokenResult as Either.Right<*>).value

        val tokenValue = (tokenInfo as pt.isel.daw.pokerdice.services.game.TokenExternalInfo).tokenValue
        val user = usersService.getUserByToken(tokenValue)
        assertNotNull(user, "User should be retrievable by token")

        return AuthenticatedUser(user, tokenValue)
    }

    @Test
    fun `createLobby returns created status on success`() {
        val authUser = createAuthenticatedUser("lobbycreator_${UUID.randomUUID()}")
        val input =
            LobbyInputModel(
                name = "Lobby${UUID.randomUUID().toString().take(4)}",
                description = "Test Description",
                expectedPlayers = 4,
                rounds = 5,
                initialBalance = 1000,
                ante = 10,
            )

        val response = lobbyController.createLobby(input, authUser)
        assertEquals(HttpStatus.CREATED, response.statusCode)
    }

    @Test
    fun `joinLobby returns error response for non-existent lobby`() {
        val authUser = createAuthenticatedUser("user1_${UUID.randomUUID()}")
        val nonExistentLobbyId = UUID.randomUUID().toString()

        val response = lobbyController.joinLobby(nonExistentLobbyId, authUser)
        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun `leaveLobby returns error response when user not in lobby`() {
        val authUser = createAuthenticatedUser("user2_${UUID.randomUUID()}")
        val randomLobbyId = UUID.randomUUID().toString()

        val response = lobbyController.leaveLobby(randomLobbyId, authUser)
        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun `getAllLobbies returns ok status with list of lobbies`() {
        val authUser = createAuthenticatedUser("lobbycreator3_${UUID.randomUUID()}")

        val lobby1Input =
            LobbyInputModel(
                name = "LobbyA${UUID.randomUUID().toString().take(3)}",
                description = "Description 1",
                expectedPlayers = 4,
                rounds = 5,
                initialBalance = 1000,
                ante = 10,
            )
        val lobby2Input =
            LobbyInputModel(
                name = "LobbyB${UUID.randomUUID().toString().take(3)}",
                description = "Description 2",
                expectedPlayers = 6,
                rounds = 3,
                initialBalance = 500,
                ante = 5,
            )

        lobbyController.createLobby(lobby1Input, authUser)
        lobbyController.createLobby(lobby2Input, authUser)

        val response = lobbyController.getAllLobbies()

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        val body = response.body as List<*>
        assertTrue(body.isNotEmpty())
        assertIs<LobbyOutputModel>(body[0])
    }

    @Test
    fun `createLobby returns error for invalid player count`() {
        val authUser = createAuthenticatedUser("user3_${UUID.randomUUID()}")
        val input =
            LobbyInputModel(
                name = "Invalid${UUID.randomUUID().toString().take(4)}",
                description = "Test Description",
                expectedPlayers = 1,
                rounds = 5,
                initialBalance = 1000,
                ante = 10,
            )

        val response = lobbyController.createLobby(input, authUser)
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun `createLobby with different authenticated users`() {
        val authUser1 = createAuthenticatedUser("user4_${UUID.randomUUID()}")
        val authUser2 = createAuthenticatedUser("user5_${UUID.randomUUID()}")

        val baseInput =
            LobbyInputModel(
                name = "Lobby${UUID.randomUUID().toString().take(4)}",
                description = "Test Description",
                expectedPlayers = 4,
                rounds = 5,
                initialBalance = 1000,
                ante = 10,
            )

        val response1 = lobbyController.createLobby(baseInput.copy(name = "LobbyA${UUID.randomUUID().toString().take(4)}"), authUser1)
        val response2 = lobbyController.createLobby(baseInput.copy(name = "LobbyB${UUID.randomUUID().toString().take(4)}"), authUser2)

        assertEquals(HttpStatus.CREATED, response1.statusCode)
        assertEquals(HttpStatus.CREATED, response2.statusCode)
    }

    @Test
    fun `createLobby returns error for duplicate lobby name`() {
        val authUser = createAuthenticatedUser("user6_${UUID.randomUUID()}")
        val lobbyName = "Lobby${UUID.randomUUID().toString().take(4)}"
        val input =
            LobbyInputModel(
                name = lobbyName,
                description = "Test Description",
                expectedPlayers = 4,
                rounds = 5,
                initialBalance = 1000,
                ante = 10,
            )

        val firstResponse = lobbyController.createLobby(input, authUser)
        assertEquals(HttpStatus.CREATED, firstResponse.statusCode)

        val secondResponse = lobbyController.createLobby(input, authUser)
        assertEquals(HttpStatus.CONFLICT, secondResponse.statusCode)
    }
}
