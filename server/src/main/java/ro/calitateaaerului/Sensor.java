package ro.calitateaaerului;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Un punct de date, cu ultima valoare a fiecărui poluant. Lista e goală dacă nu avem date. */
record Sensor(int id, String source, BigDecimal latitude, BigDecimal longitude, List<Reading> latest) {

    /** Valoarea e în µg/m³, iar ora în UTC. */
    record Reading(String pollutant, BigDecimal value, Instant measuredAt) {

        Map<String, Object> toJson() {
            return Map.of("pollutant", pollutant, "value", value, "measuredAt", measuredAt);
        }
    }

    /** Modelul estimează, senzorii măsoară (D-011). O sursă necunoscută e o eroare, ca să nu ghicim. */
    static String kindOf(String source) {
        return switch (source) {
            case "Sensor.Community" -> "measured";
            case "Open-Meteo" -> "estimated";
            default -> throw new IllegalStateException("Sursă necunoscută: " + source);
        };
    }

    Map<String, Object> toJson() {
        var json = new LinkedHashMap<String, Object>(); // păstrează ordinea câmpurilor
        json.put("id", id);
        json.put("source", source);
        json.put("kind", kindOf(source));
        json.put("latitude", latitude);
        json.put("longitude", longitude);
        json.put("latest", latest.stream().map(Reading::toJson).toList());
        return json;
    }
}
