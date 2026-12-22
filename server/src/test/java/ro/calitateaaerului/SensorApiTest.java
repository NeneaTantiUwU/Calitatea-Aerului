package ro.calitateaaerului;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SensorApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void emptyDatabase(@Autowired DataSource dataSource) throws Exception {
        TestDatabase.reset(dataSource);
    }

    private void save(int sensorId, String pollutant, String value, String time) {
        jdbc.sql("INSERT INTO measurements (sensor_id, pollutant, value, measured_at) VALUES (?, ?, ?::numeric, ?::timestamptz)")
                .params(sensorId, pollutant, value, time)
                .update();
    }

    private void onlySensor(int id) {
        jdbc.sql("UPDATE sensors SET active = (id = ?)").param(id).update();
    }

    @Test
    @DisplayName("întoarce ultima valoare a fiecărui poluant, cu ora ei în UTC")
    void latestValue() throws Exception {
        onlySensor(93201);
        save(93201, "PM2.5", "12.5", "2026-12-22T10:00:00Z");
        save(93201, "PM2.5", "30", "2026-12-22T09:00:00Z");
        save(93201, "PM10", "0", "2026-12-22T11:00:00+02:00");

        mvc.perform(get("/api/sensors"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [{
                          "id": 93201, "source": "Sensor.Community", "kind": "measured",
                          "latitude": 46.7671, "longitude": 23.5964,
                          "latest": [
                            {"pollutant": "PM10", "value": 0, "measuredAt": "2026-12-22T09:00:00Z"},
                            {"pollutant": "PM2.5", "value": 12.5, "measuredAt": "2026-12-22T10:00:00Z"}
                          ]
                        }]""", JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Open-Meteo apare ca estimare, senzorii ca măsurători (D-011)")
    void kind() throws Exception {
        mvc.perform(get("/api/sensors"))
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[?(@.source == 'Open-Meteo')].kind").value("estimated"))
                .andExpect(jsonPath("$[?(@.kind == 'measured')].id").value(org.hamcrest.Matchers.contains(69696, 92577, 93198, 93201)));
    }

    @Test
    @DisplayName("un senzor fără date apare fără valori, nu cu zero")
    void noData() throws Exception {
        onlySensor(93198);
        mvc.perform(get("/api/sensors"))
                .andExpect(jsonPath("$[0].id").value(93198))
                .andExpect(jsonPath("$[0].latest").isEmpty());
    }

    @Test
    @DisplayName("un senzor cu un singur poluant îl arată doar pe acela")
    void onePollutant() throws Exception {
        onlySensor(93198);
        save(93198, "PM10", "7", "2026-12-22T10:00:00Z");
        mvc.perform(get("/api/sensors"))
                .andExpect(jsonPath("$[0].latest.length()").value(1))
                .andExpect(jsonPath("$[0].latest[0].pollutant").value("PM10"));
    }

    @Test
    @DisplayName("senzorii inactivi nu apar")
    void inactive() throws Exception {
        onlySensor(93201);
        mvc.perform(get("/api/sensors")).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("documentația generată descrie /api/sensors")
    void documentation() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/sensors'].get").exists());
    }
}
