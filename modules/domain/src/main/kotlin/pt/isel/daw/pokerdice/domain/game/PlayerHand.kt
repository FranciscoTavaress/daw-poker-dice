package pt.isel.daw.pokerdice.domain.game

data class PlayerHand(
    val roundId: Int,
    val playerId: Int,
    val numTry: Int,
    val hand: Hand,       // "AKAT9"
    val holdMask: Int?,            // NULL até sabermos a transição
    val createdAt: Long,
)