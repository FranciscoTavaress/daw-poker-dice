package pt.isel.daw.pokerdice.domain.game

enum class Face(
    val symbol: Char,
    val rank: Int,
) {
    ACE('A', 6),
    KING('K', 5),
    QUEEN('Q', 4),
    JACK('J', 3),
    TEN('T', 2),
    NINE('9', 1),
    ;

    companion object {
        private val byCode = entries.associateBy { it.symbol }

        fun random(): Face = entries.random()

        fun getFace(symbol: Char): Face = entries.first { it.symbol == symbol }
    }
}
