package pt.isel.daw.pokerdice.domain.annotations

import kotlin.reflect.KParameter

@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class SimpleNumber(
    val validStart: Int = 0,
)

@Throws(IllegalArgumentException::class)
fun validateSimpleNumber(
    param: KParameter,
    value: Any?,
    annotation: SimpleNumber,
) {
    val str = value as? Int ?: throw IllegalArgumentException("${param.name} must be a Int")

    require(str >= annotation.validStart) { "${param.name} must be greater than or equal to ${annotation.validStart}" }
}
