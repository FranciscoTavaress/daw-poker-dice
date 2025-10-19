package pt.isel.daw.pokerdice.domain.game

data class TurnRow(
    val playerId: Int,
    val seat: Int,
    val isActive: Boolean,
    val gameState: Player.GameState,
)
