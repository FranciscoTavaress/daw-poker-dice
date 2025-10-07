package pt.isel

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pt.isel.domain.PasswordValidationInfo
import pt.isel.domain.lobby.LobbyState
import pt.isel.domain.user.User
import pt.isel.repo.RepositoryLobby
import pt.isel.repo.mem.RepositoryLobbyInMem
import kotlin.test.*

class RepositoryLobbyInMem {

    private lateinit var repo: RepositoryLobby

    private val martim = User(1, "Martim", "martim@gmail.pt", PasswordValidationInfo("hash"))
    private val radesh = User(2, "Radesh", "radesh@gmail.pt", PasswordValidationInfo("hash1"))
    private val xico   = User(3, "Xico",   "xico@gmail.pt",   PasswordValidationInfo("hash2"))

    @BeforeEach
    fun setup() {
        repo = RepositoryLobbyInMem()
        repo.clear()
    }

    @Test
    fun `createLobby and findById and findByName`() {
        val lobby = repo.createLobby(
            "LobbyMartim",
            "Sporting CAMPEÃO",
            martim,
            maxPlayers = 3,
            numRounds = 2
        )
        assertEquals(0, lobby.id.value)
        assertEquals(lobby, repo.findById(lobby.id.value))
        assertEquals(lobby, repo.findByName("LobbyMartim"))
    }

    @Test
    fun `joinLobby fills lobby and turns FullLobby`() {
        val lobby = repo.createLobby("Radesh", "Poças", martim, maxPlayers = 3, numRounds = 2)
        repo.joinLobby(lobby.id.value, radesh)
        val afterJoin = repo.joinLobby(lobby.id.value, xico)
        assertEquals(3, afterJoin.currentPlayers.size)
        assertEquals(LobbyState.FullLobby, afterJoin.state)
    }

    @Test
    fun `exitLobby removes non host and keeps state`() {
        val lobby = repo.createLobby("Xico", "Memo Bacano", martim, maxPlayers = 4, numRounds = 1)
        repo.joinLobby(lobby.id.value, radesh)
        repo.exitLobby(lobby.id.value, radesh)
        val found = repo.findById(lobby.id.value)!!
        assertFalse(found.currentPlayers.contains(radesh))
        assertEquals(LobbyState.WaitingForPlayers, found.state)
    }

    @Test
    fun `save replaces lobby by id`() {
        val l = repo.createLobby("Xande", "description", martim, 3, 2)
        val updated = l.copy(description = l.description.copy("SPORTING ALLEZ"))
        repo.save(updated)
        assertEquals("SPORTING ALLEZ", repo.findById(l.id.value)!!.description.value)
    }

    @Test
    fun `clear empties repository`() {
        repo.createLobby("Pedro", "description", martim, 3, 2)
        repo.createLobby("Gui", "description", radesh, 4, 2)
        assertTrue(repo.findAll().isNotEmpty())
        repo.clear()
        assertTrue(repo.findAll().isEmpty())
    }

}
