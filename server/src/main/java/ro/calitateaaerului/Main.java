package ro.calitateaaerului;

import java.time.Clock;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Pornește serverul web. Setările vin din variabilele de mediu. */
final class Main {

    private static final int PORT = 8080;
    private static final int REFRESH_MINUTES = 5;

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        // O cerere trimisă intenționat foarte încet se întrerupe după 30 de secunde.
        System.setProperty("sun.net.httpserver.maxReqTime", "30");

        var database = new Database(setting("DATABASE_JDBC_URL"), setting("DATABASE_USER"), setting("DATABASE_PASSWORD"));
        keepAveragesFresh(new AverageRepository(database));
        new WebServer(PORT, Routes.of(database, Clock.systemUTC())).start();
        System.out.println("Server pornit pe portul " + PORT);
    }

    /** Calculează mediile la pornire, apoi la fiecare 5 minute. O eroare nu oprește următoarea încercare. */
    private static void keepAveragesFresh(AverageRepository averages) {
        Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(() -> {
            try {
                averages.refresh(Instant.now());
            } catch (Exception error) {
                System.err.println("Calculul mediilor a eșuat, reîncerc peste " + REFRESH_MINUTES + " minute: " + error.getMessage());
            }
        }, 0, REFRESH_MINUTES, TimeUnit.MINUTES);
    }

    private static String setting(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Lipsește variabila de mediu " + name);
        }
        return value;
    }
}
