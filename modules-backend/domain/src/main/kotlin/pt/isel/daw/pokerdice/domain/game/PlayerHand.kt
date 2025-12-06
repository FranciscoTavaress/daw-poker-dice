package pt.isel.daw.pokerdice.domain.game

data class PlayerHand(
    val roundId: Int,
    val playerId: Int,
    var numTry: Int,
    val hand: Hand,
    var holdMask: Int?,
    val createdAt: Long,
)
