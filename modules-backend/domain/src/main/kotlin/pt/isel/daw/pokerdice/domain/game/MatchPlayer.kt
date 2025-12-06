package pt.isel.daw.pokerdice.domain.game

import java.util.UUID

data class MatchPlayer(
    val matchId: UUID,
    val playerId: Int,
    val seatNumber: Int,
    var isActive: Boolean,
)
