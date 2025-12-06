package pt.isel.daw.pokerdice.services.game

import org.springframework.lang.Nullable
import org.springframework.stereotype.Service
import pt.isel.daw.pokerdice.domain.game.ActivePlayerMatch
import pt.isel.daw.pokerdice.domain.game.Hand
import pt.isel.daw.pokerdice.domain.game.HoldMask
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.Match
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
    data class RoundStarted(val roundIdx: Int) : StartRoundOutcome()

    data class MatchCompletedEarly(val winner: String) : StartRoundOutcome()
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
        transactionManager.run {

            val lobby =
                lobbiesRepository.findLobbyByUUID(lobbyId)
                    ?: return@run failure(MatchError.LobbyNotFound)

            val currentPlayers = playersRepository.countPlayersInLobby(lobbyId)

            val error =
                when {
                    lobby.state is Lobby.LobbyState.ClosedByHost -> MatchError.LobbyClosed
                    lobby.state is Lobby.LobbyState.InMatch -> MatchError.MatchAlreadyOngoing
                    lobby.state !is Lobby.LobbyState.Full -> MatchError.LobbyNotFull
                    !playersRepository.isPlayerInThisLobby(user.id, lobbyId) -> MatchError.UserNotInLobby
                    lobby.host.id != user.id -> MatchError.UserNotHost
                    currentPlayers != lobby.matchSettings.maxPlayers -> MatchError.LobbyNotFull
                    else -> null
                }
            error?.let { return@run failure(it) }

            val matchId =
                matchRepository.createMatch(
                    lobbyId = lobbyId,
                    totalRounds = lobby.matchSettings.maxRounds,
                    ante = lobby.matchSettings.ante,
                    currentRound = null,
                    turnPlayerId = null,
                )

            val insertedSeats =
                matchPlayersRepository.fillPlayersSeat(
                    matchId = matchId,
                    lobbyId = lobbyId,
                    hostId = user.id,
                )

            if (insertedSeats != currentPlayers) {
                rollback()
                return@run failure(MatchError.UpdatingMatchPlayers)
            }

            playersRepository.markPlayersAsPlaying(lobbyId)
            lobbiesRepository.updateLobbyState(lobbyId, Lobby.LobbyState.InMatch)

            success(matchId)
        }

    fun play(
        matchId: UUID,
        user: User,
        holdDicePositions: List<Int>? = null,
    ): MatchPlayResult =
        transactionManager.run {

            val (match, player) =
                when (val res = validateMatchAndPlayer(matchId, user, ts = this, requireTurn = true)) {
                    is Success -> res.value
                    is Failure -> return@run failure(res.value)
                }

            val roundId = roundsRepository.getIdByMatchAndIndex(matchId, match.currentRound!!)!!
            val lastPlayerHand: PlayerHand? = playersHandsRepository.getLastHand(roundId, player.id)

            val isInitialRoll: Boolean = holdDicePositions == null

            val result =
                if (isInitialRoll) {
                    if (lastPlayerHand != null) return@run failure(MatchError.AlreadyRolledDice)
                    Hand.fresh().also { playersHandsRepository.insertInitialRoll(roundId, player.id, newHand = it) }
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

                    playersHandsRepository.updateHoldMaskOfLastPlay(roundId, player.id, lastPlayerHand.numTry, holdMask)
                    playersHandsRepository.insertReroll(roundId, player.id, nextTry, newHand)

                    newHand
                }
            success(result)
        }

    fun endPlay(
        matchId: UUID,
        user: User,
    ): MatchPlayResult =
        transactionManager.run {

            val (match, player) =
                when (val res = validateMatchAndPlayer(matchId, user, ts = this, requireTurn = true)) {
                    is Success -> res.value
                    is Failure -> return@run failure(res.value)
                }

            val roundId = roundsRepository.getIdByMatchAndIndex(matchId, match.currentRound!!)!!
            val playerHand: PlayerHand =
                playersHandsRepository.getLastHand(roundId, player.id)
                    ?: return@run failure(MatchError.HasNotRolledYet)

            playersHandsRepository.finalizeCurrentHand(roundId, player.id)
            playersRepository.updatePlayerState(player.id, Player.GameState.AlreadyPlayed)

            val currentRound = roundsRepository.findRoundById(roundId)!!
            val matchPlayersRows: List<MatchPlayerTurn> =matchPlayersRepository.getMatchPlayers(matchId)

            val nextPlayerId =
                getNextPlayerId(
                    rows = matchPlayersRows,
                    startedSeat = currentRound.starterSeat,
                    currentPlayerId = player.id,
                )

            if (nextPlayerId == null) {
                // Todos os jogadores já jogaram nesta ronda → ronda concluída (aguarda completeRound)
                matchRepository.clearTurn(matchId) // turn_player_id = NULL
                return@run success(playerHand.hand)
            }

            matchRepository.updateTurn(matchId, nextPlayerId)
            playersRepository.updatePlayerState(nextPlayerId, Player.GameState.Turn)
            success(playerHand.hand)
        }

    fun completeRound(matchId: UUID): CompleteRoundResult =
        transactionManager.run {

            val match =
                matchRepository.findMatchByUUID(matchId)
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
                roundsRepository.getIdByMatchAndIndex(matchId, match.currentRound!!)
                    ?: return@run failure(MatchError.NoActiveRound)

            val round = roundsRepository.findRoundById(roundId)!!
            if (round.state is Round.RoundState.Done) return@run success("Ronda ${round.roundIdx} já concluída.")

            val finalHands: List<PlayerHand> = playersHandsRepository.getFinalHands(roundId)
            if (finalHands.isEmpty()) {
                return@run failure(MatchError.MissingFinalHands)
            }

            val winners: List<Int> = findRoundWinners(finalHands)

            val isTie = winners.size != 1
            if (isTie) {
                playersRepository.refundAnte(matchId, match.ante)
            } else {
                val winnerId = winners.first()
                playersRepository.updatePlayerBalance(winnerId, round.totalBet)
                roundsRepository.setWinner(roundId, winnerId)
            }

            roundsRepository.markCompleted(roundId)

            val isLastRound: Boolean = match.currentRound == match.totalRounds
            if (isLastRound) {
                this.finishMatch(match, winner = null)
                return@run success("Partida Terminada")
            }

            playersRepository.setAllGameState(matchId, Player.GameState.WaitingForRound)

            val message: String =
                if (isTie) {
                    val names = winners.map { playersRepository.usernameOfPlayer(it) }
                    "Tie in round ${round.roundIdx} between ${names.joinToString(", ")}."
                } else {
                    val name = playersRepository.usernameOfPlayer(winners.first())
                    "Winner of round ${round.roundIdx}: $name"
                }

            return@run success(message)
        }

    fun startRound(matchId: UUID): StartRoundResult =
        transactionManager.run {
            val match =
                matchRepository.findMatchByUUID(matchId)
                    ?: return@run failure(MatchError.MatchNotFound)

            val baseError =
                when {
                    match.isCompleted -> MatchError.MatchAlreadyFinished
                    match.turnPlayerId != null -> MatchError.RoundAlreadyInProgress
                    else -> null
                }
            baseError?.let { return@run failure(it) }

            val activePlayers: List<ActivePlayerMatch> = playersRepository.getActivePlayersOrdered(matchId)
            if (activePlayers.size < 2) {
                return@run failure(MatchError.NotEnoughActivePlayers)
            }

            val nextRoundIndex = (match.currentRound ?: 0) + 1

            if (nextRoundIndex >= match.totalRounds) {
                return@run failure(MatchError.HasReachedRoundsLimit)
            }

            val (canPay, cannotPay) = activePlayers.partition { it.balance >= match.ante }

            // ACABAR A PARTIDA
            if (canPay.size == 1) {
                val winner = canPay.first()

                this.finishMatch(match, winner.playerId)
                val winnerName = playersRepository.usernameOfPlayer(winner.playerId)!!
                return@run success(StartRoundOutcome.MatchCompletedEarly(winnerName))
            }

            if (cannotPay.isNotEmpty()) {
                val playersToExclude = cannotPay.map { it.playerId }
                playersRepository.excludePlayers(matchId, playersToExclude)
                matchPlayersRepository.deactivatePlayers(matchId, playersToExclude)
            }

            val payersIds = canPay.map { it.playerId }
            playersRepository.debitBalances(matchId, payersIds, match.ante)

            val totalBet = canPay.size * match.ante
            val lastRound: Round? = roundsRepository.getLastRound(matchId)
            val orderedPayers = canPay.sortedBy { it.seatNumber }

            val starterPlayer =
                if (lastRound == null) {
                    orderedPayers.first()
                } else {
                    orderedPayers.firstOrNull { it.seatNumber > lastRound.starterSeat } ?: orderedPayers.first()
                }

            val roundId =
                roundsRepository.createRound(
                    matchId = matchId,
                    roundIdx = nextRoundIndex,
                    starterSeat = starterPlayer.seatNumber,
                    totalBet = totalBet,
                ) ?: return@run failure(MatchError.CreatingRound)

            matchRepository.updateMatchOnStartRound(
                matchId = matchId,
                currentRound = nextRoundIndex,
                turnPlayerId = starterPlayer.playerId,
            )

            playersRepository.setAllGameState(matchId, Player.GameState.WaitingForTurn) // Atualiza todos para WaitingForTurn
            playersRepository.updatePlayerState(starterPlayer.playerId, Player.GameState.Turn) // Atualiza o starter para Turn

            success(StartRoundOutcome.RoundStarted(nextRoundIndex))
        }

    fun getPlayerHand(
        matchId: UUID,
        user: User,
    ): GetHandResult =
        transactionManager.run {
            val (match, player) =
                when (val res = validateMatchAndPlayer(matchId, user, ts = this, requireTurn = false)) {
                    is Success -> res.value
                    is Failure -> return@run failure(res.value)
                }

            val roundId = roundsRepository.getIdByMatchAndIndex(match.id, match.currentRound!!)!!
            val last =
                playersHandsRepository.getLastHand(roundId, player.id)
                    ?: return@run failure(MatchError.HasNotRolledYet)

            success(last.hand)
        }

    fun getRoundPlayersInfo(matchId: UUID): RoundPlayersInfoResult =
        transactionManager.run {
            val match =
                matchRepository.findMatchByUUID(matchId)
                    ?: return@run failure(MatchError.MatchNotFound)

            if (match.isCompleted) return@run failure(MatchError.MatchAlreadyFinished)
            if (match.currentRound == null) return@run failure(MatchError.NoActiveRound)

            val roundInfo = roundsRepository.getRoundInfo(matchId, match.lobbyId, match.currentRound!!)

            success(roundInfo)
        }


    fun getInfoToUpdate(matchId: UUID): Either<MatchError,UpdateInfo> =
        transactionManager.run{
            val match = matchRepository.findMatchByUUID(matchId) ?: return@run failure(MatchError.MatchNotFound)
            val lobby = lobbiesRepository.findLobbyByUUID(match.lobbyId)?: return@run failure(MatchError.LobbyNotFound)
            val lastRound = roundsRepository.getLastRound(match.id)
            val playersInfo = if(lastRound== null) null else roundsRepository.getRoundInfo(match.id, lobby.id,lastRound.roundIdx)

            return@run success(UpdateInfo(match,lobby,lastRound,playersInfo))
        }

    fun getMatch(matchId: UUID): Either<MatchError,Match> =
        transactionManager.run{
            val match = matchRepository.findMatchByUUID(matchId)

            return@run if(match != null )success(match) else failure(MatchError.MatchNotFound)
        }

    fun getPlayerName(playerId: Int?): String? =
        transactionManager.run{
            return@run if(playerId==null)  null
             else playersRepository.usernameOfPlayer(playerId)
        }
}

data class UpdateInfo(
    val match: Match,
    val lobby: Lobby,
    val round: Round?,
    val info: RoundPlayersInfo?
)