package pt.isel.daw.pokerdice.domain.general

@JvmInline
value class Name(val value: String) {
    init {
        require(value.length in MIN_LENGTH..MAX_LENGTH) { "Name must have $MIN_LENGTH-$MAX_LENGTH letters" }
        require(value.isNotBlank()) { "Name cannot be blank" }
        require(value[0].isUpperCase()) { "Name must start with an uppercase letter" }
    }

    companion object {
        const val MIN_LENGTH = 2
        const val MAX_LENGTH = 20
    }
}