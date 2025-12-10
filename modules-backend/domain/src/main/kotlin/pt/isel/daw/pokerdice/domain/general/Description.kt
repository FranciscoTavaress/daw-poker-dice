package pt.isel.daw.pokerdice.domain.general

@JvmInline
value class Description(val value: String) {
    init {
        require(value.isNotBlank()) { "Description cannot be blank" }
    }
}