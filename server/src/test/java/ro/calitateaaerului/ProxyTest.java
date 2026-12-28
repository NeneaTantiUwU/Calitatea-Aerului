package ro.calitateaaerului;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pe server, Caddy primește HTTPS și trimite mai departe prin HTTP (D-015). */
class ProxyTest {

    @Test
    @DisplayName("Când vizitatorul vine prin HTTPS, cookie-ul de sesiune e marcat Secure")
    void secureCookieBehindHttps() throws Exception {
        assertTrue(sessionCookie("https").contains("Secure"));
    }

    @Test
    @DisplayName("Local, prin HTTP, cookie-ul nu e Secure, ca login-ul să meargă")
    void plainCookieOverHttp() throws Exception {
        assertFalse(sessionCookie("http").contains("Secure"));
    }

    private String sessionCookie(String scheme) throws Exception {
        try (var app = new TestApp()) {
            var response = app.browser().get("/login", "X-Forwarded-For", "203.0.113.7", "X-Forwarded-Proto", scheme);
            assertEquals(200, response.statusCode());
            return response.headers().firstValue("Set-Cookie").orElseThrow();
        }
    }
}
