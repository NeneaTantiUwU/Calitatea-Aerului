package ro.calitateaaerului;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Un punct de date, cu ultima valoare a fiecărui poluant. Lista e goală dacă nu avem date. */
record Sensor(
        int id,
        String source,
        String kind,
        BigDecimal latitude,
        BigDecimal longitude,
        List<Reading> latest) {

    /** Valoarea e în µg/m³, iar ora în UTC. */
    record Reading(String pollutant, BigDecimal value, Instant measuredAt) {
    }

    /** Modelul estimează, senzorii măsoară (D-011). O sursă necunoscută e o eroare, ca să nu ghicim. */
    static String kindOf(String source) {
        return switch (source) {
            case "Sensor.Community" -> "measured";
            case "Open-Meteo" -> "estimated";
            default -> throw new IllegalStateException("Sursă necunoscută: " + source);
        };
    }
}
