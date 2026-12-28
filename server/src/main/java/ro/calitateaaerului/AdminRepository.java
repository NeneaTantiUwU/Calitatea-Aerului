package ro.calitateaaerului;

import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

/** Starea senzorilor și jurnalul preluărilor. */
final class AdminRepository {

    record SensorStatus(int id, String source, boolean active) {
    }

    /** O preluare din jurnal. Eroarea e null dacă a reușit. */
    record Run(Instant startedAt, int sensorId, String source, int saved, int changed, String error) {
    }

    private final Database database;

    AdminRepository(Database database) {
        this.database = database;
    }

    List<SensorStatus> sensors() throws SQLException {
        return database.query("SELECT id, source, active FROM sensors ORDER BY id",
                row -> new SensorStatus(row.getInt("id"), row.getString("source"), row.getBoolean("active")));
    }

    List<Run> latestRuns(int limit) throws SQLException {
        return database.query("""
                SELECT r.started_at, r.sensor_id, s.source, r.saved, r.changed, r.error
                FROM ingestion_runs r JOIN sensors s ON s.id = r.sensor_id
                ORDER BY r.id DESC LIMIT ?""",
                row -> new Run(
                        row.getTimestamp("started_at").toInstant(), row.getInt("sensor_id"), row.getString("source"),
                        row.getInt("saved"), row.getInt("changed"), row.getString("error")),
                limit);
    }

    /** Oprește sau pornește un senzor. Întoarce false dacă nu există. */
    boolean setActive(int sensorId, boolean active) throws SQLException {
        return database.update("UPDATE sensors SET active = ? WHERE id = ?", active, sensorId) == 1;
    }
}
