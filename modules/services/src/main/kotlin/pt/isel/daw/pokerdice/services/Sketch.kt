package pt.isel.daw.pokerdice.services

import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.MatchPlayersRepository
import pt.isel.daw.pokerdice.repository.game.PlayerHandsRepository
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import pt.isel.daw.pokerdice.repository.transaction.Transaction
import pt.isel.daw.pokerdice.services.verification.errors.MatchError
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.UUID


fun Array<MatchPlayers>.updateBalance(
    playerRepo: PlayersRepository,
    matchPlayerRepo: MatchPlayersRepository,
    match: Match
): Int? {
    var totalBet = 0
    val playersToDeactivate = mutableListOf<Int>()

    this.forEach { mp ->
        val player = playerRepo.findPlayerByUUID(mp.playerId) ?: return null
        if(player.balance < match.ante)
            playersToDeactivate.add(mp.playerId)
        else{
            totalBet += match.ante
            val newBalance = player.balance - match.ante
            playerRepo.updatePlayerBalance(mp.playerId, newBalance)
        }
    }

    playersToDeactivate.forEach { pId ->
        matchPlayerRepo.deactivatePlayer(pId,match.id)
        playerRepo.updatePlayerState(pId,"excluded")
    }
    return totalBet
}

fun validateMatchAndPlayer(
    matchId: UUID,
    user: User,
    ts: Transaction
) : Either<MatchError.Play, Pair<Match, Player>> {
    val match = ts.matchRepository.findMatchByUIID(matchId)
        ?: return failure(MatchError.Play.MatchNotFound)

    val player = ts.playersRepository.findByUserIdInMatch(user.id, matchId)
        ?: return failure(MatchError.Play.PlayerNotInThisMatch)

    val hasActiveRound = match.currentRound != null && ts.roundsRepository.isRoundInProgress(matchId, match.currentRound!!)

    validatePlay(match, player, hasActiveRound)?.let { return failure(it) }

    return success(match to player)
}

private fun validatePlay(
    match: Match,
    player: Player,
    hasActiveRound: Boolean,
) : MatchError.Play? {
    return when {
        match.isCompleted -> MatchError.Play.MatchAlreadyFinished
        player.isExcluded -> MatchError.Play.PlayerEliminated
        !hasActiveRound -> MatchError.Play.NoActiveRound
        match.turnPlayerId != player.id -> MatchError.Play.NotPlayerTurn
        else -> null
    }
}

fun List<Int>.isNotValid() : Boolean =
    all { it in 1..5 } && size == distinct().size && size <= 5

// Helper function to find the round winner
fun findRoundWinner(
    roundId: Int,
    activePlayerIds: List<Int>,
    playerHandRepo: PlayerHandsRepository,
    playersRepo: PlayersRepository
): Player? {
    var winner: Player? = null
    var highestScore = -1

    activePlayerIds.forEach { playerId ->
        val lastHand = playerHandRepo.getLastHand(roundId, playerId) ?: return null
        val handScore = lastHand.hand.handPoints()
        val player = playersRepo.findPlayerByUUID(lastHand.playerId) ?: return null
        if (handScore > highestScore) {
            highestScore = handScore
            winner = player
        } else if (handScore == highestScore && winner != null) {
            // Tie-breaker: compare highest single die
            val currentHandFaces = lastHand.hand.dice.map { it.face.rank }.sortedDescending()
            val winnerHandFaces = winner.let {
                playerHandRepo.getLastHand(roundId, it.id)!!.hand.dice.map { it.face.rank }.sortedDescending()
            }

            // Compare dice from highest to lowest
            for (i in 0 until 5) {
                if (currentHandFaces[i] > winnerHandFaces[i]) {
                    winner = player
                    break
                } else if (currentHandFaces[i] < winnerHandFaces[i]) {
                    break
                }
            }
        }
    }

    return winner
}

fun distributePrize(winnerId: Int, prize: Int, playerRepo: PlayersRepository) {
    val winner = playerRepo.findPlayerByUUID(winnerId) ?: return
    val newBalance = winner.balance + prize
    playerRepo.updatePlayerBalance(winnerId, newBalance)
}

fun updatePlayersForNextRound(playerIds: List<Int>, playerRepo: PlayersRepository) {
    playerIds.forEach { playerId ->
        playerRepo.updateGameState(playerId, "waiting_for_round")
    }
}