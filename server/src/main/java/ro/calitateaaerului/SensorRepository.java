package ro.calitateaaerului;

import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/** Citește senzorii și ultimele lor valori. */
final class SensorRepository {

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

    private final Database database;

    SensorRepository(Database database) {
        this.database = database;
    }

    List<Sensor> findActive() throws SQLException {
        var sensors = new LinkedHashMap<Integer, Sensor>();
        database.query(ACTIVE_WITH_LATEST, row -> {
            int id = row.getInt("id");
            Sensor sensor = sensors.get(id);
            if (sensor == null) {
                sensor = new Sensor(id, row.getString("source"),
                        row.getBigDecimal("latitude"), row.getBigDecimal("longitude"), new ArrayList<>());
                sensors.put(id, sensor);
            }
            var measuredAt = row.getObject("measured_at", OffsetDateTime.class);
            if (measuredAt != null) {
                sensor.latest().add(new Sensor.Reading(
                        row.getString("pollutant"), row.getBigDecimal("value"), measuredAt.toInstant()));
            }
            return sensor;
        });
        return List.copyOf(sensors.values());
    }
}
