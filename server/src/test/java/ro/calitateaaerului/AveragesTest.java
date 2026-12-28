package ro.calitateaaerului;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Regulile de calcul, pe serii de timp făcute de mână (D-016). */
class AveragesTest {

    private static final Instant HOUR = Instant.parse("2026-12-25T02:00:00Z");

    /** Câte o măsurătoare în fiecare dintre primele `slots` intervale de 5 minute. */
    private static Map<Instant, Double> readings(int slots, double value) {
        var readings = new HashMap<Instant, Double>();
        for (int i = 0; i < slots; i++) {
            readings.put(HOUR.plus(5L * i, ChronoUnit.MINUTES), value);
        }
        return readings;
    }

    /** Ore bune, toate cu aceeași medie, care se termină cu HOUR; `missing` lipsesc, începând cu a doua. */
    private static Map<Instant, Double> hours(int count, int missing, double value) {
        var hours = new HashMap<Instant, Double>();
        for (int back = 0; back < count; back++) {
            hours.put(HOUR.minus(back, ChronoUnit.HOURS), back >= 1 && back <= missing ? null : value);
        }
        return hours;
    }

    @ParameterizedTest(name = "{0} intervale din 12")
    @CsvSource({"12, 20, 100", "9, 20, 75", "8, , 66", "0, , 0"})
    @DisplayName("media orei e validă doar cu măsurători în cel puțin 9 din 12 intervale")
    void hourNeedsEnoughReadings(int slots, Double average, int coverage) {
        assertThat(Averages.measuredHour(readings(slots, 20), null)).isEqualTo(new Averages.Hour(average, coverage, 0));
    }

    @Test
    @DisplayName("multe măsurători înghesuite în câteva minute nu acoperă ora")
    void crowdedReadings() {
        var readings = new HashMap<Instant, Double>();
        for (int second = 0; second < 600; second += 10) {
            readings.put(HOUR.plusSeconds(second), 20.0);
        }
        assertThat(Averages.measuredHour(readings, null)).isEqualTo(new Averages.Hour(null, 16, 0));
    }

    @Test
    @DisplayName("aceeași oră trimisă de două ori se numără o singură dată, cu ultima valoare")
    void duplicates() {
        var readings = readings(12, 20);
        readings.put(HOUR, 20.0);
        readings.put(HOUR, 32.0);
        assertThat(Averages.measuredHour(readings, null).average()).isEqualTo(21.0);
    }

    @Test
    @DisplayName("valoarea 999 e suspectă: se numără separat și nu strică media")
    void implausibleValue() {
        var readings = readings(12, 20);
        readings.put(HOUR.plusSeconds(1), 999.0);
        assertThat(Averages.measuredHour(readings, null)).isEqualTo(new Averages.Hour(20.0, 100, 1));
    }

    @Test
    @DisplayName("dacă toate măsurătorile sunt suspecte, ora rămâne fără medie")
    void onlySuspectValues() {
        assertThat(Averages.measuredHour(readings(12, 999), null)).isEqualTo(new Averages.Hour(null, 0, 12));
    }

    @ParameterizedTest(name = "{0} când vecinii au {1}: suspect {2}")
    @CsvSource({
        "101, 20, true",
        "100, 20, false", // exact de 5 ori nu e „peste”
        "40, 2, false",   // de 20 de ori, dar cu doar 38 peste
        "53, 2, true",
        "300, 200, false", // tot orașul are aer rău, de exemplu de Revelion
        "501, 400, true",
        "101, , false",   // fără vecini nu avem cu ce compara
    })
    @DisplayName("comparația cu ceilalți senzori")
    void comparedWithNeighbours(double value, Double neighbours, boolean suspect) {
        assertThat(Averages.isSuspect(value, neighbours)).isEqualTo(suspect);
    }

    @Test
    @DisplayName("nivelul vecinilor e mediana, deci un vecin defect nu îl strică")
    void neighbours() {
        var sensors = Map.of(1, readings(12, 500), 2, readings(12, 10), 3, readings(12, 12), 4, readings(12, 480));
        assertThat(Averages.neighbours(sensors, 1)).isEqualTo(12);
        assertThat(Averages.neighbours(sensors, 2)).isEqualTo(480);
        assertThat(Averages.neighbours(Map.of(1, readings(12, 5), 2, readings(12, 10)), 1)).as("un singur vecin").isNull();
        assertThat(Averages.neighbours(Map.of(1, readings(12, 5), 2, readings(12, 10), 3, readings(0, 0)), 1)).as("vecin fără date").isNull();
    }

    @ParameterizedTest(name = "{0} ore lipsă")
    @CsvSource({"0, 20, 24", "6, 20, 18", "7, , 17", "23, , 1"})
    @DisplayName("media pe 24 de ore e validă doar cu cel puțin 18 ore bune")
    void windowNeedsEnoughHours(int missing, Double average, int validHours) {
        assertThat(Averages.last24Hours(hours(24, missing, 20), HOUR)).isEqualTo(new Averages.Window(average, validHours));
    }

    @Test
    @DisplayName("o oră lipsă nu se numără ca zero")
    void missingIsNotZero() {
        assertThat(Averages.last24Hours(hours(24, 5, 30), HOUR).average()).isCloseTo(30, within(1e-9));
    }

    @Test
    @DisplayName("fereastra are exact 24 de ore și se mută cu fiecare oră")
    void windowSlides() {
        var hours = hours(30, 0, 10);
        hours.put(HOUR.minus(24, ChronoUnit.HOURS), 250.0);
        assertThat(Averages.last24Hours(hours, HOUR).average()).as("vârful tocmai a ieșit").isEqualTo(10);
        assertThat(Averages.last24Hours(hours, HOUR.minus(1, ChronoUnit.HOURS)).average()).as("vârful e încă în fereastră").isEqualTo(20);
    }

    @Test
    @DisplayName("modelul dă o valoare pe oră, luată așa cum e")
    void estimated() {
        assertThat(Averages.estimatedHour(Map.of(HOUR, 14.5))).isEqualTo(new Averages.Hour(14.5, 100, 0));
        assertThat(Averages.estimatedHour(Map.of())).isEqualTo(new Averages.Hour(null, 0, 0));
    }
}
