package pt.isel.daw.pokerdice.domain.sketch

class PokerDice() {
    var face: Face = Face.entries.random()
        private set

    companion object {
        fun rollDice() {
            face = Face.entries.random()
        }
    }
}