package pt.isel.daw.pokerdice.http.pipeline

import org.springframework.core.MethodParameter
import org.springframework.stereotype.Component
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer
import pt.isel.daw.pokerdice.http.model.AuthInvitation
import kotlin.jvm.java
import kotlin.text.isBlank
import kotlin.text.removePrefix
import kotlin.text.startsWith
import kotlin.text.trim

@Component
class InvitationCodeArgumentResolver : HandlerMethodArgumentResolver {

    override fun supportsParameter(parameter: MethodParameter): Boolean {
        return parameter.parameterType == AuthInvitation::class.java
    }

    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?
    ): Any? {
        // Get invitation code from Authorization header
        val authHeader = webRequest.getHeader("Authorization")
            ?: throw kotlin.IllegalArgumentException("Authorization header is required")

        if (!authHeader.startsWith("Bearer ")) {
            throw kotlin.IllegalArgumentException("Invalid Authorization header format")
        }

        val invitationCode = authHeader.removePrefix("Bearer ").trim()

        if (invitationCode.isBlank()) {
            throw kotlin.IllegalArgumentException("Invitation code is required")
        }

        return AuthInvitation(invitationCode)
    }
}