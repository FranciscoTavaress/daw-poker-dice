package pt.isel.daw.pokerdice.domain.game

class Hand {

    companion object {

        val newFace: Face get() = Face.entries.random()

        fun handPoints(hand: String): Int =
            hand.map { s -> Face.entries.find { it.symbol == s }?.points ?: 0 }.sum()

    }

    enum class Face(val points: Int, val symbol: Char) {
        ACE(14, 'A'),
        KING(13, 'K'),
        QUEEN(12, 'Q'),
        JACK(11, 'J'),
        TEN(10, 'T'),
        NINE(9, '9'),
    }
}