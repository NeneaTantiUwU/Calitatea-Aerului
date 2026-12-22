package ro.calitateaaerului;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class AdminRepository {

    private static final DateTimeFormatter LOCAL_TIME =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.of("Europe/Bucharest"));

    record SensorStatus(int id, String source, boolean active) {
    }

    /** O preluare din jurnal. Eroarea e null dacă a reușit. */
    record Run(Instant startedAt, int sensorId, String source, int saved, int changed, String error) {

        public String time() {
            return LOCAL_TIME.format(startedAt);
        }
    }

    private final JdbcClient jdbc;

    AdminRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<SensorStatus> sensors() {
        return jdbc.sql("SELECT id, source, active FROM sensors ORDER BY id").query(SensorStatus.class).list();
    }

    List<Run> latestRuns(int limit) {
        return jdbc.sql("""
                SELECT r.started_at, r.sensor_id, s.source, r.saved, r.changed, r.error
                FROM ingestion_runs r JOIN sensors s ON s.id = r.sensor_id
                ORDER BY r.id DESC LIMIT ?""")
                .param(limit)
                .query((row, n) -> new Run(
                        row.getTimestamp("started_at").toInstant(), row.getInt("sensor_id"), row.getString("source"),
                        row.getInt("saved"), row.getInt("changed"), row.getString("error")))
                .list();
    }

    /** Oprește sau pornește un senzor. Întoarce false dacă nu există. */
    boolean setActive(int sensorId, boolean active) {
        return jdbc.sql("UPDATE sensors SET active = ? WHERE id = ?").params(active, sensorId).update() == 1;
    }
}
