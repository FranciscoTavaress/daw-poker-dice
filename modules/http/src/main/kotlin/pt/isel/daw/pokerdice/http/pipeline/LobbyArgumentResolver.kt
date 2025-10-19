package pt.isel.daw.pokerdice.http.pipeline

import jakarta.servlet.http.HttpServletRequest
import org.springframework.core.MethodParameter
import org.springframework.stereotype.Component
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer
import org.springframework.web.servlet.HandlerMapping
import pt.isel.daw.pokerdice.domain.game.Lobby
import pt.isel.daw.pokerdice.services.LobbiesService
import java.lang.IllegalStateException

@Component
class LobbyArgumentResolver(
    private val lobbyService: LobbiesService,
) : HandlerMethodArgumentResolver {
    override fun supportsParameter(parameter: MethodParameter): Boolean {
        return parameter.parameterType == Lobby::class.java
    }

    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?,
    ): Any? {
//        val request =
//            webRequest.getNativeRequest(HttpServletRequest::class.java)
//                ?: throw IllegalStateException("TODO")
//
//        val pathVariables =
//            request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE)
//                as? Map<String, String> ?: emptyMap()
//
//        val lobbyId = pathVariables[PATH_VARIABLE_NAME] ?: throw IllegalStateException("TODO")
//
//        return lobbyService.getLobby(lobbyId.toInt())
        TODO()
    }

    companion object {
        const val PATH_VARIABLE_NAME = "lobbyId"
    }
}
