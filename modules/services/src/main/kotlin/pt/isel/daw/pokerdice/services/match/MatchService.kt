package pt.isel.daw.pokerdice.services.match

import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.game.HoldMask
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.services.errors.MatchCreationError
import pt.isel.daw.pokerdice.services.errors.MatchPlayError
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.*

typealias MatchCreationResult = Either<MatchCreationError, UUID>
typealias MatchPlayResult = Either<MatchPlayError, Hand>

class MatchService(
    private val transactionManager: TransactionManager
) {

    fun createMatch(
        user: User,
        lobbyId: UUID
    ) : MatchCreationResult = transactionManager.run { ts ->
        val lobbyRepo  = ts.lobbiesRepository
        val playerRepo = ts.playersRepository
        val matchRepo  = ts.matchRepository

        val lobby = lobbyRepo.findLobbyByUUID(lobbyId)
            ?: return@run failure(MatchCreationError.LobbyNotFound)

        val currentPlayers = playerRepo.countPlayerInLobby(lobbyId)

        val error = when {
            lobby.state.equals("closed")                            -> MatchCreationError.LobbyClosed
            lobby.state.equals("started")                           -> MatchCreationError.MatchAlreadyOnGoing
            !lobby.state.equals("full")                             -> MatchCreationError.LobbyNotFull
            !playerRepo.isPlayerInThisLobby(user.id, lobbyId) -> MatchCreationError.UserNotInLobby
            lobby.host.id != user.id                                -> MatchCreationError.UserNotHost
            currentPlayers != lobby.matchSettings.maxPlayers        -> MatchCreationError.LobbyNotFull
            else -> null
        }
        error?.let { return@run failure(it) }

        val matchId = matchRepo.createMatch(
            lobbyId      = lobbyId,
            totalRounds  = lobby.matchSettings.maxRounds,
            ante         = lobby.matchSettings.ante,
            currentRound = null,
            turnPlayerId = null
        )

        val insertedSeats = matchRepo.fillPlayersSeat(
            matchId = matchId,
            lobbyId = lobbyId,
            hostId  = user.id
        )

        if (insertedSeats != currentPlayers) {
            return@run failure(MatchCreationError.UpdatingMatchPlayers)
        }

        playerRepo.markPlayersAsPlaying(lobbyId)
        lobbyRepo.updateLobbyState(lobbyId, "started")

        success(matchId)
    }



    fun play(
        matchId: UUID,
        user: User,
        holdDicePositions: List<Int> = emptyList()
    ) : MatchPlayResult = transactionManager.run { ts ->
        val matchRepo = ts.matchRepository
        val playerRepo = ts.playersRepository
        val roundRepo = ts.roundsRepository
        val playerHandRepo = ts.playersHandsRepository

        val match = matchRepo.findMatchByUIID(matchId)
            ?: return@run failure(MatchPlayError.MatchNotFound)

        val player = playerRepo.findByUserIdInMatch(user.id, matchId)
            ?: return@run failure(MatchPlayError.PlayerNotInThisMatch)

        val hasActiveRound =
            match.currentRound != null && roundRepo.isRoundInProgress(matchId, match.currentRound!!)

        val commonError = when {
            match.isCompleted                                             -> MatchPlayError.MatchAlreadyFinished
            player.isExcluded                                             -> MatchPlayError.PlayerEliminated
            !hasActiveRound                                               -> MatchPlayError.NoActiveRound
            match.turnPlayerId != player.id                               -> MatchPlayError.NotPlayerTurn
            else -> null
        }
        commonError?.let { return@run failure(it) }

        val roundId   = roundRepo.getIdByMatchAndIndex(matchId, match.currentRound!!)
        val triesSoFar = playerHandRepo.maxTry(roundId, player.id)     // retorna 0 se ainda nao jogou

        val hasAlreadyPlayed : Boolean = triesSoFar > 0
        val hasReachedLimitPlays : Boolean = triesSoFar >= 3
        val isInitialRoll : Boolean = holdDicePositions.isEmpty()

        if (isInitialRoll) {
            if (hasAlreadyPlayed) return@run failure(MatchPlayError.AlreadyRolledDice)

            val newFullHand = Hand.fresh()
            playerHandRepo.insertInitialRoll(roundId, player.id, newFullHand.toString())

            return@run success(newFullHand)
        } else {
            val error = when {
                !(hasAlreadyPlayed) -> MatchPlayError.HasNotRollDiceYet
                hasReachedLimitPlays -> MatchPlayError.AlreadyUsedThreeTries
                holdDicePositions.isNotValid() -> MatchPlayError.InvalidHoldDiceInput
                else -> null
            }
            error?.let { return@run failure(it)}

            val lastPlay : PlayerHand = playerHandRepo.getLast(roundId, player.id)
            val nextTry = lastPlay.numTry + 1

            val holdMask : Int = HoldMask.fromList(holdDicePositions)
            playerHandRepo.updateHoldMaskOfLastPlay(roundId, player.id, lastPlay.numTry, holdMask)

            val newHand = lastPlay.hand.reRoll(holdDicePositions)

            playerHandRepo.insertReroll(roundId, player.id, nextTry, newHand.toString())

            success(newHand)
        }
    }


    fun completeRound() {
        TODO()
    }

    private fun List<Int>.isNotValid() : Boolean =
        all { it in 1..5 } && size == distinct().size && size <= 5
}