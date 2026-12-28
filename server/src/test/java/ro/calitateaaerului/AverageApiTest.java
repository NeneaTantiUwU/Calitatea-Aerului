package ro.calitateaaerului;

import static org.assertj.core.api.Assertions.assertThat;
import static ro.calitateaaerului.TestApp.NOW;

import com.jayway.jsonpath.JsonPath;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** De la măsurători până la API. „Acum” e 2026-12-22 12:20 UTC, deci ultima oră încheiată e 11:00. */
class AverageApiTest {

    TestApp app;
    AverageRepository averages;

    @BeforeEach
    void start() throws Exception {
        app = new TestApp();
        averages = new AverageRepository(app.database);
    }

    @AfterEach
    void stop() {
        app.close();
    }

    /** O măsurătoare la fiecare 5 minute, din interval. */
    private void save(int sensorId, double value, String from, String to) throws SQLException {
        app.database.update("""
                INSERT INTO measurements (sensor_id, pollutant, value, measured_at)
                SELECT ?, 'PM2.5', ?, t FROM generate_series(?::timestamptz, ?::timestamptz - interval '1 second', '5 minutes') t""",
                sensorId, value, from, to);
    }

    private <T> T read(int sensorId, int days, String jsonPath) throws Exception {
        var response = app.browser().get("/api/sensors/" + sensorId + "/averages?days=" + days);
        assertThat(response.statusCode()).isEqualTo(200);
        return JsonPath.read(response.body(), jsonPath);
    }

    @Test
    @DisplayName("pauza de la sursă apare ca ore goale, nu dispare din listă")
    void gapIsVisible() throws Exception {
        save(93201, 20, "2026-12-21T12:00:00Z", "2026-12-22T02:00:00Z");
        save(93201, 32, "2026-12-22T06:00:00Z", "2026-12-22T12:20:00Z");
        averages.refresh(NOW);

        assertThat(this.<Integer>read(93201, 1, "$.pollutants[1].hours.length()")).isEqualTo(24);
        assertThat(this.<List<String>>read(93201, 1, "$.pollutants[1].hours[?(@.average == null)].hour"))
                .containsExactly("2026-12-22T02:00:00Z", "2026-12-22T03:00:00Z", "2026-12-22T04:00:00Z", "2026-12-22T05:00:00Z");
        // 14 ore cu 20 și 6 ore cu 32
        assertThat(this.<Map<String, Object>>read(93201, 1, "$.pollutants[1].last24Hours")).isEqualTo(Map.of("average", 23.6, "validHours", 20));
        assertThat(this.<Map<String, Object>>read(93201, 1, "$.pollutants[1].hours[23]")).containsEntry("hour", "2026-12-22T11:00:00Z")
                .containsEntry("average", 32.0).containsEntry("coverage", 100).containsEntry("suspect", 0).containsEntry("last24Hours", 23.6);
    }

    @Test
    @DisplayName("un senzor care o ia razna e comparat cu ceilalți și scos din medie")
    void outlier() throws Exception {
        for (int neighbour : List.of(69696, 92577, 93198)) {
            save(neighbour, 12, "2026-12-22T10:00:00Z", "2026-12-22T12:00:00Z");
        }
        save(93201, 12, "2026-12-22T10:00:00Z", "2026-12-22T11:55:00Z");
        save(93201, 400, "2026-12-22T11:55:00Z", "2026-12-22T12:00:00Z");
        averages.refresh(NOW);

        assertThat(this.<Map<String, Object>>read(93201, 1, "$.pollutants[1].hours[23]"))
                .containsEntry("average", 12.0).containsEntry("coverage", 91).containsEntry("suspect", 1);
        assertThat(app.count("SELECT count(*) FROM measurements WHERE value = 400")).as("valoarea brută rămâne").isEqualTo(1);
    }

    @Test
    @DisplayName("recalcularea nu dublează orele și preia valorile schimbate de Open-Meteo")
    void refreshIsRepeatable() throws Exception {
        app.saveMeasurement(1, "PM2.5", "10", "2026-12-22T11:00:00Z");
        app.saveMeasurement(1, "PM2.5", "99", "2026-12-22T12:00:00Z"); // ora în curs nu intră
        averages.refresh(NOW);
        app.database.update("UPDATE measurements SET value = 14 WHERE value = 10");
        averages.refresh(NOW);

        assertThat(app.count("SELECT count(*) FROM hourly_averages")).isEqualTo(1);
        assertThat(this.<Double>read(1, 1, "$.pollutants[1].hours[23].average")).isEqualTo(14.0);
    }

    @Test
    @DisplayName("fără date, calculul nu dă eroare, iar API-ul arată doar ore goale")
    void noData() throws Exception {
        averages.refresh(NOW);
        assertThat(this.<List<Object>>read(93201, 7, "$.pollutants[0].hours[?(@.average != null)]")).isEmpty();
        assertThat(this.<Integer>read(93201, 7, "$.pollutants[0].hours.length()")).isEqualTo(168);
    }

    @Test
    @DisplayName("perioada sau senzorul greșit primesc un mesaj clar")
    void badRequest() throws Exception {
        assertThat(app.browser().get("/api/sensors/93201/averages?days=5").statusCode()).isEqualTo(400);
        assertThat(app.browser().get("/api/sensors/7/averages").statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("30 de zile se încarcă sub o secundă")
    void thirtyDaysAreFast() throws Exception {
        save(93201, 20, "2026-11-21T00:00:00Z", "2026-12-22T12:00:00Z");
        averages.refresh(NOW);
        var browser = app.browser();
        browser.get("/health");
        long start = System.nanoTime();
        browser.get("/api/sensors/93201/averages?days=30");
        assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(1));
        assertThat(this.<Integer>read(93201, 30, "$.pollutants[1].hours.length()")).isEqualTo(720);
    }
}
