package pt.isel.daw.pokerdice.domain.annotations

import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.primaryConstructor

fun validateAnnotations(instance: Any) {
    val constructor = instance::class.primaryConstructor ?: return

    for (param in constructor.parameters) {
        val property =
            instance::class.members
                .firstOrNull { it.name == param.name }
                ?: continue

        val value = property.call(instance)

        param.findAnnotation<SimpleName>()?.let { annotation ->
            validateSimpleName(param, value, annotation)
        }
        param.findAnnotation<SimpleDescription>()?.let { annotation ->
            validateSimpleDescription(param, value, annotation)
        }
        param.findAnnotation<SimpleNumber>()?.let { annotation ->
            validateSimpleNumber(param, value, annotation)
        }
    }
}
