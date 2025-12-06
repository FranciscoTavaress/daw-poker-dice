package pt.isel.daw.pokerdice.domain.game

data class Dice(
    val face: Face,
) {
    fun roll(): Dice = Dice(Face.random())

    companion object {
        fun rollNew(): Dice = Dice(Face.random())
    }
}
