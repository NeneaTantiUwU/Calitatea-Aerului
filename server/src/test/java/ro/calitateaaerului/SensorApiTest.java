package ro.calitateaaerului;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

class SensorApiTest {

    TestApp app;

    @BeforeEach
    void start() throws Exception {
        app = new TestApp();
    }

    @AfterEach
    void stop() {
        app.close();
    }

    private void onlySensor(int id) throws Exception {
        app.database.update("UPDATE sensors SET active = (id = ?)", id);
    }

    private <T> T read(String jsonPath) throws Exception {
        return JsonPath.read(app.browser().get("/api/sensors").body(), jsonPath);
    }

    @Test
    @DisplayName("întoarce ultima valoare a fiecărui poluant, cu ora ei în UTC")
    void latestValue() throws Exception {
        onlySensor(93201);
        app.saveMeasurement(93201, "PM2.5", "12.5", "2026-12-22T10:00:00Z");
        app.saveMeasurement(93201, "PM2.5", "30", "2026-12-22T09:00:00Z");
        app.saveMeasurement(93201, "PM10", "0", "2026-12-22T11:00:00+02:00");

        var response = app.browser().get("/api/sensors");
        assertThat(response.statusCode()).isEqualTo(200);
        JSONAssert.assertEquals("""
                [{
                  "id": 93201, "source": "Sensor.Community", "kind": "measured",
                  "latitude": 46.7671, "longitude": 23.5964,
                  "latest": [
                    {"pollutant": "PM10", "value": 0, "measuredAt": "2026-12-22T09:00:00Z"},
                    {"pollutant": "PM2.5", "value": 12.5, "measuredAt": "2026-12-22T10:00:00Z"}
                  ]
                }]""", response.body(), JSONCompareMode.STRICT);
    }

    @Test
    @DisplayName("Open-Meteo apare ca estimare, senzorii ca măsurători (D-011)")
    void kind() throws Exception {
        assertThat(this.<Integer>read("$.length()")).isEqualTo(5);
        assertThat(this.<List<String>>read("$[?(@.source == 'Open-Meteo')].kind")).containsExactly("estimated");
        assertThat(this.<List<Integer>>read("$[?(@.kind == 'measured')].id")).containsExactly(69696, 92577, 93198, 93201);
    }

    @Test
    @DisplayName("un senzor fără date apare fără valori, nu cu zero")
    void noData() throws Exception {
        onlySensor(93198);
        assertThat(this.<Integer>read("$[0].id")).isEqualTo(93198);
        assertThat(this.<List<Object>>read("$[0].latest")).isEmpty();
    }

    @Test
    @DisplayName("un senzor cu un singur poluant îl arată doar pe acela")
    void onePollutant() throws Exception {
        onlySensor(93198);
        app.saveMeasurement(93198, "PM10", "7", "2026-12-22T10:00:00Z");
        assertThat(this.<Integer>read("$[0].latest.length()")).isEqualTo(1);
        assertThat(this.<String>read("$[0].latest[0].pollutant")).isEqualTo("PM10");
    }

    @Test
    @DisplayName("senzorii inactivi nu apar")
    void inactive() throws Exception {
        onlySensor(93201);
        assertThat(this.<Integer>read("$.length()")).isEqualTo(1);
    }

    @Test
    @DisplayName("documentația descrie toate adresele publice ale API-ului")
    void documentation() throws Exception {
        var response = app.browser().get("/v3/api-docs");
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<Object>read(response.body(), "$.paths['/api/sensors'].get")).isNotNull();
        for (Route route : Routes.of(app.database, Clock.systemUTC())) {
            if (route.path().pattern().startsWith("/api/")) {
                String path = route.path().pattern().replaceAll("\\(.*?\\)", "{id}");
                assertThat(JsonPath.<Object>read(response.body(), "$.paths['" + path + "'].get")).as(path).isNotNull();
            }
        }
    }
}
