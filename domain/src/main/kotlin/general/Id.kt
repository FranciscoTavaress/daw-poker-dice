package pt.isel.domain.general

data class Id(val value: Int) {
    init{
        require(value >= 0) { "value must be greater or equal than 0" }
    }
}