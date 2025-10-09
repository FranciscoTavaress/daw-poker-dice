package pt.isel.domain.match

import pt.isel.domain.general.Id

data class Player(
    val id: Id,
    var state: PlayerState = PlayerState.PLAYING,
    var balance: Double,
    val hand: MutableList<Dice>
)

