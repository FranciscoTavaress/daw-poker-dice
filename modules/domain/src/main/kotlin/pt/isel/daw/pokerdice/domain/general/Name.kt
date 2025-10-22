package pt.isel.daw.pokerdice.domain.general

data class Name(val value: String) {
    init {
        require(value.length in MIN_LENGTH..MAX_LENGTH) { "Name must have $MIN_LENGTH-$MAX_LENGTH letters" }
        require(value.isNotBlank()) { "Name cannot be blank" }
        require(value[0].isUpperCase()) { "Name must start with an uppercase letter" }
        // require(value.all { it.isLetter() }) { "Name must contain only letters" }
    }

    companion object {
        const val MIN_LENGTH = 2
        const val MAX_LENGTH = 20
    }
}
