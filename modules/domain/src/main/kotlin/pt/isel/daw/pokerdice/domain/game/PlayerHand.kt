package pt.isel.daw.pokerdice.domain.game

data class PlayerHand(
    val roundId: Int,
    val playerId: Int,
    var numTry: Int,
    val hand: Hand,       // "AKAT9"
    var holdMask: Int?,            // NULL até sabermos a transição
    val createdAt: Long,
)