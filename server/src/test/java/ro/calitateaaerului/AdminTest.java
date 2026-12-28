package ro.calitateaaerului;

import static org.assertj.core.api.Assertions.assertThat;
import static ro.calitateaaerului.TestApp.location;

import com.jayway.jsonpath.JsonPath;
import java.net.http.HttpResponse;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ro.calitateaaerului.TestApp.Browser;

class AdminTest {

    TestApp app;
    Browser visitor;
    Browser user;
    Browser admin;

    @BeforeEach
    void start() throws Exception {
        app = new TestApp();
        visitor = app.browser();
        user = app.signedIn("ana@example.com", "USER");
        admin = app.signedIn("admin@example.com", "ADMIN");
    }

    @AfterEach
    void stop() {
        app.close();
    }

    private static HttpResponse<String> setActive(Browser browser, int sensorId, boolean active) throws Exception {
        return browser.post("/admin/sensors/" + sensorId + "/active", "active", String.valueOf(active));
    }

    private int activeSensors() throws Exception {
        return app.count("SELECT count(*) FROM sensors WHERE active");
    }

    private List<Object> sensor93201() throws Exception {
        return JsonPath.read(visitor.get("/api/sensors").body(), "$[?(@.id == 93201)]");
    }

    @Test
    @DisplayName("administrarea: fără cont trimite la login, utilizatorul primește 403, administratorul intră")
    void access() throws Exception {
        assertThat(location(visitor.get("/admin"))).isEqualTo("/login");
        assertThat(user.get("/admin").statusCode()).isEqualTo(403);
        assertThat(admin.get("/admin").statusCode()).isEqualTo(200);
    }

    @Test
    @DisplayName("după login ajungi la pagina cerută înainte")
    void returnsToRequestedPage() throws Exception {
        visitor.get("/admin");
        assertThat(location(visitor.login("admin@example.com", "parola-de-test"))).isEqualTo("/admin");
    }

    @Test
    @DisplayName("administratorul oprește un senzor, iar acesta dispare din API; apoi îl pornește la loc")
    void adminStopsSensor() throws Exception {
        assertThat(location(setActive(admin, 93201, false))).isEqualTo("/admin");
        assertThat(sensor93201()).isEmpty();

        assertThat(location(setActive(admin, 93201, true))).isEqualTo("/admin");
        assertThat(sensor93201()).isNotEmpty();
    }

    @Test
    @DisplayName("un utilizator obișnuit nu poate opri un senzor, nici trimițând cererea direct")
    void userCannotStopSensor() throws Exception {
        assertThat(setActive(user, 93201, false).statusCode()).isEqualTo(403);
        assertThat(location(setActive(visitor, 93201, false))).isEqualTo("/login");
        assertThat(activeSensors()).isEqualTo(5);
    }

    @Test
    @DisplayName("fără protecția CSRF, nici administratorul nu poate opri un senzor")
    void csrfIsRequired() throws Exception {
        assertThat(admin.postWithoutToken("/admin/sensors/93201/active", "active", "false").statusCode()).isEqualTo(403);
        assertThat(activeSensors()).isEqualTo(5);
    }

    @Test
    @DisplayName("un senzor inexistent dă 404")
    void unknownSensor() throws Exception {
        assertThat(setActive(admin, 7, false).statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("jurnalul arată eroarea ca text, fără să execute cod din ea (XSS)")
    void journalIsEscaped() throws Exception {
        app.database.update("INSERT INTO ingestion_runs (sensor_id, started_at, saved, changed, error) VALUES (93201, now(), 0, 0, '<script>alert(1)</script>')");
        assertThat(admin.get("/admin").body())
                .contains("&lt;script&gt;alert(1)&lt;/script&gt;")
                .doesNotContain("<script>alert(1)");
    }
}
