package pt.isel.daw.pokerdice.domain.annotations

import kotlin.reflect.KParameter

@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class SimpleName(
    val maxLength: Int = 50,
    val allowSpaces: Boolean = true,
)

@Throws(IllegalArgumentException::class)
fun validateSimpleName(
    param: KParameter,
    value: Any?,
    annotation: SimpleName,
) {
    val str = value as? String ?: throw IllegalArgumentException("${param.name} must be a String")

    require(str.isNotBlank()) { "${param.name} must not be blank" }

    val maxLength = annotation.maxLength
    require(str.length <= maxLength) { "${param.name} must be at most $maxLength characters" }

    val regex =
        if (annotation.allowSpaces) {
            Regex("^[A-Z][a-zA-Z ]*$")
        } else {
            Regex("^[A-Z][a-zA-Z]*$")
        }

    require(regex.matches(str)) {
        "$param.name must start with a capital letter and contain only letters" +
            (if (annotation.allowSpaces) " and spaces" else "")
    }
}
