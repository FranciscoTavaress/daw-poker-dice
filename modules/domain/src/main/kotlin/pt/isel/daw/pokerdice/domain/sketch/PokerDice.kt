package pt.isel.daw.pokerdice.domain.sketch

class PokerDice() {
    var face: Face = Face.entries.random()
        private set

    fun roll() {
        face = Face.entries.random()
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