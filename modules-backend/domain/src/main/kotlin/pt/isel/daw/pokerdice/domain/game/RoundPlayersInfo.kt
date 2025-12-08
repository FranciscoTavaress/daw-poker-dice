package pt.isel.daw.pokerdice.domain.game

data class RoundPlayersInfo(
    val roundIdx: Int,
    val totalBet: Int,
    val players: List<PlayerHandInfo>,
) {
    data class PlayerHandInfo(
        val username: String,
        val hand: List<String>,
        val handRank: String,
        val balance: Int,
        val gameState: String,
        val numOfPlays: Int
    )
}
