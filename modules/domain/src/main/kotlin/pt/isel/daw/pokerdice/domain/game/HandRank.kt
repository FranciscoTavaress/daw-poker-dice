package pt.isel.daw.pokerdice.domain.game

enum class HandRank(val strength: Int) {
    FIVE_OF_A_KIND(8),
    FOUR_OF_A_KIND(7),
    FULL_HOUSE(6),
    STRAIGHT(5),
    THREE_OF_A_KIND(4),
    TWO_PAIR(3),
    ONE_PAIR(2),
    BUST(1),
    ;

    override fun toString(): String =
        name.lowercase()
            .split('_')
            .joinToString(" ") { it.uppercase() }
}

data class EvaluatedHand(
    val rank: HandRank,
    val key: List<Int>,
) {
    companion object {
        fun convert(hand: Hand): EvaluatedHand {
            val ranks = hand.dice.map { it.face.rank }
            val freq = ranks.groupingBy { it }.eachCount() // [6, 6, 4, 4, 4] -> { 6=2, 4=3 }

            // ordenar pelas mais repetidas, e dentro disso as mais altas
            val facesByCount =
                freq.entries // { 6=2, 4=3 } -> [ (4,3), (6,2) ] ; { 2=1, 3=1, 4=1, 5=1, 6=1 } -> [ (6,1), (5,1), (4,1), (3,1), (2,1) ]
                    .sortedWith(
                        compareByDescending<Map.Entry<Int, Int>> { it.value }
                            .thenByDescending { it.key },
                    )

            val counts = facesByCount.map { it.value } // [ (4,3), (6,2) ] -> [3, 2]
            val faces = facesByCount.map { it.key } // [ (4,3), (6,2) ] -> [4, 6]

            val distinctSorted = ranks.distinct().sorted()
            val isStraight = distinctSorted == listOf(1, 2, 3, 4, 5) || distinctSorted == listOf(2, 3, 4, 5, 6)

            val result =
                when {
                    counts[0] == 5 -> EvaluatedHand(HandRank.FIVE_OF_A_KIND, listOf(faces[0]))
                    counts[0] == 4 -> EvaluatedHand(HandRank.FOUR_OF_A_KIND, listOf(faces[0], faces[1]))
                    counts == listOf(3, 2) -> EvaluatedHand(HandRank.FULL_HOUSE, listOf(faces[0], faces[1]))
                    isStraight -> EvaluatedHand(HandRank.STRAIGHT, listOf(distinctSorted.last()))
                    else -> null
                }
            result?.let { return it }

            if (counts[0] == 3) {
                val kickers = faces.drop(1).sortedDescending()
                return EvaluatedHand(HandRank.THREE_OF_A_KIND, listOf(faces[0]) + kickers)
            }

            if (counts.count { it == 2 } == 2) {
                val pairs = facesByCount.filter { it.value == 2 }.map { it.key }.sortedDescending()
                val kicker = facesByCount.first { it.value == 1 }.key
                return EvaluatedHand(HandRank.TWO_PAIR, pairs + kicker)
            }

            if (counts[0] == 2) {
                val pair = faces[0]
                val kickers = faces.drop(1).sortedDescending()
                return EvaluatedHand(HandRank.ONE_PAIR, listOf(pair) + kickers)
            }

            return EvaluatedHand(HandRank.BUST, ranks.sortedDescending())
        }
    }
}
