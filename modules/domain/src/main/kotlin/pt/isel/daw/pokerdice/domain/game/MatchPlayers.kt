package pt.isel.daw.pokerdice.domain.game

import java.util.UUID

data class MatchPlayers (
    val id: Int,
    val playerId: UUID,
    val seatNumber: Int,
    val isActive: Boolean
)