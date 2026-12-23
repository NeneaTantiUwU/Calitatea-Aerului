package ro.calitateaaerului;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;

/** Pe server, Caddy primește HTTPS și trimite mai departe prin HTTP (D-015). */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ProxyTest {

    @Value("${local.server.port}")
    int port;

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
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/login"))
                .header("X-Forwarded-For", "203.0.113.7")
                .header("X-Forwarded-Proto", scheme)
                .build();
        try (var client = HttpClient.newHttpClient()) {
            var response = client.send(request, BodyHandlers.discarding());
            assertEquals(200, response.statusCode());
            return response.headers().firstValue("Set-Cookie").orElseThrow();
        }
    }
}
