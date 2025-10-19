package pt.isel.daw.pokerdice.domain.annotations

import kotlin.reflect.KParameter

@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class SimpleDescription(
    val maxLength: Int = 500,
)

@Throws(IllegalArgumentException::class)
fun validateSimpleDescription(
    param: KParameter,
    value: Any?,
    annotation: SimpleDescription,
) {
    val str = value as? String ?: throw IllegalArgumentException("${param.name} must be a String")

    require(str.isNotBlank()) { "${param.name} must not be blank" }

    val maxLength = annotation.maxLength
    require(str.length <= maxLength) { "${param.name} must be at most $maxLength characters" }
}
