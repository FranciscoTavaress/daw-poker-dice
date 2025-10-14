package pt.isel.daw.pokerdice.domain.sketch

import kotlin.collections.filter

class Hand(
    val nrOfDices: Int = 5,
) {
    var diceHand =(1..nrOfDices).associateWith{ PokerDice() }
        private set
/*
    fun reroll(toRoll: IntArray = intArrayOf(nrOfDices)) {
        toRoll
            .distinct()
            .filter { it in diceHand.keys }
            .forEach { diceHand[it]!!.roll() }
    }

    val handPoints: Int
        get() = diceHand.values.sumOf { it.face.points }

    val handSet: String
        get() = diceHand.values.joinToString(" ") { "${it.face.symbol}" }
*/
}