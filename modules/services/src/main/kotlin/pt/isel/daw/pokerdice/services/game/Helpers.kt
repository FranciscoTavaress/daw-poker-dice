package pt.isel.daw.pokerdice.services.game

import pt.isel.daw.pokerdice.domain.game.EvaluatedHand
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.domain.game.Match
import pt.isel.daw.pokerdice.domain.game.MatchPlayerTurn
import pt.isel.daw.pokerdice.domain.game.Player
import pt.isel.daw.pokerdice.domain.game.PlayerHand
import pt.isel.daw.pokerdice.domain.users.User
import pt.isel.daw.pokerdice.repository.transaction.Transaction
import pt.isel.daw.pokerdice.services.errors.MatchError
import pt.isel.daw.pokerdice.utils.Either
import pt.isel.daw.pokerdice.utils.failure
import pt.isel.daw.pokerdice.utils.success
import java.util.UUID

fun getNextPlayerId(
    rows: List<MatchPlayerTurn>,
    startedSeat: Int,
    currentPlayerId: Int,
): Int? {
    // ativos da ronda atual ordenados por seat
    val activePlayers = rows.filter { it.isActive }.sortedBy { it.seat }
    if (activePlayers.isEmpty()) return null

    // pegar no indice de quem começou a ronda ( startedSeat ) e de seguida cria uma lista começando com starterSeat
    val startIdx = activePlayers.indexOfFirst { it.seat == startedSeat }
    val order = (0 until activePlayers.size).map { activePlayers[(startIdx + it) % activePlayers.size] }

    // descobre o seat do jogador que acabou de jogar
    val currentPlayerSeat = rows.first { it.playerId == currentPlayerId }.seat

    // Encontra onde esta esse seat dentro de order
    val curIdx = order.indexOfFirst { it.seat == currentPlayerSeat }

    // Encontra o primeiro jogador que pode jogar ( na pratica, o proximo a jogar )
    for (step in 1..order.size) {
        val candidate = order[(curIdx + step) % order.size]
        if (candidate.gameState !is Player.GameState.AlreadyPlayed && candidate.gameState !is Player.GameState.Excluded) {
            return candidate.playerId
        }
    }
    return null
}

fun Transaction.finishMatch(
    match: Match,
    winner: Int?,
) {
    this.matchRepository.finishMatch(match.id, winner)
    this.playersRepository.updateAllPlayersState(
        match.lobbyId,
        Player.PlayerState.WaitingInLobby,
        Player.GameState.NotInGame
    )
    this.lobbiesRepository.updateLobbyState(match.lobbyId, Lobby.LobbyState.Full)
}

fun Transaction.usernameOfPlayerId(playerId: Int): String {
    val player = playersRepository.findById(playerId)!!
    return usersRepository.findById(player.userId)!!.username
}

fun validateMatchAndPlayer(
    matchId: UUID,
    user: User,
    ts: Transaction,
    requireTurn: Boolean,
): Either<MatchError, Pair<Match, Player>> {
    val match =
        ts.matchRepository.findMatchByUUID(matchId)
            ?: return failure(MatchError.MatchNotFound)

    val player =
        ts.playersRepository.findByUserIdInMatch(user.id, matchId)
            ?: return failure(MatchError.PlayerNotInThisMatch)

    val hasActiveRound =
        match.currentRound != null &&
            ts.roundsRepository.isRoundInProgress(matchId, match.currentRound!!)

    val err =
        when {
            match.isCompleted -> MatchError.MatchAlreadyFinished
            player.isExcluded -> MatchError.PlayerEliminated
            !hasActiveRound -> MatchError.NoActiveRound
            requireTurn && match.turnPlayerId != player.id -> MatchError.NotPlayerTurn
            else -> null
        }
    err?.let { return failure(it) }

    return success(match to player)
}

fun List<Int>.isNotValid(): Boolean {
    if (this.any { it !in 1..5 }) return true
    if (this.size != this.toSet().size) return true
    return false
}

fun findRoundWinners(hands: List<PlayerHand>): List<Int> {
    val evaluated = hands.associate { it.playerId to EvaluatedHand.convert(it.hand) }

    val bestRankStrength: Int = evaluated.values.maxOf { it.rank.strength } // descobrir qual foi o rank mais alto obtido

    val topRanked: Map<Int, EvaluatedHand> = // retorna um mapa com os jogadores com a melhor jogada
        evaluated.filterValues { it.rank.strength == bestRankStrength }

    val bestKey: List<Int> =
        topRanked.values.map { it.key }
            .reduce { acc, next -> if (compareKeys(next, acc) > 0) next else acc }

    val winners =
        topRanked
            .filterValues { compareKeys(it.key, bestKey) == 0 }
            .keys
            .toList()

    return winners
}

private fun compareKeys(
    key1: List<Int>,
    key2: List<Int>,
): Int {
    for (i in key1.indices) { // ou key2, pois tem o mesmo tamanho
        val a = key1[i]
        val b = key2[i]
        if (a != b) return a - b
    }
    return 0
}
