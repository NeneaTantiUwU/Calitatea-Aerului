package ro.calitateaaerului;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Calculează și citește mediile pe oră din baza de date. */
final class AverageRepository {

    static final List<String> POLLUTANTS = List.of("PM10", "PM2.5");

    /** Open-Meteo își poate schimba valorile din ultimele 2 zile (D-012), deci pe acelea le recalculăm. */
    private static final int RECALCULATED_HOURS = 48;

    record SavedHour(Double average, int coverage, int suspect) {
    }

    private record Reading(int sensorId, String pollutant, Instant time, double value) {
    }

    /** O serie: un poluant al unui senzor și prima ei oră cu date. */
    private record Series(int sensorId, String source, String pollutant, Instant firstHour) {
    }

    private record Slot(String pollutant, Instant hour) {
    }

    private final Database database;

    AverageRepository(Database database) {
        this.database = database;
    }

    /** Aduce la zi mediile, până la ultima oră încheiată. Se poate repeta oricând, fără să dubleze ceva. */
    void refresh(Instant now) throws SQLException {
        Instant end = now.truncatedTo(ChronoUnit.HOURS); // ora în curs nu e completă
        List<Series> allSeries = database.query("""
                SELECT m.sensor_id, s.source, m.pollutant, date_trunc('hour', min(m.measured_at)) AS first_hour
                FROM measurements m JOIN sensors s ON s.id = m.sensor_id
                GROUP BY m.sensor_id, s.source, m.pollutant""",
                row -> new Series(row.getInt("sensor_id"), row.getString("source"), row.getString("pollutant"), time(row.getObject("first_hour", OffsetDateTime.class))));
        Optional<Instant> first = allSeries.stream().map(Series::firstHour).min(Instant::compareTo);
        if (first.isEmpty()) {
            return;
        }
        Instant start = database.query("SELECT max(hour) AS last FROM hourly_averages", row -> row.getObject("last", OffsetDateTime.class))
                .stream().filter(last -> last != null).findFirst()
                .map(last -> time(last).minus(RECALCULATED_HOURS, ChronoUnit.HOURS))
                .orElse(first.get());

        var measured = new HashMap<Slot, Map<Integer, Map<Instant, Double>>>();
        var estimated = new HashMap<Slot, Map<Integer, Map<Instant, Double>>>();
        var sources = new HashMap<Integer, String>();
        allSeries.forEach(series -> sources.put(series.sensorId(), series.source()));
        for (Reading reading : readings(start, end)) {
            var target = isMeasured(sources.get(reading.sensorId())) ? measured : estimated;
            target.computeIfAbsent(new Slot(reading.pollutant(), reading.time().truncatedTo(ChronoUnit.HOURS)), _ -> new HashMap<>())
                    .computeIfAbsent(reading.sensorId(), _ -> new HashMap<>())
                    .put(reading.time(), reading.value());
        }

        try (var connection = database.connect(); var statement = connection.prepareStatement("""
                INSERT INTO hourly_averages (sensor_id, pollutant, hour, average, coverage, suspect) VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (sensor_id, pollutant, hour) DO UPDATE
                  SET average = EXCLUDED.average, coverage = EXCLUDED.coverage, suspect = EXCLUDED.suspect""")) {
            connection.setAutoCommit(false); // ori se salvează toate orele, ori niciuna
            for (Series series : allSeries) {
                Instant hour = series.firstHour().isAfter(start) ? series.firstHour() : start;
                for (; hour.isBefore(end); hour = hour.plus(1, ChronoUnit.HOURS)) {
                    var slot = new Slot(series.pollutant(), hour);
                    boolean isMeasured = isMeasured(series.source());
                    var bySensor = (isMeasured ? measured : estimated).getOrDefault(slot, Map.of());
                    Map<Instant, Double> own = bySensor.getOrDefault(series.sensorId(), Map.of());
                    Averages.Hour result = isMeasured
                            ? Averages.measuredHour(own, Averages.neighbours(bySensor, series.sensorId()))
                            : Averages.estimatedHour(own);
                    statement.setInt(1, series.sensorId());
                    statement.setString(2, series.pollutant());
                    statement.setObject(3, hour.atOffset(ZoneOffset.UTC));
                    statement.setBigDecimal(4, result.average() == null ? null : BigDecimal.valueOf(result.average()));
                    statement.setInt(5, result.coverage());
                    statement.setInt(6, result.suspect());
                    statement.addBatch();
                }
            }
            statement.executeBatch();
            connection.commit();
        }
    }

    /** Orele salvate ale unui senzor, de la `from` până la `to`, inclusiv. */
    Map<Instant, SavedHour> hours(int sensorId, String pollutant, Instant from, Instant to) throws SQLException {
        var hours = new HashMap<Instant, SavedHour>();
        database.query("""
                SELECT hour, average, coverage, suspect FROM hourly_averages
                WHERE sensor_id = ? AND pollutant = ? AND hour BETWEEN ? AND ?""",
                row -> {
                    BigDecimal average = row.getBigDecimal("average");
                    return hours.put(time(row.getObject("hour", OffsetDateTime.class)),
                            new SavedHour(average == null ? null : average.doubleValue(), row.getInt("coverage"), row.getInt("suspect")));
                },
                sensorId, pollutant, from.atOffset(ZoneOffset.UTC), to.atOffset(ZoneOffset.UTC));
        return hours;
    }

    boolean sensorExists(int sensorId) throws SQLException {
        return !database.query("SELECT 1 FROM sensors WHERE id = ?", row -> row.getInt(1), sensorId).isEmpty();
    }

    private List<Reading> readings(Instant from, Instant to) throws SQLException {
        return database.query("SELECT sensor_id, pollutant, measured_at, value FROM measurements WHERE measured_at >= ? AND measured_at < ?",
                row -> new Reading(row.getInt("sensor_id"), row.getString("pollutant"),
                        time(row.getObject("measured_at", OffsetDateTime.class)), row.getDouble("value")),
                from.atOffset(ZoneOffset.UTC), to.atOffset(ZoneOffset.UTC));
    }

    private static boolean isMeasured(String source) {
        return "measured".equals(Sensor.kindOf(source));
    }

    private static Instant time(OffsetDateTime time) {
        return time.toInstant();
    }
}
