package ro.calitateaaerului;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

/** Datele publice, în format JSON (C-001). */
final class ApiHandlers {

    private static final System.Logger LOG = System.getLogger(ApiHandlers.class.getName());

    private final Database database;
    private final SensorRepository sensors;

    ApiHandlers(Database database, SensorRepository sensors) {
        this.database = database;
        this.sensors = sensors;
    }

    /** Spune dacă serverul și baza de date merg. Motivul erorii ajunge doar în log. */
    Response health(Request request) {
        try {
            database.query("SELECT 1", row -> row.getInt(1));
            return Response.json(200, Map.of("status", "ok"));
        } catch (SQLException error) {
            LOG.log(System.Logger.Level.ERROR, "/health: {0}", error.getMessage());
            return Response.json(503, Map.of("status", "error"));
        }
    }

    Response sensors(Request request) throws SQLException {
        return Response.json(200, sensors.findActive().stream().map(Sensor::toJson).toList());
    }

    /** Descrierea API-ului, scrisă de mână în openapi.json. */
    Response documentation(Request request) throws IOException {
        try (var file = ApiHandlers.class.getResourceAsStream("/openapi.json")) {
            return new Response(200, "application/json", new String(file.readAllBytes(), StandardCharsets.UTF_8), null);
        }
    }
}
