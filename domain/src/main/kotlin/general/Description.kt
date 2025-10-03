package pt.isel.domain.general

data class Description(val value: String){
    init {
        require(value.isNotBlank()) { "value must not be blank" }
        require(value.split(' ').size >= 2) { "Description should contain at least 2 words" }
        require(value[0].isUpperCase()) { "First letter must be uppercase" }
        require(value.length <= 200) { "Description should not be longer than 200 characters" }
    }
}