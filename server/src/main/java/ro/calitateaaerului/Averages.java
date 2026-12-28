package ro.calitateaaerului;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Regulile de calcul (D-016). Fără bază de date și fără ceas: aceleași date dau mereu același rezultat.
 * Măsurătorile vin ca {ora: valoarea}, deci aceeași oră primită de două ori nu se poate număra de două ori.
 */
final class Averages {

    /** O oră are 12 intervale de 5 minute. Media e validă dacă avem măsurători în cel puțin 9, adică 75%. */
    static final int SLOTS = 12;
    static final int MIN_SLOTS = 9;

    /** Media pe 24 de ore e validă cu cel puțin 18 ore bune. */
    static final int WINDOW_HOURS = 24;
    static final int MIN_HOURS = 18;

    /** Peste atât, o valoare e suspectă orice ar arăta ceilalți senzori (µg/m³). */
    static final double MAX_PLAUSIBLE = 500;
    /** Suspectă e și valoarea de peste 5 ori mai mare decât la vecini și cu peste 50 µg/m³ peste ei. */
    static final double TIMES_NEIGHBOURS = 5;
    static final double ABOVE_NEIGHBOURS = 50;
    /** Cu un singur vecin nu știm care dintre cei doi greșește. */
    static final int MIN_NEIGHBOURS = 2;

    /** O oră a unui senzor. Media e null dacă nu avem destule date. */
    record Hour(Double average, int coverage, int suspect) {
    }

    /** Media ultimelor 24 de ore. E null dacă lipsesc prea multe; `validHours` spune câte ore bune avem. */
    record Window(Double average, int validHours) {
    }

    private Averages() {
    }

    /** Media unei ore pentru un senzor. `neighbours` e nivelul de la ceilalți senzori sau null. */
    static Hour measuredHour(Map<Instant, Double> readings, Double neighbours) {
        var good = readings.entrySet().stream()
                .filter(reading -> !isSuspect(reading.getValue(), neighbours))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        long slots = good.keySet().stream().map(time -> time.getEpochSecond() / 300).distinct().count();
        return new Hour(
                slots >= MIN_SLOTS ? mean(good.values()) : null,
                (int) (slots * 100 / SLOTS),
                readings.size() - good.size());
    }

    /** Modelul dă o singură valoare pe oră, deja o medie, deci o luăm așa cum e. */
    static Hour estimatedHour(Map<Instant, Double> readings) {
        return readings.isEmpty() ? new Hour(null, 0, 0) : new Hour(mean(readings.values()), 100, 0);
    }

    static boolean isSuspect(double value, Double neighbours) {
        return value > MAX_PLAUSIBLE
                || neighbours != null && value > neighbours * TIMES_NEIGHBOURS && value > neighbours + ABOVE_NEIGHBOURS;
    }

    /**
     * Nivelul de la ceilalți senzori într-o oră: mediana medianelor. Mediana e valoarea din mijloc,
     * deci un vecin defect nu o strică. Întoarce null dacă nu avem destui vecini.
     */
    static Double neighbours(Map<Integer, Map<Instant, Double>> readingsBySensor, int sensorId) {
        List<Double> levels = readingsBySensor.entrySet().stream()
                .filter(sensor -> sensor.getKey() != sensorId && !sensor.getValue().isEmpty())
                .map(sensor -> median(sensor.getValue().values()))
                .toList();
        return levels.size() < MIN_NEIGHBOURS ? null : median(levels);
    }

    /** Media glisantă: ora `last` și cele 23 dinaintea ei. O oră fără rând sau cu media goală lipsește. */
    static Window last24Hours(Map<Instant, Double> hours, Instant last) {
        double sum = 0;
        int valid = 0;
        for (int back = 0; back < WINDOW_HOURS; back++) {
            Double average = hours.get(last.minus(back, ChronoUnit.HOURS));
            if (average != null) {
                sum += average;
                valid++;
            }
        }
        return new Window(valid >= MIN_HOURS ? sum / valid : null, valid);
    }

    private static double mean(Collection<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
    }

    private static double median(Collection<Double> values) {
        double[] sorted = values.stream().mapToDouble(Double::doubleValue).sorted().toArray();
        int middle = sorted.length / 2;
        return sorted.length % 2 == 1 ? sorted[middle] : (sorted[middle - 1] + sorted[middle]) / 2;
    }
}
