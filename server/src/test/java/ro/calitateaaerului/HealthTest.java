package ro.calitateaaerului;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ro.calitateaaerului.TestApp.Browser;

class HealthTest {

    @Test
    @DisplayName("/health răspunde 200 când baza de date merge")
    void databaseUp() throws Exception {
        try (var app = new TestApp()) {
            var response = app.browser().get("/health");
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.body()).isEqualTo("{\"status\":\"ok\"}");
        }
    }

    @Test
    @DisplayName("/health răspunde 503, fără detalii interne, când baza de date nu merge")
    void databaseDown() throws Exception {
        var server = new WebServer(0, Routes.of(new Database("jdbc:postgresql://localhost:1/nimic", "postgres", "secret"), Clock.systemUTC()));
        server.start();
        try {
            var browser = new Browser("http://localhost:" + server.port());
            var response = browser.get("/health");
            assertThat(response.statusCode()).isEqualTo(503);
            assertThat(response.body()).isEqualTo("{\"status\":\"error\"}");

            var sensors = browser.get("/api/sensors");
            assertThat(sensors.statusCode()).isEqualTo(500);
            assertThat(sensors.body()).doesNotContain("localhost", "nimic", "Exception");
        } finally {
            server.stop();
        }
    }
}
