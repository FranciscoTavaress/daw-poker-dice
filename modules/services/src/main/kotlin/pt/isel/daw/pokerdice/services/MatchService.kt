package pt.isel.daw.pokerdice.services

import org.springframework.stereotype.Service
import pt.isel.daw.pokerdice.domain.game.*
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.services.verification.MatchVerifier
import pt.isel.daw.pokerdice.services.verification.errors.MatchError
import pt.isel.daw.pokerdice.utils.*
import java.util.*

typealias MatchCreationError = MatchError.Creation
typealias MatchCreationResult = Either<MatchCreationError, UUID>

typealias MatchPlayError = MatchError.Play
typealias MatchPlayResult = Either<MatchPlayError, Hand>

typealias StartRoundResult = Either<MatchError.OpenRound, Int>
typealias CompleteRoundResult = Either<MatchError.CloseRound, UUID>
@Service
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
            ?: return@run failure(MatchError.Creation.LobbyNotFound)

        val currentPlayers = playerRepo.countPlayerInLobby(lobbyId)

        val error = when {
            lobby.state.equals("closed")                            -> MatchError.Creation.LobbyClosed
            lobby.state.equals("started")                           -> MatchError.Creation.MatchAlreadyOnGoing
            !lobby.state.equals("full")                             -> MatchError.Creation.LobbyNotFull
            !playerRepo.isPlayerInThisLobby(user.id, lobbyId) -> MatchError.Creation.UserNotInLobby
            lobby.host.id != user.id                                -> MatchError.Creation.UserNotHost
            currentPlayers != lobby.matchSettings.maxPlayers        -> MatchError.Creation.LobbyNotFull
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
            return@run failure(MatchError.Creation.UpdatingMatchPlayers)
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
        val roundRepo = ts.roundsRepository
        val playerHandRepo = ts.playersHandsRepository

        val (match, player) = when(val res = validateMatchAndPlayer(matchId, user, ts)) {
            is Success -> res.value
            is Failure -> return@run failure(res.value)
        }

        val roundId   = roundRepo.getIdByMatchAndIndex(matchId, match.currentRound!!)
            ?: return@run failure(MatchError.Play.HasNotRollDiceYet)//TODO ALTERAR O ERROR
        val lastPlayerHand : PlayerHand? = playerHandRepo.getLastHand(roundId, player.id)  // retorna 0 se o jogador ainda nao jogou

        val isInitialRoll : Boolean = holdDicePositions.isEmpty()

        val result = if (isInitialRoll) {
            if (lastPlayerHand != null) return@run failure(MatchError.Play.AlreadyRolledDice)
            Hand.fresh().also { playerHandRepo.insertInitialRoll(roundId, player.id, it.toString()) }
        } else {
            val error = when {
                lastPlayerHand == null -> MatchError.Play.HasNotRollDiceYet
                lastPlayerHand.numTry >= 3 -> MatchError.Play.AlreadyUsedThreeTries
                holdDicePositions.isNotValid() -> MatchError.Play.InvalidHoldDiceInput
                else -> null
            }
            error?.let { return@run failure(it)}

            val nextTry = lastPlayerHand!!.numTry + 1
            val holdMask : Int = HoldMask.fromList(holdDicePositions)
            val newHand = lastPlayerHand.hand.reRoll(holdDicePositions)

            playerHandRepo.updateHoldMaskOfLastPlay(roundId, player.id, lastPlayerHand.numTry, holdMask)
            playerHandRepo.insertReroll(roundId, player.id, nextTry, newHand.toString())

            newHand
        }
        success(result)
    }

    fun lastPlay(
        matchId: UUID,
        user: User
    ) : MatchPlayResult = transactionManager.run { ts ->
        val playerRepo = ts.playersRepository
        val roundRepo = ts.roundsRepository
        val playerHandRepo = ts.playersHandsRepository

        val (match, player) = when(val res = validateMatchAndPlayer(matchId, user, ts)) {
            is Success -> res.value
            is Failure -> return@run failure(res.value)
        }

        val roundId   = roundRepo.getIdByMatchAndIndex(matchId, match.currentRound!!)
            ?: return@run failure(MatchError.Play.HasNotRollDiceYet)//TODO CHANGE THE ERROR
        val lastPlayerHand : PlayerHand? = playerHandRepo.getLastHand(roundId, player.id)

        if(lastPlayerHand == null) {
            return@run failure(MatchError.Play.HasNotRollDiceYet)
        }

        playerHandRepo.finalizeCurrentHand(roundId, player.id)
        playerRepo.updatePlayerState(player.id, "already_played")

        success(lastPlayerHand.hand)
    }

    fun completeRound(matchId: UUID):CompleteRoundResult = transactionManager.run { ts ->
        // Repositories
        val matchRepo = ts.matchRepository
        val roundRepo = ts.roundsRepository
        val playerHandRepo = ts.playersHandsRepository
        val playerRepo = ts.playersRepository
        val matchPlayerRepo = ts.matchPlayersRepository

        // Get objects
        val match = matchRepo.findMatchByUIID(matchId)
            ?: return@run failure(MatchError.CloseRound.MatchNotFound)
        val currentRound = match.currentRound
            ?: return@run failure(MatchError.CloseRound.NoActiveRound)
        val roundId = roundRepo.getIdByMatchAndIndex(matchId, currentRound)
            ?: return@run failure(MatchError.CloseRound.RoundNotFound)
        val round = roundRepo.findRoundById(roundId)
            ?: return@run failure(MatchError.CloseRound.RoundNotFound)

        // Verify round can be completed
        if (round.state == Round.RoundState.fromDb("done")) {
            return@run failure(MatchError.CloseRound.RoundAlreadyCompleted)
        }

        // Get all active players in the match
        val activePlayers = matchPlayerRepo.getActiveMatchPlayers(matchId)
            ?: return@run failure(MatchError.CloseRound.GettingActivePlayers)

        // Find the winner (player with highest hand points)
        val roundWinner = findRoundWinner(roundId, activePlayers.map { it.playerId }, playerHandRepo, playerRepo)
            ?: return@run failure(MatchError.CloseRound.FindingWinner)

        // Update round with winner and mark as completed
        val roundUpdated = roundRepo.updateRoundCompletion(roundId, roundWinner.id)
            ?: return@run failure(MatchError.CloseRound.UpdatingRound)

        // Distribute winnings to the winner
        val prizeDistributed = distributePrize(roundWinner.id, round.totalBet, playerRepo)

        // Update match state (clear current round and turn player)
        val matchUpdated = matchRepo.updateMatchOnRoundCompletion(matchId)
            ?: return@run failure(MatchError.CloseRound.UpdatingMatch)

        // Update players' game states for next round
        updatePlayersForNextRound(activePlayers.map { it.playerId }, playerRepo)

        success(matchId)
    }

    fun startRound(matchId: UUID): StartRoundResult =
        transactionManager.run { ts ->
            //Repositories
            val lobbyRepo = ts.lobbiesRepository
            val playerRepo = ts.playersRepository
            val matchRepo = ts.matchRepository
            val matchPlayerRepo = ts.matchPlayersRepository
            val roundRepo = ts.roundsRepository

            //Objects
            val match = matchRepo.findMatchByUIID(matchId)
                    ?: return@run failure(MatchError.OpenRound.FindingMatch)
            val lobby = lobbyRepo.findLobbyByUUID(match.lobbyId)
                    ?: return@run failure(MatchError.OpenRound.FindingLobby)
            val activeMatchPlayers = matchPlayerRepo.getActiveMatchPlayers(matchId)
                    ?: return@run failure(MatchError.OpenRound.GettingActiveMatchPlayers)

            //Validations
            MatchVerifier.startRound(match, lobby, activeMatchPlayers)?.let { return@run failure(it) }

            //values
            val lastRound = roundRepo.getLastRound(matchId)
            val newRoundIdx: Int = lastRound?.roundIdx?.plus(1) ?: 0
            val totalBet = activeMatchPlayers.updateBalance(playerRepo, matchPlayerRepo, match)
                ?: return@run failure(MatchError.OpenRound.UpdatingBalance)

            val remainingActivePlayers = matchPlayerRepo.getActiveMatchPlayers(matchId) ?: return@run failure(MatchError.OpenRound.GettingActiveMatchPlayers)
            if(remainingActivePlayers.size <2) return@run failure(MatchError.OpenRound.NotEnoughPlayersToStart)


            val sortedMatchPlayers = remainingActivePlayers.sortedBy{it.seatNumber}
            val newStarter =
                if(lastRound==null)
                    sortedMatchPlayers.first()
                else
                    sortedMatchPlayers.first{ it.seatNumber > lastRound.starterSeat  }

            val roundId = roundRepo.createRound(
                matchId = matchId,
                roundIdx = newRoundIdx,
                starterSeat = newStarter.seatNumber,
                totalBet = totalBet
            ) ?: return@run failure(MatchError.OpenRound.CreatingRound)

            matchRepo.updateMatchOnStartRound(
                matchId = matchId,
                currentRound = newRoundIdx,
                turnPlayerId = newStarter.playerId
            ) ?: return@run failure(MatchError.OpenRound.UpdatingMatch)

            success(roundId)
        }


}