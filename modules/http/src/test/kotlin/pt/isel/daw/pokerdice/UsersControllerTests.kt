package pt.isel.daw.pokerdice

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
import pt.isel.daw.pokerdice.http.controllers.UsersController
import pt.isel.daw.pokerdice.http.model.user.UserCreateInputModel
import pt.isel.daw.pokerdice.http.model.user.UserCreateTokenInputModel
import pt.isel.daw.pokerdice.http.model.user.UserHomeOutputModel
import pt.isel.daw.pokerdice.http.model.user.UserTokenCreateOutputModel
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
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@ActiveProfiles("in-memory")
@SpringJUnitConfig(TestConfig::class)
class UsersControllerTests {
    @Autowired
    private lateinit var playersRepository: PlayersRepository

    @Autowired
    private lateinit var roundsRepository: RoundsRepository

    @Autowired
    private lateinit var usersRepository: UsersRepository

    @Autowired
    private lateinit var matchRepository: MatchRepository

    @Autowired
    private lateinit var bootstrapRepository: BootstrapRepository

    @Autowired
    private lateinit var matchPlayersRepository: MatchPlayersRepository

    @Autowired
    private lateinit var playerHandsRepository: PlayerHandsRepository

    @Autowired
    private lateinit var lobbiesRepository: LobbiesRepository

    @Autowired
    private lateinit var invitationRepository: InvitationRepository

    @Autowired
    private lateinit var usersController: UsersController

    @Autowired
    private lateinit var usersService: UsersService

    @Autowired
    private lateinit var trxManager: MemTransactionManager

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
        val userRes = usersService.createUser(username, password)
        assertTrue(userRes is Either.Right<*>)
        val tokenRes = usersService.createToken(username, password)
        assertTrue(tokenRes is Either.Right<*>)
        val tokenValue = (tokenRes as Either.Right<*>).value
        val tokenInfo = tokenValue as pt.isel.daw.pokerdice.services.game.TokenExternalInfo
        val user = usersService.getUserByToken(tokenInfo.tokenValue)
        assertNotNull(user)
        return AuthenticatedUser(user, tokenInfo.tokenValue)
    }

    @Test
    fun `create user returns 201 when successful`() {
        val input =
            UserCreateInputModel(
                username = "user_${System.currentTimeMillis()}",
                password = "StrongPass123",
            )
        val response = usersController.create(input)

        assertEquals(HttpStatus.CREATED, response.statusCode)
        assertTrue(response.headers.containsKey("Location"))
    }

    @Test
    fun `create user returns 400 when username already exists`() {
        val username = "duplicateUser_${System.currentTimeMillis()}"
        val password = "StrongPass123"

        // Cria primeiro
        usersController.create(UserCreateInputModel(username, password))

        // Tenta criar novamente
        val response = usersController.create(UserCreateInputModel(username, password))

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun `create token returns 200 and valid token when credentials are correct`() {
        val username = "tokenUser_${System.currentTimeMillis()}"
        val password = "Password123"
        usersController.create(UserCreateInputModel(username, password))

        val tokenResponse = usersController.token(UserCreateTokenInputModel(username, password))

        assertEquals(HttpStatus.OK, tokenResponse.statusCode)
        val body = tokenResponse.body as UserTokenCreateOutputModel
        assertTrue(body.token.isNotBlank())
    }

    @Test
    fun `create token returns 400 when credentials are invalid`() {
        val username = "invalidUser_${System.currentTimeMillis()}"
        val password = "Password123"
        usersController.create(UserCreateInputModel(username, password))

        val response = usersController.token(UserCreateTokenInputModel(username, "wrongPassword"))

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun `logout revokes user token`() {
        val authUser = createAuthenticatedUser("logoutUser_${System.currentTimeMillis()}")
        usersController.logout(authUser)

        val userAfterLogout = usersService.getUserByToken(authUser.token)
        assertNull(userAfterLogout, "User token should be revoked after logout")
    }

    @Test
    fun `get user home returns correct user data`() {
        val authUser = createAuthenticatedUser("homeUser_${System.currentTimeMillis()}")
        val response = usersController.getUserHome(authUser)

        assertEquals(authUser.user.id, response.id)
        assertEquals(authUser.user.username, response.username)
    }

    @Test
    fun `get all users returns list including created users`() {
        val user1 = "allUser1_${System.currentTimeMillis()}"
        val user2 = "allUser2_${System.currentTimeMillis()}"
        usersController.create(UserCreateInputModel(user1, "Password123"))
        usersController.create(UserCreateInputModel(user2, "Password123"))

        val response = usersController.getAll()

        assertTrue(response.isNotEmpty())
        assertIs<List<UserHomeOutputModel>>(response)
        assertTrue(response.any { it.username == user1 })
        assertTrue(response.any { it.username == user2 })
    }
}
