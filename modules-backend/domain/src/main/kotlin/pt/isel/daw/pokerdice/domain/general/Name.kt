package pt.isel.daw.pokerdice.domain.general

@JvmInline
value class Name(val value: String) {
    init {
        require(value.isNotBlank()) { "Name cannot be blank" }
    }
}