package pt.isel.daw.pokerdice.domain.game

data class Hand(
    val dice: List<Dice>,
) {
    companion object {
        fun fresh(): Hand = Hand(List(5) { Dice.rollNew() })

        fun fromString(hand: String): Hand = Hand(dice = hand.map { Dice(Face.getFace(it)) })
    }

    init {
        require(dice.size == 5) { "Hand must have 5 dice" }
    }

    override fun toString(): String {
        return dice.joinToString(separator = "") { it.face.symbol.toString()}
    }

    fun reRoll(holds: List<Int>): Hand {
        require(holds.all { it in 1..5 }) { "Indices must be between 1 and 5" }
        val newDice =
            dice.mapIndexed { idx, dice ->
                val diceNumber = idx + 1
                if (diceNumber in holds) dice else dice.roll()
            }
        return Hand(newDice)
    }

    fun handPoints(): Int {
        val faces = dice.map { it.face }
        val faceCounts = faces.groupingBy { it }.eachCount()
        val faceRanks = faces.map { it.rank }.sortedDescending()

        return when {
            isFiveOfAKind(faceCounts) -> 50
            isFourOfAKind(faceCounts) -> 40
            isFullHouse(faceCounts) -> 30
            isStraight(faceRanks) -> 25
            isThreeOfAKind(faceCounts) -> 20
            isTwoPairs(faceCounts) -> 15
            isOnePair(faceCounts) -> 10
            else -> 0
        }
    }
}

private fun isFiveOfAKind(faceCounts: Map<Face, Int>): Boolean {
    return faceCounts.size == 1
}

private fun isFourOfAKind(faceCounts: Map<Face, Int>): Boolean {
    return faceCounts.any { it.value == 4 }
}

private fun isFullHouse(faceCounts: Map<Face, Int>): Boolean {
    return faceCounts.size == 2 && faceCounts.any { it.value == 3 }
}

private fun isStraight(faceRanks: List<Int>): Boolean {
    // Check for both possible straights: A-K-Q-J-10 and K-Q-J-10-9
    val highStraight = listOf(6, 5, 4, 3, 2) // A-K-Q-J-10
    val lowStraight = listOf(5, 4, 3, 2, 1) // K-Q-J-10-9

    return faceRanks == highStraight || faceRanks == lowStraight
}

private fun isThreeOfAKind(faceCounts: Map<Face, Int>): Boolean {
    return faceCounts.any { it.value == 3 } && faceCounts.size == 3
}

private fun isTwoPairs(faceCounts: Map<Face, Int>): Boolean {
    return faceCounts.count { it.value == 2 } == 2
}

private fun isOnePair(faceCounts: Map<Face, Int>): Boolean {
    return faceCounts.count { it.value == 2 } == 1 && faceCounts.size == 4
}
