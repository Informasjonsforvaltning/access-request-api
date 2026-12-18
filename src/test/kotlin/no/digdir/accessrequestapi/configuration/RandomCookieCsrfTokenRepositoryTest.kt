package no.digdir.accessrequestapi.configuration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import java.util.Base64

@Tag("unit")
class RandomCookieCsrfTokenRepositoryTest {
    private val repository = RandomCookieCsrfTokenRepository()

    @Test
    fun `deferred token is 256 bits from the repository's own generator`() {
        val token = repository.loadDeferredToken(MockHttpServletRequest(), MockHttpServletResponse()).get()

        assertEquals(32, Base64.getUrlDecoder().decode(token.token).size)
        assertEquals("X-XSRF-TOKEN", token.headerName)
        assertEquals("_csrf", token.parameterName)
        assertNotEquals(token.token, repository.generateToken(MockHttpServletRequest()).token)
    }

    @Test
    fun `saved token is written to the XSRF-TOKEN cookie and loaded back`() {
        val request = MockHttpServletRequest()
        val response = MockHttpServletResponse()
        val token = repository.generateToken(request)

        repository.saveToken(token, request, response)
        request.setCookies(requireNotNull(response.getCookie("XSRF-TOKEN")))

        assertEquals(token.token, repository.loadToken(request)?.token)
    }
}
