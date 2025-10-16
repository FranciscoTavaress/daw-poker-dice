package pt.isel.daw.pokerdice.domain.game


// ajuda a inteligencia artificial (01101) -> (1,3,4)
object HoldMask {

    /**
     * Converte uma lista de índices (1-based, ex: [1,3,5])
     * numa máscara de bits (ex: 10101 -> 21).
     */
    fun fromList(indices: List<Int>): Int {
        require(indices.all { it in 1..5 }) { "Dice indices must be between 1 and 5" }
        return indices.fold(0) { acc, i -> acc or (1 shl (i - 1)) }
    }

    /**
     * Converte uma máscara (ex: 0b11011 = 27)
     * numa lista de índices (1-based, ex: [1,2,4,5]).
     */
    fun toList(mask: Int): List<Int> {
        require(mask in 0..31) { "Hold mask must be between 0 and 31" }
        return (1..5).filter { i -> (mask shr (i - 1)) and 1 == 1 }
    }

    /**
     * Devolve a máscara como string binária legível (ex: "11011").
     */
    fun toBinaryString(mask: Int): String =
        mask.toString(2).padStart(5, '0')
}

