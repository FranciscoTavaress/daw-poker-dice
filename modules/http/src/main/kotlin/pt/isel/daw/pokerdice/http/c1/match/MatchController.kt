//package pt.isel.daw.pokerdice.http.c1.match
//
//import org.springframework.http.HttpStatus
//import org.springframework.http.ResponseEntity
//import org.springframework.web.bind.annotation.GetMapping
//import org.springframework.web.bind.annotation.PathVariable
//import org.springframework.web.bind.annotation.PostMapping
//import org.springframework.web.bind.annotation.RequestBody
//import org.springframework.web.bind.annotation.RestController
//import pt.isel.daw.pokerdice.domain.game.EvaluatedHand
//import pt.isel.daw.pokerdice.domain.game.Hand
//import pt.isel.daw.pokerdice.domain.users.AuthenticatedUser
//import pt.isel.daw.pokerdice.http.Uris
//import pt.isel.daw.pokerdice.http.mappers.handler
//import pt.isel.daw.pokerdice.http.mappers.toHttp
//import pt.isel.daw.pokerdice.http.model.play.HandResultOutput
//import pt.isel.daw.pokerdice.http.model.play.InfoOutput
//import pt.isel.daw.pokerdice.http.model.play.MatchIdOutput
//import pt.isel.daw.pokerdice.http.model.play.ReRollInputModel
//import pt.isel.daw.pokerdice.services.game.MatchService
//import pt.isel.daw.pokerdice.utils.mapSuccess
//import java.util.UUID
//
//@RestController
//class MatchController(
//    private val matchServices: MatchService,
//    private val matchSse: MatchSse
//) {
//    @PostMapping(Uris.Match.CREATE)
//    fun createMatch(
//        @PathVariable lobbyId: UUID,
//        authUser: AuthenticatedUser,
//    ): ResponseEntity<*> {
//        val result = matchServices.createMatch(authUser.user, lobbyId)
//            .mapSuccess { matchId -> MatchIdOutput(matchId) }
//
//        return handler(result, HttpStatus.CREATED) { error -> error.toHttp() }
//    }
//
//
//    @PostMapping(Uris.Match.PLAY)
//    fun rollDice(
//        @PathVariable matchId: UUID,
//        authUser: AuthenticatedUser,
//    ): ResponseEntity<*> {
//        val result = matchServices.play(matchId, authUser.user, holdDicePositions = null)
//            .mapSuccess { hand ->
//                    val data = handToOutput(hand)
//                    matchSse.broadcastToMatch(
//                        matchId,
//                        "player-roll",
//                        mapOf("player" to authUser.user.username, "hand" to data)
//                    )
//                    data
//               }
//
//        return handler(result, HttpStatus.OK) { error -> error.toHttp() }
//    }
//
//    @PostMapping(Uris.Match.PLAY_AGAIN)
//    fun rollDiceAgain(
//        @PathVariable matchId: UUID,
//        @RequestBody holdDiceInput: ReRollInputModel,
//        authUser: AuthenticatedUser,
//    ): ResponseEntity<*> {
//        val result = matchServices.play(matchId, authUser.user, holdDiceInput.holdDices)
//            .mapSuccess { newHand -> handToOutput(newHand) }
//
//        return handler(result, HttpStatus.OK) { error -> error.toHttp() }
//    }
//
//    @PostMapping(Uris.Match.HOLD_DICES)
//    fun holdDices(
//        @PathVariable matchId: UUID,
//        authUser: AuthenticatedUser,
//    ): ResponseEntity<*> {
//        val result = matchServices.endPlay(matchId, authUser.user)
//            .mapSuccess { finalHand ->
//                val data = handToOutput(finalHand)
//                matchSse.broadcastToMatch(
//                    matchId,
//                    "player-end-turn",
//                    mapOf(
//                        "player" to authUser.user.username,
//                        "hand" to data
//                    )
//                )
//                data
//            }
//
//        return handler(result, HttpStatus.OK) { error -> error.toHttp() }
//    }
//
//    @PostMapping(Uris.Match.COMPLETE_ROUND)
//    fun completeRound(
//        @PathVariable matchId: UUID,
//    ): ResponseEntity<*> {
//        val result = matchServices.completeRound(matchId)
//            .mapSuccess { msg ->
//                val info = InfoOutput(msg)
//                matchSse.broadcastToMatch(matchId, "round-complete", info)
//                info
//            }
//
//        return handler(result, HttpStatus.OK) { error -> error.toHttp() }
//    }
//
//    @PostMapping(Uris.Match.BEGIN_ROUND)
//    fun startRound(
//        @PathVariable matchId: UUID,
//    ): ResponseEntity<*> {
//        val result = matchServices.startRound(matchId)
//            .mapSuccess {
//                matchSse.broadcastToMatch(
//                    matchId,
//                    "round-start",
//                    mapOf("matchId" to matchId)
//                )
//                it
//            }
//
//        return handler(result, HttpStatus.OK) { error -> error.toHttp() }
//    }
//
//
//    @GetMapping(Uris.Match.HAND)
//    fun getPlayerHand(
//        @PathVariable matchId: UUID,
//        authUser: AuthenticatedUser,
//    ): ResponseEntity<*> =
//        handler(matchServices.getPlayerHand(matchId, authUser.user), HttpStatus.OK) {
//                error ->
//            error.toHttp()
//        }
//
//
//    @GetMapping(Uris.Match.ROUND_INFO)
//    fun getRoundPlayersInfo(
//        @PathVariable matchId: UUID,
//    ): ResponseEntity<*> =
//        handler(matchServices.getRoundPlayersInfo(matchId), HttpStatus.OK) {
//                error ->
//            error.toHttp()
//        }
//
//
//
//    private fun handToOutput(hand: Hand): HandResultOutput {
//        return HandResultOutput(
//            hand = hand.dice.map { it.face.name },
//            handRank = EvaluatedHand.convert(hand).rank.toString()
//        )
//    }
//}
