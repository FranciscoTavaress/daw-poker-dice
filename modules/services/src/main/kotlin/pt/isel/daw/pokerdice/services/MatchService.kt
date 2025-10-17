package pt.isel.daw.pokerdice.services

import org.springframework.stereotype.Service
import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.game.HoldMask
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.domain.game.MatchPlayers
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.game.PlayersRepository
import pt.isel.daw.pokerdice.repository.game.MatchPlayersRepository
import pt.isel.daw.pokerdice.repository.transaction.Transaction
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.services.verification.errors.MatchError
import pt.isel.daw.pokerdice.services.verification.MatchVerifier
import pt.isel.daw.pokerdice.services.verification.StartRoundError
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.Failure
import pt.isel.daw.pokerdice.utils.Success
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.*

typealias MatchCreationError = MatchError.Creation
typealias MatchCreationResult = Either<MatchCreationError, UUID>

typealias MatchPlayError = MatchError.Play
typealias MatchPlayResult = Either<MatchPlayError, Hand>

typealias StartRoundResult = Either<StartRoundError, Int>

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


    fun endPlay(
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
        val lastPlayerHand : PlayerHand? = playerHandRepo.getLastHand(roundId, player.id)

        if(lastPlayerHand == null) {
            return@run failure(MatchError.Play.HasNotRollDiceYet)
        }

        playerHandRepo.finalizeCurrentHand(roundId, player.id)
        playerRepo.updatePlayerState(player.id, "already_played")

        success(lastPlayerHand.hand)
    }

    private fun validateMatchAndPlayer(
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



    fun completeRound() {
        TODO()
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
                    ?: return@run failure(StartRoundError.FindingMatch)
            val lobby = lobbyRepo.findLobbyByUUID(match.lobbyId)
                    ?: return@run failure(StartRoundError.FindingLobby)
            val activeMatchPlayers = matchPlayerRepo.getActiveMatchPlayers(matchId)
                    ?: return@run failure(StartRoundError.GettingActiveMatchPlayers)

            //Validations
            MatchVerifier.startRound(match, lobby, activeMatchPlayers)?.let { return@run failure(it) }

            //values
            val lastRound = roundRepo.getLastRound(matchId)
            val newRoundIdx: Int = lastRound?.roundIdx?.plus(1) ?: 0
            val totalBet = activeMatchPlayers.updateBalance(playerRepo, matchPlayerRepo, match)
                ?: return@run failure(StartRoundError.UpdatingBalance)

            val remainingActivePlayers = matchPlayerRepo.getActiveMatchPlayers(matchId) ?: return@run failure(StartRoundError.GettingActiveMatchPlayers)
            if(remainingActivePlayers.size <2) return@run failure(StartRoundError.NotEnoughPlayersToStart)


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
            ) ?: return@run failure(StartRoundError.CreatingRound)

            matchRepo.updateMatchOnStartRound(
                matchId = matchId,
                currentRound = newRoundIdx,
                turnPlayerId = newStarter.playerId
            ) ?: return@run failure(StartRoundError.UpdatingMatch)

            success(roundId)
        }

    private fun List<Int>.isNotValid() : Boolean =
        all { it in 1..5 } && size == distinct().size && size <= 5
}

private fun Array<MatchPlayers>.updateBalance(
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