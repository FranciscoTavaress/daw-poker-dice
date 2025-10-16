package pt.isel.daw.pokerdice.domain.game

data class Hand(
    val dice: List<Dice>
) {

    init {
        require(dice.size == 5) { "Hand must have 5 dice"}
    }

    fun reRoll(holds: List<Int>) : Hand {
        require(holds.all { it in 1..5 }) { "Indices must be between 1 and 5" }
        val newDice = dice.mapIndexed { idx, dice ->
            val diceNumber = idx + 1
            if(diceNumber in holds) dice else dice.roll()
        }
        return Hand(newDice)
    }

    companion object {
        fun fresh() : Hand = Hand(List(5) { Dice.rollNew() })

        fun fromString(hand: String) : Hand {
            val diceList = hand.map { char ->
                val symbol = when (char) {
                    'A' -> "A"
                    'K' -> "K"
                    'Q' -> "Q"
                    'J' -> "J"
                    'T' -> "10"   // 'T' representa o 10
                    '9' -> "9"
                    else -> throw IllegalArgumentException("Invalid face symbol: $char")
                }
                Dice(Face.getFace(symbol))
            }
            return Hand(diceList)
        }
    }

    override fun toString(): String {
        return dice.joinToString(separator = "") { die ->
            when (die.face.symbol) {
                "10" -> "T"
                else -> die.face.symbol.first().uppercase()
            }
        }
    }
}

