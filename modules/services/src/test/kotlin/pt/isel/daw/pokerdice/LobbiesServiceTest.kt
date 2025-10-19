package pt.isel.daw.pokerdice

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.users.PasswordValidationInfo
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.LobbiesRepository
import pt.isel.daw.pokerdice.services.LobbiesService
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.Success
import java.util.*

@SpringBootTest
@ActiveProfiles("In-Memory")
@Transactional // criar um bean que me permita configurar o transaction para usar em JDBI
open class LobbiesServiceTests(
    @Autowired private val lobbiesService: LobbiesService,
    @Autowired private val lobbiesRepository: LobbiesRepository
) {

    @Test
    fun `createLobby should create a lobby successfully`() {
        val user = User(
            id = 1,
            username = "Martim",
            passwordValidation = PasswordValidationInfo("sporting")
        )
        val result = lobbiesService.createLobby(
            name = "Xico",
            description = "Radesh",
            host = user,
            expectedPlayers = 4,
            rounds = 3,
            initialBalance = 1000,
            ante = 50
        )
        assertTrue(result is Success<UUID>)
        val lobbyId = (result as Success<UUID>).value
        val lobby = lobbiesRepository.findLobbyByUUID(lobbyId)
        assertNotNull(lobby)
        assertEquals("Xico", lobby!!.name.value)
    }

    @Test
    fun `join should allow user to join and update lobby state`() {
        val host = User(1, "host", PasswordValidationInfo("secret"))
        val player = User(2, "player", PasswordValidationInfo("pw"))
        val lobbyId = (lobbiesService.createLobby(
            "LobbyJoin",
            "desc",
            host,
            2,
            1,
            1000,
            50
        ) as Success<UUID>).value

        val result = lobbiesService.join(lobbyId, player)
        assertTrue(result is Success<UUID>)

        // cmo so há 2 vagas, depois do 2jogador entrar deve ficar "full"
        val lobby = lobbiesRepository.findLobbyByUUID(lobbyId)
        assertEquals(Lobby.LobbyState.Full, lobby!!.state)
    }

    @Test
    fun `leaveLobby should close lobby when host leaves`() {
        val host = User(1, "host", PasswordValidationInfo("secret"))
        val lobbyId = (lobbiesService.createLobby(
            "LobbyLeave",
            "desc",
            host,
            3,
            1,
            1000,
            50
        ) as Success<UUID>).value

        val result = lobbiesService.leaveLobby(lobbyId, host)
        assertTrue(result is Success<UUID>)

        val lobby = lobbiesRepository.findLobbyByUUID(lobbyId)
        assertEquals(Lobby.LobbyState.IsClosed, lobby!!.state)
    }
}
