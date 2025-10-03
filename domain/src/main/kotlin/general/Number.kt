package pt.isel.domain.general

data class Number (val value: Int){
    init {
        require(value > 0) { "value must be positive" }
    }
}
fun Number.isMultipleOf(num: Number): Boolean = this.value % num.value == 0