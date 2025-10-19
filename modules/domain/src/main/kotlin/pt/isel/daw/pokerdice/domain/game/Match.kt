package pt.isel.daw.pokerdice.domain.game

import pt.isel.daw.pokerdice.domain.game.Player.PlayerState
import java.util.UUID

data class Match(
    val id: UUID,
    val lobbyId: UUID,
    val status: MatchStatus,
    val totalRounds: Int,
    val ante: Int,
    val currentRound: Int?,
    val turnPlayerId: Int?,
    val winner: Int?,
    val createdAt: Long,
    val updatedAt: Long
) {
    val isStarted get() = status is MatchStatus.Started
    val isCompleted get() = status is MatchStatus.Completed

    sealed class MatchStatus{
        data object Started : MatchStatus()
        data object Completed : MatchStatus()

        fun toDbValue() : String = when(this) {
            Started -> "started"
            Completed -> "completed"
        }

        companion object {
            fun fromDbState(value: String): MatchStatus = when (value) {
                "started" -> Started
                "completed" -> Completed
                else -> throw IllegalArgumentException("Invalid match state: $value")
            }
        }
    }

}