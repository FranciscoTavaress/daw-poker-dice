package pt.isel.daw.pokerdice.repository.memory

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import pt.isel.daw.pokerdice.domain.game.EvaluatedHand
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.domain.game.RoundPlayersInfo
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.RoundsRepository
import java.util.UUID

@Repository
@Profile("in-memory")
open class MemRoundsRepository(
    private val rounds: MutableList<Round>,
    private val players: MutableList<Player>,
    private val users: MutableList<User>,
    private val playerHands: MutableList<PlayerHand>,
) : RoundsRepository {
    private var roundIdCounter = 0

    override fun isRoundInProgress(
        matchId: UUID,
        currentRoundIdx: Int,
    ): Boolean {
        return rounds.any {
            it.matchId == matchId &&
                    it.roundIdx == currentRoundIdx &&
                    it.state == Round.RoundState.InProgress
        }
    }

    override fun getIdByMatchAndIndex(
        matchId: UUID,
        roundIdx: Int,
    ): Int? =
        rounds
            .find { it.matchId == matchId && it.roundIdx == roundIdx }
            ?.id

    override fun getLastRound(matchId: UUID): Round? =
        rounds
            .filter { it.matchId == matchId }
            .maxByOrNull { it.roundIdx }

    override fun createRound(
        matchId: UUID,
        roundIdx: Int,
        starterSeat: Int,
        totalBet: Int,
    ): Int? {
        val newRoundId = ++roundIdCounter
        val now = System.currentTimeMillis()

        val round =
            Round(
                id = newRoundId,
                matchId = matchId,
                roundIdx = roundIdx,
                starterSeat = starterSeat,
                totalBet = totalBet,
                state = Round.RoundState.InProgress,
                winnerId = null,
                createdAt = now,
                updatedAt = now,
            )

        rounds.add(round)
        return newRoundId
    }

    override fun findRoundById(roundId: Int): Round? = rounds.find { it.id == roundId }

    fun updateRoundCompletion(
        roundId: Int,
        winnerId: Int,
    ) {
        val now = System.currentTimeMillis()
        rounds.replaceAll { round ->
            if (round.id == roundId) {
                round.copy(
                    state = Round.RoundState.Done,
                    winnerId = winnerId,
                    updatedAt = now,
                )
            } else {
                round
            }
        }
    }

    override fun markCompleted(roundId: Int) {
        val now = System.currentTimeMillis()
        rounds.replaceAll { round ->
            if (round.id == roundId) {
                round.copy(
                    state = Round.RoundState.Done,
                    updatedAt = now,
                )
            } else {
                round
            }
        }
    }

    override fun setWinner(
        roundId: Int,
        winnerId: Int,
    ) {
        val now = System.currentTimeMillis()
        rounds.replaceAll { round ->
            if (round.id == roundId) {
                round.copy(
                    winnerId = winnerId,
                    updatedAt = now,
                )
            } else {
                round
            }
        }
    }

    override fun getRoundInfo(
        matchId: UUID,
        lobbyId: UUID,
        roundIndex: Int,
    ): RoundPlayersInfo {
        val round = rounds.find { it.matchId == matchId && it.roundIdx == roundIndex }!!

        val showHands = round.state is Round.RoundState.InProgress
        val matchPlayers = players.filter { it.lobbyId == lobbyId }

        val visibleStates = setOf(Player.GameState.Turn, Player.GameState.AlreadyPlayed)

        val playersInfo =
            matchPlayers.map { player ->
                val user = users.find { it.id == player.userId }!!

                val shouldHideHand = player.isExcluded || !showHands || player.gameState !in visibleStates

                if (shouldHideHand) {
                    RoundPlayersInfo.PlayerHandInfo(
                        username = user.username,
                        hand = emptyList(),
                        handRank = "",
                        balance = player.balance,
                        gameState = player.gameState.toDbValue(),
                        numOfPlays = TODO()
                    )
                } else {
                    val handEntry =
                        playerHands
                            .filter { it.roundId == round.id && it.playerId == player.id }
                            .maxByOrNull { it.numTry }

                    // se for null, ainda nao jogou
                    if (handEntry == null) {
                        RoundPlayersInfo.PlayerHandInfo(
                            username = user.username,
                            hand = emptyList(),
                            handRank = "",
                            balance = player.balance,
                            gameState = player.gameState.toDbValue(),
                            numOfPlays = TODO()
                        )
                    } else {
                        val hand = handEntry.hand
                        RoundPlayersInfo.PlayerHandInfo(
                            username = user.username,
                            hand = hand.dice.map { it.face.name },
                            handRank = EvaluatedHand.convert(hand).rank.toString(),
                            balance = player.balance,
                            gameState = player.gameState.toDbValue(),
                            numOfPlays = TODO()
                        )
                    }
                }
            }

        return RoundPlayersInfo(
            roundIdx = round.roundIdx,
            totalBet = round.totalBet,
            players = playersInfo,
        )
    }

    override fun clear() {
        rounds.clear()
    }
}
