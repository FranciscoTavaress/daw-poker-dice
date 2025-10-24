package pt.isel.daw.pokerdice

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.repository.memory.MemPlayersRepository
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MemPlayersRepositoryTest {
    private lateinit var repo: MemPlayersRepository
    private lateinit var players: MutableList<Player>
    private lateinit var matchPlayers: MutableList<MatchPlayers>

    private val lobbyId = UUID.randomUUID()
    private val matchId = UUID.randomUUID()

    @BeforeEach
    fun setup() {
        players = mutableListOf()
        matchPlayers = mutableListOf()
        repo = MemPlayersRepository(players, matchPlayers)
    }

    @Test
    fun `createPlayer adds player with correct data`() {
        val playerId = repo.createPlayer(1, lobbyId, 500)
        val player = players.find { it.id == playerId }
        assertNotNull(player)
        assertEquals(1, player.userId)
        assertEquals(lobbyId, player.lobbyId)
        assertEquals(500, player.balance)
        assertEquals(Player.PlayerState.WaitingInLobby, player.state)
        assertEquals(Player.GameState.NotInGame, player.gameState)
    }

    @Test
    fun `isPlayerInAnyLobby returns true only for active players`() {
        repo.createPlayer(1, lobbyId, 100)
        assertTrue(repo.isPlayerInAnyLobby(1))
        repo.leaveLobby(1, lobbyId)
        assertFalse(repo.isPlayerInAnyLobby(1))
    }

    @Test
    fun `isPlayerInThisLobby checks by lobby`() {
        repo.createPlayer(2, lobbyId, 200)
        val otherLobby = UUID.randomUUID()
        assertTrue(repo.isPlayerInThisLobby(2, lobbyId))
        assertFalse(repo.isPlayerInThisLobby(2, otherLobby))
    }

    @Test
    fun `countPlayersInLobby counts only waiting or active players`() {
        repo.createPlayer(1, lobbyId, 100)
        repo.createPlayer(2, lobbyId, 100)
        assertEquals(2, repo.countPlayersInLobby(lobbyId))
        repo.leaveLobby(1, lobbyId)
        assertEquals(1, repo.countPlayersInLobby(lobbyId))
    }

    @Test
    fun `markPlayersAsPlaying updates state and gameState`() {
        val id1 = repo.createPlayer(1, lobbyId, 500)
        val id2 = repo.createPlayer(2, lobbyId, 500)
        repo.markPlayersAsPlaying(lobbyId)
        val p1 = players.find { it.id == id1 }!!
        val p2 = players.find { it.id == id2 }!!
        assertEquals(Player.PlayerState.CurrentlyPlaying, p1.state)
        assertEquals(Player.GameState.WaitingForRound, p2.gameState)
    }

    @Test
    fun `updatePlayerBalance increases or decreases balance`() {
        val id = repo.createPlayer(1, lobbyId, 100)
        repo.updatePlayerBalance(id, +50)
        assertEquals(150, players.find { it.id == id }!!.balance)
        repo.updatePlayerBalance(id, -30)
        assertEquals(120, players.find { it.id == id }!!.balance)
    }

    @Test
    fun `updatePlayerState changes the player's GameState`() {
        val id = repo.createPlayer(1, lobbyId, 100)
        repo.updatePlayerState(id, Player.GameState.WaitingForRound)
        assertEquals(Player.GameState.WaitingForRound, players.find { it.id == id }!!.gameState)
    }

    @Test
    fun `setAllGameState changes all active players of given match`() {
        val p1 = repo.createPlayer(1, lobbyId, 100)
        val p2 = repo.createPlayer(2, lobbyId, 100)
        matchPlayers.add(MatchPlayers(matchId, p1, seatNumber = 1, isActive = true))
        matchPlayers.add(MatchPlayers(matchId, p2, seatNumber = 2, isActive = false))
        repo.setAllGameState(matchId, Player.GameState.WaitingForRound)
        assertEquals(Player.GameState.WaitingForRound, players.find { it.id == p1 }!!.gameState)
        assertEquals(Player.GameState.NotInGame, players.find { it.id == p2 }!!.gameState)
    }

    @Test
    fun `refundAnte adds ante back to all active players`() {
        val p1 = repo.createPlayer(1, lobbyId, 100)
        val p2 = repo.createPlayer(2, lobbyId, 50)
        matchPlayers.add(MatchPlayers(matchId, p1, 1, true))
        matchPlayers.add(MatchPlayers(matchId, p2, 2, false))
        repo.refundAnte(matchId, 10)
        assertEquals(110, players.find { it.id == p1 }!!.balance)
        assertEquals(50, players.find { it.id == p2 }!!.balance)
    }

    @Test
    fun `getActivePlayersOrdered returns ordered list by seat`() {
        val p1 = repo.createPlayer(1, lobbyId, 200)
        val p2 = repo.createPlayer(2, lobbyId, 300)
        matchPlayers.add(MatchPlayers(matchId, p1, seatNumber = 2, isActive = true))
        matchPlayers.add(MatchPlayers(matchId, p2, seatNumber = 1, isActive = true))
        val list = repo.getActivePlayersOrdered(matchId)
        assertEquals(listOf(ActivePlayerMatch(p2, 1, 300), ActivePlayerMatch(p1, 2, 200)), list)
    }

    @Test
    fun `excludePlayers marks selected players as Excluded`() {
        val p1 = repo.createPlayer(1, lobbyId, 100)
        val p2 = repo.createPlayer(2, lobbyId, 100)
        matchPlayers.add(MatchPlayers(matchId, p1, 1, true))
        matchPlayers.add(MatchPlayers(matchId, p2, 2, true))
        repo.excludePlayers(matchId, listOf(p1))
        assertEquals(Player.GameState.Excluded, players.find { it.id == p1 }!!.gameState)
        assertEquals(Player.GameState.NotInGame, players.find { it.id == p2 }!!.gameState)
    }

    @Test
    fun `debitBalances subtracts ante only from active players`() {
        val p1 = repo.createPlayer(1, lobbyId, 100)
        val p2 = repo.createPlayer(2, lobbyId, 100)
        matchPlayers.add(MatchPlayers(matchId, p1, 1, true))
        matchPlayers.add(MatchPlayers(matchId, p2, 2, false))
        repo.debitBalances(matchId, listOf(p1, p2), 10)
        assertEquals(90, players.find { it.id == p1 }!!.balance)
        assertEquals(100, players.find { it.id == p2 }!!.balance)
    }

    @Test
    fun `resetPlayerStates resets all players of a lobby`() {
        val p1 = repo.createPlayer(1, lobbyId, 100)
        val p2 = repo.createPlayer(2, lobbyId, 100)
        repo.updatePlayerState(p1, Player.GameState.WaitingForRound)
        repo.updatePlayerState(p2, Player.GameState.Excluded)
        repo.resetPlayerStates(lobbyId)
        val all = players.filter { it.lobbyId == lobbyId }
        assertTrue(all.all { it.state == Player.PlayerState.WaitingInLobby })
        assertTrue(all.all { it.gameState == Player.GameState.NotInGame })
    }

    @Test
    fun `clear removes all players and matchPlayers`() {
        repo.createPlayer(1, lobbyId, 100)
        matchPlayers.add(MatchPlayers(matchId, 1, 1, true))
        repo.clear()
        assertTrue(players.isEmpty())
        assertTrue(matchPlayers.isEmpty())
    }

    @Test
    fun `findByUserIdInMatch returns player only if playing and active in match`() {
        val p1 = repo.createPlayer(1, lobbyId, 100)
        matchPlayers.add(MatchPlayers(matchId, p1, 1, true))

        // Ainda não está "CurrentlyPlaying" → deve retornar null
        assertNull(repo.findByUserIdInMatch(1, matchId))

        // Passa a estar a jogar → deve encontrar
        repo.markPlayersAsPlaying(lobbyId)
        assertNotNull(repo.findByUserIdInMatch(1, matchId))
    }
}
