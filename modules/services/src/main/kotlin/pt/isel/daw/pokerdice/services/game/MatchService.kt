package pt.isel.daw.pokerdice.services.game

import org.springframework.stereotype.Service
import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.game.HoldMask
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.MatchPlayerTurn
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.domain.game.Round
import pt.isel.daw.pokerdice.domain.game.RoundPlayersInfo
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.TransactionManager
import pt.isel.daw.pokerdice.services.errors.MatchError
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.Failure
import pt.isel.daw.pokerdice.utils.Success
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.UUID

typealias MatchCreationResult = Either<MatchError, UUID>

typealias MatchPlayResult = Either<MatchError, Hand>

typealias GetHandResult = Either<MatchError, Hand>

typealias CompleteRoundResult = Either<MatchError, String>

sealed class StartRoundOutcome {
    data class RoundStarted(val roundId: Int) : StartRoundOutcome()

    data class MatchCompletedEarly(val winnerName: String) : StartRoundOutcome()
}
typealias StartRoundResult = Either<MatchError, StartRoundOutcome>

typealias RoundPlayersInfoResult = Either<MatchError, RoundPlayersInfo>

@Service
class MatchService(
    private val transactionManager: TransactionManager,
) {
    fun createMatch(
        user: User,
        lobbyId: UUID,
    ): MatchCreationResult =
        transactionManager.run { ts ->
            val lobbyRepo = ts.lobbiesRepository
            val playerRepo = ts.playersRepository
            val matchRepo = ts.matchRepository
            val matchPlayerRepo = ts.matchPlayersRepository

            val lobby =
                lobbyRepo.findLobbyByUUID(lobbyId)
                    ?: return@run failure(MatchError.LobbyNotFound)

            val currentPlayers = playerRepo.countPlayersInLobby(lobbyId)

            val error =
                when {
                    lobby.state is Lobby.LobbyState.ClosedByHost -> MatchError.LobbyClosed
                    lobby.state is Lobby.LobbyState.InMatch -> MatchError.MatchAlreadyOngoing
                    lobby.state !is Lobby.LobbyState.Full -> MatchError.LobbyNotFull
                    !playerRepo.isPlayerInThisLobby(user.id, lobbyId) -> MatchError.UserNotInLobby
                    lobby.host.id != user.id -> MatchError.UserNotHost
                    currentPlayers != lobby.matchSettings.maxPlayers -> MatchError.LobbyNotFull
                    else -> null
                }
            error?.let { return@run failure(it) }

            val matchId =
                matchRepo.createMatch(
                    lobbyId = lobbyId,
                    totalRounds = lobby.matchSettings.maxRounds,
                    ante = lobby.matchSettings.ante,
                    currentRound = null,
                    turnPlayerId = null,
                )

            val insertedSeats =
                matchPlayerRepo.fillPlayersSeat(
                    matchId = matchId,
                    lobbyId = lobbyId,
                    hostId = user.id,
                )

            if (insertedSeats != currentPlayers) {
                return@run failure(MatchError.UpdatingMatchPlayers)
            }

            playerRepo.markPlayersAsPlaying(lobbyId)
            lobbyRepo.updateLobbyState(lobbyId, Lobby.LobbyState.InMatch)

            success(matchId)
        }

    fun play(
        matchId: UUID,
        user: User,
        holdDicePositions: List<Int>? = null,
    ): MatchPlayResult =
        transactionManager.run { ts ->
            val roundRepo = ts.roundsRepository
            val playerHandRepo = ts.playersHandsRepository

            val (match, player) =
                when (val res = validateMatchAndPlayer(matchId, user, ts, requireTurn = true)) {
                    is Success -> res.value
                    is Failure -> return@run failure(res.value)
                }

            val roundId = roundRepo.getIdByMatchAndIndex(matchId, match.currentRound!!)!!
            val lastPlayerHand: PlayerHand? = playerHandRepo.getLastHand(roundId, player.id)

            val isInitialRoll: Boolean = holdDicePositions == null

            val result =
                if (isInitialRoll) {
                    if (lastPlayerHand != null) return@run failure(MatchError.AlreadyRolledDice)
                    Hand.fresh().also { playerHandRepo.insertInitialRoll(roundId, player.id, newHand = it) }
                } else {
                    val error =
                        when {
                            lastPlayerHand == null -> MatchError.HasNotRolledYet
                            lastPlayerHand.numTry >= 3 -> MatchError.AlreadyUsedThreeTries
                            holdDicePositions.isNotValid() -> MatchError.InvalidHoldDiceInput
                            else -> null
                        }
                    error?.let { return@run failure(it) }

                    val nextTry = lastPlayerHand!!.numTry + 1
                    val holdMask: Int = HoldMask.fromList(holdDicePositions)
                    val newHand = lastPlayerHand.hand.reRoll(holdDicePositions)

                    playerHandRepo.updateHoldMaskOfLastPlay(roundId, player.id, lastPlayerHand.numTry, holdMask)
                    playerHandRepo.insertReroll(roundId, player.id, nextTry, newHand)

                    newHand
                }
            success(result)
        }

    fun endPlay(
        matchId: UUID,
        user: User,
    ): MatchPlayResult =
        transactionManager.run { ts ->
            val playerRepo = ts.playersRepository
            val roundRepo = ts.roundsRepository
            val playerHandRepo = ts.playersHandsRepository
            val matchRepo = ts.matchRepository
            val matchPlayersRepo = ts.matchPlayersRepository

            val (match, player) =
                when (val res = validateMatchAndPlayer(matchId, user, ts, requireTurn = true)) {
                    is Success -> res.value
                    is Failure -> return@run failure(res.value)
                }

            val roundId = roundRepo.getIdByMatchAndIndex(matchId, match.currentRound!!)!!
            val playerHand: PlayerHand =
                playerHandRepo.getLastHand(roundId, player.id)
                    ?: return@run failure(MatchError.HasNotRolledYet)

            playerHandRepo.finalizeCurrentHand(roundId, player.id)
            playerRepo.updatePlayerState(player.id, Player.GameState.AlreadyPlayed)

            val currentRound = roundRepo.findRoundById(roundId)!!
            val matchPlayersRows: List<MatchPlayerTurn> = matchPlayersRepo.getMatchPlayers(matchId)

            val nextPlayerId =
                getNextPlayerId(
                    rows = matchPlayersRows,
                    startedSeat = currentRound.starterSeat,
                    currentPlayerId = player.id,
                )

            if (nextPlayerId == null) {
                // Todos os jogadores já jogaram nesta ronda → ronda concluída (aguarda completeRound)
                matchRepo.clearTurn(matchId) // turn_player_id = NULL
                return@run success(playerHand.hand)
            }

            matchRepo.updateTurn(matchId, nextPlayerId)
            playerRepo.updatePlayerState(nextPlayerId, Player.GameState.Turn)
            success(playerHand.hand)
        }

    fun completeRound(matchId: UUID): CompleteRoundResult =
        transactionManager.run { ts ->
            val matchRepo = ts.matchRepository
            val roundsRepo = ts.roundsRepository
            val playersRepo = ts.playersRepository
            val playersHandsRepo = ts.playersHandsRepository

            val match =
                matchRepo.findMatchByUUID(matchId)
                    ?: return@run failure(MatchError.MatchNotFound)

            val error =
                when {
                    match.isCompleted -> MatchError.MatchAlreadyFinished
                    match.turnPlayerId != null -> MatchError.RoundAlreadyInProgress
                    match.currentRound == null -> MatchError.NoActiveRound
                    else -> null
                }
            error?.let { return@run failure(it) }

            val roundId =
                roundsRepo.getIdByMatchAndIndex(matchId, match.currentRound!!)
                    ?: return@run failure(MatchError.NoActiveRound)

            val round = roundsRepo.findRoundById(roundId)!!
            if (round.state is Round.RoundState.Done) return@run success("Ronda ${round.roundIdx} já concluída.")

            val finalHands: List<PlayerHand> = playersHandsRepo.getFinalHands(roundId)
            if (finalHands.isEmpty()) {
                return@run failure(MatchError.MissingFinalHands)
            }

            val winners: List<Int> = findRoundWinners(finalHands)

            val isTie = winners.size != 1
            if (isTie) {
                playersRepo.refundAnte(matchId, match.ante)
            } else {
                val winnerId = winners.first()
                playersRepo.updatePlayerBalance(winnerId, round.totalBet)
                roundsRepo.setWinner(roundId, winnerId)
            }

            roundsRepo.markCompleted(roundId)

            val isLastRound: Boolean = match.currentRound == match.totalRounds - 1
            if (isLastRound) {
                ts.finishMatch(match, winner = null)
                return@run success("Partida Terminada")
            }

            playersRepo.setAllGameState(matchId, Player.GameState.WaitingForRound)

            val message: String =
                if (isTie) {
                    val names = winners.map { ts.usernameOfPlayerId(it) }
                    "Tie in round ${round.roundIdx} between ${names.joinToString(", ")}."
                } else {
                    val name = ts.usernameOfPlayerId(winners.first())
                    "Winner of round ${round.roundIdx}: $name"
                }

            return@run success(message)
        }

    fun startRound(matchId: UUID): StartRoundResult =
        transactionManager.run { ts ->
            val matchRepo = ts.matchRepository
            val playerRepo = ts.playersRepository
            val matchPlayersRepo = ts.matchPlayersRepository
            val roundRepo = ts.roundsRepository

            val match =
                matchRepo.findMatchByUUID(matchId)
                    ?: return@run failure(MatchError.MatchNotFound)

            val baseError =
                when {
                    match.isCompleted -> MatchError.MatchAlreadyFinished
                    match.turnPlayerId != null -> MatchError.RoundAlreadyInProgress
                    else -> null
                }
            baseError?.let { return@run failure(it) }

            val activePlayers: List<ActivePlayerMatch> = playerRepo.getActivePlayersOrdered(matchId)
            if (activePlayers.size < 2) {
                return@run failure(MatchError.NotEnoughActivePlayers)
            }

            val nextRoundIndex = (match.currentRound ?: -1) + 1

            if (nextRoundIndex >= match.totalRounds) {
                return@run failure(MatchError.HasReachedRoundsLimit)
            }

            val (canPay, cannotPay) = activePlayers.partition { it.balance >= match.ante }

            // ACABAR A PARTIDA
            if (canPay.size == 1) {
                val winner = canPay.first()

                ts.finishMatch(match, winner.playerId)
                val winnerName = ts.usernameOfPlayerId(winner.playerId)
                return@run success(StartRoundOutcome.MatchCompletedEarly(winnerName))
            }

            if (cannotPay.isNotEmpty()) {
                val playersToExclude = cannotPay.map { it.playerId }
                playerRepo.excludePlayers(matchId, playersToExclude)
                matchPlayersRepo.deactivatePlayers(matchId, playersToExclude)
            }

            val payersIds = canPay.map { it.playerId }
            playerRepo.debitBalances(matchId, payersIds, match.ante)

            val totalBet = canPay.size * match.ante
            val lastRound: Round? = roundRepo.getLastRound(matchId)
            val orderedPayers = canPay.sortedBy { it.seatNumber }

            val starterPlayer =
                if (lastRound == null) {
                    orderedPayers.first()
                } else {
                    orderedPayers.firstOrNull { it.seatNumber > lastRound.starterSeat } ?: orderedPayers.first()
                }

            val roundId =
                roundRepo.createRound(
                    matchId = matchId,
                    roundIdx = nextRoundIndex,
                    starterSeat = starterPlayer.seatNumber,
                    totalBet = totalBet,
                ) ?: return@run failure(MatchError.CreatingRound)

            matchRepo.updateMatchOnStartRound(
                matchId = matchId,
                currentRound = nextRoundIndex,
                turnPlayerId = starterPlayer.playerId,
            )

            playerRepo.setAllGameState(matchId, Player.GameState.WaitingForTurn) // Atualiza todos para WaitingForTurn
            playerRepo.updatePlayerState(starterPlayer.playerId, Player.GameState.Turn) // Atualiza o starter para Turn

            success(StartRoundOutcome.RoundStarted(roundId))
        }

    fun getPlayerHand(
        matchId: UUID,
        user: User,
    ): GetHandResult =
        transactionManager.run { ts ->
            val (match, player) =
                when (val res = validateMatchAndPlayer(matchId, user, ts, requireTurn = false)) {
                    is Success -> res.value
                    is Failure -> return@run failure(res.value)
                }

            val roundId = ts.roundsRepository.getIdByMatchAndIndex(match.id, match.currentRound!!)!!
            val last =
                ts.playersHandsRepository.getLastHand(roundId, player.id)
                    ?: return@run failure(MatchError.HasNotRolledYet)

            success(last.hand)
        }

    fun getRoundPlayersInfo(matchId: UUID): RoundPlayersInfoResult =
        transactionManager.run { ts ->
            val match =
                ts.matchRepository.findMatchByUUID(matchId)
                    ?: return@run failure(MatchError.MatchNotFound)

            if (match.isCompleted) return@run failure(MatchError.MatchAlreadyFinished)
            if (match.currentRound == null) return@run failure(MatchError.NoActiveRound)

            val roundInfo = ts.roundsRepository.getRoundInfo(matchId, match.lobbyId, match.currentRound!!)

            success(roundInfo)
        }
}
