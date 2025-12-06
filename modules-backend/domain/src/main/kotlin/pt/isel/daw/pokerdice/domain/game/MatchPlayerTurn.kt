package pt.isel.daw.pokerdice.domain.game

data class MatchPlayerTurn(
    val playerId: Int,
    val seat: Int,
    val isActive: Boolean,
    val gameState: Player.GameState,
)
