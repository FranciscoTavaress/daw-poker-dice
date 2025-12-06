package pt.isel.daw.pokerdice

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.repository.memory.MemRoundsRepository
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MemRoundRepositoryTest {
    private lateinit var repo: MemRoundsRepository
    private lateinit var matchId: UUID

    @BeforeEach
    fun setup() {
        repo = MemRoundsRepository(mutableListOf(), mutableListOf(), mutableListOf(), mutableListOf())
        matchId = UUID.randomUUID()
    }

    @Test
    fun `createRound adds new round with unique id`() {
        val roundId1 = repo.createRound(matchId, 1, 0, 100)
        val roundId2 = repo.createRound(matchId, 2, 1, 200)

        assertNotNull(roundId1)
        assertNotNull(roundId2)
        assertNotEquals(roundId1, roundId2)

        val round1 = repo.findRoundById(roundId1)
        val round2 = repo.findRoundById(roundId2)
        assertEquals(1, round1?.roundIdx)
        assertEquals(2, round2?.roundIdx)
        assertEquals(Round.RoundState.InProgress, round1?.state)
    }

    @Test
    fun `getIdByMatchAndIndex returns correct round id`() {
        val id1 = repo.createRound(matchId, 1, 0, 50)
        val id2 = repo.createRound(matchId, 2, 0, 100)

        assertEquals(id1, repo.getIdByMatchAndIndex(matchId, 1))
        assertEquals(id2, repo.getIdByMatchAndIndex(matchId, 2))
        assertNull(repo.getIdByMatchAndIndex(UUID.randomUUID(), 1))
    }

    @Test
    fun `getLastRound returns round with highest index`() {
        repo.createRound(matchId, 1, 0, 10)
        repo.createRound(matchId, 3, 0, 10)
        repo.createRound(matchId, 2, 0, 10)

        val last = repo.getLastRound(matchId)
        assertNotNull(last)
        assertEquals(3, last.roundIdx)
    }

    @Test
    fun `isRoundInProgress returns true for active round`() {
        val roundId = repo.createRound(matchId, 1, 0, 100)
        assertTrue(repo.isRoundInProgress(matchId, 1))
        repo.markCompleted(roundId!!)
        assertFalse(repo.isRoundInProgress(matchId, 1))
    }

    @Test
    fun `markCompleted sets state to Done`() {
        val roundId = repo.createRound(matchId, 1, 0, 100)
        repo.markCompleted(roundId!!)
        val round = repo.findRoundById(roundId)
        assertEquals(Round.RoundState.Done, round?.state)
    }

    @Test
    fun `setWinner assigns correct winnerId`() {
        val roundId = repo.createRound(matchId, 1, 0, 50)
        repo.setWinner(roundId!!, 99)
        val round = repo.findRoundById(roundId)
        assertEquals(99, round?.winnerId)
    }

    @Test
    fun `updateRoundCompletion sets winner and marks as Done`() {
        val roundId = repo.createRound(matchId, 1, 0, 10)
        repo.updateRoundCompletion(roundId!!, 77)
        val updated = repo.findRoundById(roundId)
        assertEquals(Round.RoundState.Done, updated?.state)
        assertEquals(77, updated?.winnerId)
    }

    @Test
    fun `findRoundById returns correct round`() {
        val id = repo.createRound(matchId, 5, 0, 200)
        val found = repo.findRoundById(id!!)
        assertNotNull(found)
        assertEquals(5, found.roundIdx)
        assertEquals(matchId, found.matchId)
    }

    @Test
    fun `clear removes all rounds`() {
        repo.createRound(matchId, 1, 0, 10)
        repo.createRound(matchId, 2, 0, 20)
        assertFalse(repo.getLastRound(matchId) == null)
        repo.clear()
        assertTrue(repo.getLastRound(matchId) == null)
    }
}
