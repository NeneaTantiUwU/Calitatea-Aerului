package ro.calitateaaerului;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class SensorRepository {

    /** Câte un rând pentru fiecare senzor și poluant. Cheia primară găsește direct ultima valoare. */
    private static final String ACTIVE_WITH_LATEST = """
            SELECT s.id, s.source, s.latitude, s.longitude, p.pollutant, m.value, m.measured_at
            FROM sensors s
            CROSS JOIN (VALUES ('PM10'), ('PM2.5')) AS p (pollutant)
            LEFT JOIN LATERAL (
              SELECT value, measured_at FROM measurements
              WHERE sensor_id = s.id AND pollutant = p.pollutant
              ORDER BY measured_at DESC LIMIT 1
            ) m ON true
            WHERE s.active
            ORDER BY s.id, p.pollutant""";

    private final JdbcClient jdbc;

    SensorRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<Sensor> findActive() {
        Map<Integer, Sensor> sensors = new LinkedHashMap<>();
        jdbc.sql(ACTIVE_WITH_LATEST).query(row -> {
            int id = row.getInt("id");
            Sensor sensor = sensors.get(id);
            if (sensor == null) {
                String source = row.getString("source");
                sensor = new Sensor(id, source, Sensor.kindOf(source),
                        row.getBigDecimal("latitude"), row.getBigDecimal("longitude"), new ArrayList<>());
                sensors.put(id, sensor);
            }
            OffsetDateTime measuredAt = row.getObject("measured_at", OffsetDateTime.class);
            if (measuredAt != null) {
                sensor.latest().add(new Sensor.Reading(
                        row.getString("pollutant"), row.getBigDecimal("value"), measuredAt.toInstant()));
            }
        });
        return List.copyOf(sensors.values());
    }
}
