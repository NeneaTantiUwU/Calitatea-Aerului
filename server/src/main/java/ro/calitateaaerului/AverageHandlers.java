package ro.calitateaaerului;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Mediile unui senzor, pentru grafice (C-002). */
final class AverageHandlers {

    private static final List<String> PERIODS = List.of("1", "7", "30");

    private final AverageRepository averages;
    private final Clock clock;

    AverageHandlers(AverageRepository averages, Clock clock) {
        this.averages = averages;
        this.clock = clock;
    }

    Response averages(Request request) throws SQLException {
        String days = request.query.getOrDefault("days", "1");
        if (!PERIODS.contains(days)) {
            return Response.jsonError(400, "„days” poate fi 1, 7 sau 30");
        }
        if (!averages.sensorExists(request.id)) {
            return Response.jsonError(404, "Senzorul nu există");
        }
        Instant last = clock.instant().truncatedTo(ChronoUnit.HOURS).minus(1, ChronoUnit.HOURS); // ultima oră încheiată
        var pollutants = new ArrayList<Object>();
        for (String pollutant : AverageRepository.POLLUTANTS) {
            pollutants.add(series(request.id, pollutant, last, Integer.parseInt(days) * 24));
        }
        return Response.json(200, ordered("sensorId", request.id, "days", Integer.parseInt(days), "pollutants", pollutants));
    }

    /** Orele lipsă apar în listă cu media null, ca graficul să arate golul. */
    private Map<String, Object> series(int sensorId, String pollutant, Instant last, int count) throws SQLException {
        Instant first = last.minus(count - 1, ChronoUnit.HOURS);
        // Prima oră din grafic are nevoie și de cele 23 dinaintea ei.
        var saved = averages.hours(sensorId, pollutant, first.minus(Averages.WINDOW_HOURS - 1, ChronoUnit.HOURS), last);
        var values = new HashMap<Instant, Double>();
        saved.forEach((hour, value) -> values.put(hour, value.average()));

        var hours = new ArrayList<Object>();
        for (Instant hour = first; !hour.isAfter(last); hour = hour.plus(1, ChronoUnit.HOURS)) {
            var value = saved.getOrDefault(hour, new AverageRepository.SavedHour(null, 0, 0));
            hours.add(ordered(
                    "hour", hour, "average", rounded(value.average()), "coverage", value.coverage(), "suspect", value.suspect(),
                    "last24Hours", rounded(Averages.last24Hours(values, hour).average())));
        }
        var window = Averages.last24Hours(values, last);
        return ordered(
                "pollutant", pollutant,
                "last24Hours", ordered("average", rounded(window.average()), "validHours", window.validHours()),
                "hours", hours);
    }

    private static BigDecimal rounded(Double value) {
        return value == null ? null : BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP);
    }

    /** O hartă care păstrează ordinea și acceptă null: nume, valoare, nume, valoare… */
    private static Map<String, Object> ordered(Object... namesAndValues) {
        var map = new LinkedHashMap<String, Object>();
        for (int i = 0; i < namesAndValues.length; i += 2) {
            map.put((String) namesAndValues[i], namesAndValues[i + 1]);
        }
        return map;
    }
}
