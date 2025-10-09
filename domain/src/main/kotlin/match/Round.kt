package pt.isel.domain.match

data class Round(
    var round: Int,
    var currentTurn: Player,
    val maxRounds: Int,
)