package no.digdir.accessrequestapi.configuration

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.web.csrf.CookieCsrfTokenRepository
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.security.web.csrf.CsrfTokenRepository
import org.springframework.security.web.csrf.DefaultCsrfToken
import java.security.SecureRandom
import java.util.Base64

class RandomCookieCsrfTokenRepository : CsrfTokenRepository {
    private val delegate = CookieCsrfTokenRepository.withHttpOnlyFalse()
    private val secureRandom = SecureRandom()

    override fun generateToken(request: HttpServletRequest): CsrfToken {
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        val token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        return DefaultCsrfToken(HEADER_NAME, PARAMETER_NAME, token)
    }

    override fun saveToken(token: CsrfToken?, request: HttpServletRequest, response: HttpServletResponse) =
        delegate.saveToken(token, request, response)

    override fun loadToken(request: HttpServletRequest): CsrfToken? = delegate.loadToken(request)

    companion object {
        private const val HEADER_NAME = "X-XSRF-TOKEN"
        private const val PARAMETER_NAME = "_csrf"
    }
}
