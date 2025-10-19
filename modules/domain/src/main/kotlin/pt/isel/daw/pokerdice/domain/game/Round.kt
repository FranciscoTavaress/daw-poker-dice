package pt.isel.daw.pokerdice.domain.game

import java.util.UUID

data class Round(
    val id: Int,
    val matchId: UUID,
    val roundIdx: Int,
    val starterSeat: Int,
    val totalBet: Int,
    val state: RoundState,
    var winnerId: Int?,
    val createdAt: Long,
    val updatedAt: Long,
) {
    sealed class RoundState {
        data object InProgress : RoundState()

        data object Done : RoundState()

        companion object {
            fun fromDb(value: String): RoundState =
                when (value) {
                    "in_progress" -> InProgress
                    "done" -> Done
                    else -> throw IllegalArgumentException("Invalid round state: $value")
                }
        }
    }
}
