package pt.isel.daw.pokerdice.domain.game

data class ActivePlayerMatch(
    val playerId: Int,
    val seatNumber: Int,
    val balance: Int,
)
