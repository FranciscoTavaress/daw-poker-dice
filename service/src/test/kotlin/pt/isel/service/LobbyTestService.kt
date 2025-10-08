package pt.isel.service


import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pt.isel.domain.PasswordValidationInfo
import pt.isel.domain.lobby.LobbyState
import pt.isel.domain.user.User
import pt.isel.repo.mem.RepositoryLobbyInMem
import kotlin.test.*

class LobbyTestService {

    private lateinit var repo: RepositoryLobbyInMem
    private lateinit var service: LobbyService

    private val martim = User(1, "Martim", "martim@gmail.pt", PasswordValidationInfo("hash"))
    private val radesh = User(2, "Radesh", "radesh@gamil.pt", PasswordValidationInfo("hash1"))
    private val xico = User(3, "Xico", "xico@gmail.pt", PasswordValidationInfo("hash2"))

    @BeforeEach
    fun setup() {
        repo = RepositoryLobbyInMem()
        repo.clear()
        service = LobbyService(repo)
    }

    @Test
    fun `createLobby creates lobby correctly`() {
        val result = service.createLobby("Lobby1", "descricao", martim, 3, 2)
        assertTrue(result is Either.Right)
        val lobby = result.value
        assertEquals("Lobby1", lobby.name.value)
        assertEquals(martim.id, lobby.host.id)
        assertEquals(LobbyState.WaitingForPlayers, lobby.state)
    }

    @Test
    fun `createLobby failure if user is already on lobby`() {
        service.createLobby("Xico", "SPORTING", martim, 3, 2)
        val result = service.createLobby("Pedro", "SPORTING", martim, 3, 2)
        assertTrue(result is Either.Left)
        assertEquals(LobbyError.UserAlreadyInLobby,result.value)
    }

    @Test
    fun `joinLobby adds a new user correctly`() {
        val lobby = (service.createLobby("Martim", "SPORTING", martim, 3, 2) as Either.Right).value
        val result = service.joinLobby(lobby.id.value, radesh)
        assertTrue(result is Either.Right)
        val joinedLobby = result.value
        assertTrue(joinedLobby.currentPlayers.any { it.id == radesh.id })
    }

    @Test
    fun `joinLobby failure if lobby is full`() {
        val lobby = (service.createLobby("Radesh", "SCP", martim, 2, 1) as Either.Right).value
        service.joinLobby(lobby.id.value, radesh)
        val result = service.joinLobby(lobby.id.value, xico)
        assertTrue(result is Either.Left)
        assertEquals(LobbyError.LobbyIsFull, result.value)
    }

    @Test
    fun `exitLobby removes a user correctly`() {
        val lobby = (service.createLobby("Martim", "Sporting", martim, 3, 2) as Either.Right).value
        service.joinLobby(lobby.id.value, radesh)
        val found = repo.findById(lobby.id.value)
        assertFalse(found!!.currentPlayers.contains(radesh))
    }

}
