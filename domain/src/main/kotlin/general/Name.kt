package pt.isel.domain.general

data class Name(val value: String) {
    init {
        require(value.isNotBlank()) { "value must not be blank" }
        require(value.length >= 2) { "Name should contain at least 2 characters" }
        require(value[0].isUpperCase()) { "First letter must be uppercase" }
        require(value.length <= 25) { "Name should not be longer than 25 characters" }
    }
}