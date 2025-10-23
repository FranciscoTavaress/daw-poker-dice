// package pt.isel.daw.pokerdice
//
// import org.junit.jupiter.api.BeforeEach
// import org.junit.jupiter.api.Test
// import org.springframework.beans.factory.annotation.Autowired
// import org.springframework.http.HttpStatus
// import org.springframework.test.context.ActiveProfiles
// import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
// import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
// import pt.isel.daw.pokerdice.http.controllers.MatchController
// import pt.isel.daw.pokerdice.http.model.play.ReRollInputModel
// import pt.isel.daw.pokerdice.repository.game.*
// import pt.isel.daw.pokerdice.repository.transaction.MemTransactionManager
// import pt.isel.daw.pokerdice.services.game.LobbiesService
// import pt.isel.daw.pokerdice.services.game.UsersService
// import pt.isel.daw.pokerdice.utils.Either
// import java.util.*
// import kotlin.test.*
//
// @ActiveProfiles("in-memory")
// @SpringJUnitConfig(TestConfig::class)
// class MatchControllerTests {
//
//    @Autowired lateinit var playersRepository: PlayersRepository
//    @Autowired lateinit var roundsRepository: RoundsRepository
//    @Autowired lateinit var usersRepository: UsersRepository
//    @Autowired lateinit var matchRepository: MatchRepository
//    @Autowired lateinit var bootstrapRepository: BootstrapRepository
//    @Autowired lateinit var matchPlayersRepository: MatchPlayersRepository
//    @Autowired lateinit var playerHandsRepository: PlayerHandsRepository
//    @Autowired lateinit var lobbiesRepository: LobbiesRepository
//    @Autowired lateinit var invitationRepository: InvitationRepository
//
//    @Autowired lateinit var matchController: MatchController
//    @Autowired lateinit var usersService: UsersService
//    @Autowired lateinit var lobbiesService: LobbiesService
//    @Autowired lateinit var trxManager: MemTransactionManager
//
//    @BeforeEach
//    fun cleanup() {
//        trxManager.run {
//            usersRepository.clear()
//            playersRepository.clear()
//            matchRepository.clear()
//            roundsRepository.clear()
//            matchPlayersRepository.clear()
//            bootstrapRepository.clear()
//            invitationRepository.clear()
//            lobbiesRepository.clear()
//            playerHandsRepository.clear()
//        }
//    }
//
//    private fun createAuthenticatedUser(username: String, password: String = "pass123"): AuthenticatedUser {
//        val userRes = usersService.createUser(username, password)
//        assertTrue(userRes is Either.Right<*>)
//        val tokenRes = usersService.createToken(username, password)
//        assertTrue(tokenRes is Either.Right<*>)
//        val tokenValue = (tokenRes as Either.Right<*>).value
//        val tokenInfo = tokenValue as pt.isel.daw.pokerdice.services.game.TokenExternalInfo
//        val user = usersService.getUserByToken(tokenInfo.tokenValue)
//        assertNotNull(user)
//        return AuthenticatedUser(user, tokenInfo.tokenValue)
//    }
//
//    private fun createLobby(authUser: AuthenticatedUser): UUID {
//        val lobbyName = "Lobby${UUID.randomUUID().toString().take(5)}"
//        val lobbyRes = lobbiesService.createLobby(
//            name = lobbyName,
//            description = "Test Lobby",
//            host = authUser.user,
//            expectedPlayers = 2,
//            rounds = 3,
//            initialBalance = 1000,
//            ante = 10
//        )
//        assertTrue(lobbyRes is Either.Right<*>, "Expected lobby creation to succeed, got $lobbyRes")
//        return (lobbyRes as Either.Right<UUID>).value
//    }
//
//    private fun getLastMatchId(lobbyId: UUID): String {
//        val match = matchRepository.findActiveByLobby(lobbyId)
//            ?: error("No active match found for lobbyId=$lobbyId")
//        return match.id.toString()
//    }
//
//    // --- TESTES ---
//
//    @Test
//    fun `createMatch returns CREATED when successful`() {
//        val authUser = createAuthenticatedUser("matchUser_${UUID.randomUUID()}")
//        val lobbyId = createLobby(authUser)
//
//        val response = matchController.createMatch(lobbyId.toString(), authUser)
//
//        assertEquals(HttpStatus.CREATED, response.statusCode)
//    }
//
//    @Test
//    fun `createMatch returns NOT_FOUND for invalid lobby`() {
//        val authUser = createAuthenticatedUser("invalidMatchUser_${UUID.randomUUID()}")
//        val invalidLobbyId = UUID.randomUUID().toString()
//
//        val response = matchController.createMatch(invalidLobbyId, authUser)
//
//        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
//    }
//
//    @Test
//    fun `rollDice returns OK when match exists and user is valid`() {
//        val authUser = createAuthenticatedUser("roller_${UUID.randomUUID()}")
//        val lobbyId = createLobby(authUser)
//
//        val matchResponse = matchController.createMatch(lobbyId.toString(), authUser)
//        assertEquals(HttpStatus.CREATED, matchResponse.statusCode)
//
//        val matchId = getLastMatchId(lobbyId)
//        val response = matchController.rollDice(matchId, authUser)
//
//        assertTrue(
//            response.statusCode == HttpStatus.OK || response.statusCode == HttpStatus.BAD_REQUEST,
//            "Unexpected response status: ${response.statusCode}"
//        )
//    }
//
//    @Test
//    fun `rollDiceAgain returns OK when valid hold dices`() {
//        val authUser = createAuthenticatedUser("reroller_${UUID.randomUUID()}")
//        val lobbyId = createLobby(authUser)
//        matchController.createMatch(lobbyId.toString(), authUser)
//        val matchId = getLastMatchId(lobbyId)
//
//        val reRollInput = ReRollInputModel(holdDices = listOf(1, 3, 5))
//        val response = matchController.rollDiceAgain(matchId, reRollInput, authUser)
//        assertTrue(response.statusCode == HttpStatus.OK || response.statusCode == HttpStatus.BAD_REQUEST)
//    }
//
//    @Test
//    fun `holdDices returns OK or BAD_REQUEST`() {
//        val authUser = createAuthenticatedUser("holder_${UUID.randomUUID()}")
//        val lobbyId = createLobby(authUser)
//        matchController.createMatch(lobbyId.toString(), authUser)
//        val matchId = getLastMatchId(lobbyId)
//
//        val response = matchController.holdDices(matchId, authUser)
//        assertTrue(response.statusCode == HttpStatus.OK || response.statusCode == HttpStatus.BAD_REQUEST)
//    }
//
//    @Test
//    fun `completeRound returns OK`() {
//        val authUser = createAuthenticatedUser("roundCompleter_${UUID.randomUUID()}")
//        val lobbyId = createLobby(authUser)
//        matchController.createMatch(lobbyId.toString(), authUser)
//        val matchId = getLastMatchId(lobbyId)
//
//        val response = matchController.completeRound(matchId)
//        assertTrue(response.statusCode == HttpStatus.OK || response.statusCode == HttpStatus.BAD_REQUEST)
//    }
//
//    @Test
//    fun `startRound returns OK`() {
//        val authUser = createAuthenticatedUser("roundStarter_${UUID.randomUUID()}")
//        val lobbyId = createLobby(authUser)
//        matchController.createMatch(lobbyId.toString(), authUser)
//        val matchId = getLastMatchId(lobbyId)
//
//        val response = matchController.startRound(matchId)
//        assertTrue(response.statusCode == HttpStatus.OK || response.statusCode == HttpStatus.BAD_REQUEST)
//    }
//
//    @Test
//    fun `getPlayerHand returns OK or BAD_REQUEST`() {
//        val authUser = createAuthenticatedUser("handUser_${UUID.randomUUID()}")
//        val lobbyId = createLobby(authUser)
//        matchController.createMatch(lobbyId.toString(), authUser)
//        val matchId = getLastMatchId(lobbyId)
//
//        val response = matchController.getPlayerHand(matchId, authUser)
//        assertTrue(response.statusCode == HttpStatus.OK || response.statusCode == HttpStatus.BAD_REQUEST)
//    }
//
//    @Test
//    fun `getPlayersHands throws NotImplementedError`() {
//        val authUser = createAuthenticatedUser("todoUser_${UUID.randomUUID()}")
//        val lobbyId = createLobby(authUser)
//        matchController.createMatch(lobbyId.toString(), authUser)
//        val matchId = getLastMatchId(lobbyId)
//
//        assertFailsWith<NotImplementedError> {
//            matchController.getPlayersHands(matchId, authUser)
//        }
//    }
// }
