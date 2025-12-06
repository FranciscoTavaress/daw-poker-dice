package pt.isel.daw.pokerdice.domain.general

@JvmInline
value class Description(val value: String) {
    init {
        require(value.isNotBlank()) { "Description cannot be blank" }
        require(value[0].isUpperCase()) { "Description must be a uppercase letter" }
        require(value.length in MIN_LENGTH..MAX_LENGTH) { "Description must be between $MIN_LENGTH and $MAX_LENGTH characters" }
    }

    companion object {
        const val MIN_LENGTH = 5
        const val MAX_LENGTH = 200
    }
}