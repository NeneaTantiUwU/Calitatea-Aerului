package ro.calitateaaerului;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.regex.Pattern;

/** Serverul adevărat, pe un port liber, cu o schemă goală în baza de date de test. */
final class TestApp implements AutoCloseable {

    /** Schemă separată de testele worker-ului, ca cele două să poată rula în același timp. */
    private static final String URL =
            System.getenv().getOrDefault("TEST_JDBC_URL", "jdbc:postgresql://localhost:5433/app_test?currentSchema=server_test");

    /** Ora la care „rulează” aplicația în teste. */
    static final Instant NOW = Instant.parse("2026-12-22T12:20:00Z");

    final Database database = new Database(URL, "postgres", "test");
    private final WebServer server;

    TestApp() throws Exception {
        reset();
        server = new WebServer(0, Routes.of(database, Clock.fixed(NOW, ZoneOffset.UTC)));
        server.start();
    }

    /** Pregătește o schemă goală, cu aceleași migrări pe care le rulează aplicația. */
    private void reset() throws Exception {
        List<Path> migrations;
        try (var files = Files.list(Path.of("../migrations"))) {
            migrations = files.filter(file -> file.toString().endsWith(".sql")).sorted().toList();
        }
        try (var connection = database.connect(); var statement = connection.createStatement()) {
            statement.execute("DROP SCHEMA IF EXISTS server_test CASCADE; CREATE SCHEMA server_test");
            for (Path migration : migrations) {
                statement.execute(Files.readString(migration));
            }
        }
    }

    int count(String sql) throws SQLException {
        return database.query(sql, row -> row.getInt(1)).getFirst();
    }

    String text(String sql) throws SQLException {
        return database.query(sql, row -> row.getString(1)).getFirst();
    }

    void saveMeasurement(int sensorId, String pollutant, String value, String time) throws SQLException {
        database.update("INSERT INTO measurements (sensor_id, pollutant, value, measured_at) VALUES (?, ?, ?::numeric, ?::timestamptz)",
                sensorId, pollutant, value, time);
    }

    Browser browser() {
        return new Browser("http://localhost:" + server.port());
    }

    /** Un browser cu un cont deja intrat. */
    Browser signedIn(String email, String role) throws Exception {
        database.update("INSERT INTO users (email, password_hash, role) VALUES (?, ?, ?)", email, Passwords.hash("parola-de-test"), role);
        var browser = browser();
        browser.login(email, "parola-de-test");
        return browser;
    }

    @Override
    public void close() {
        server.stop();
    }

    /** Ține minte cookie-urile și nu urmează singur redirecționările, ca testele să le poată verifica. */
    static final class Browser {

        private static final Pattern FORM_TOKEN = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

        private final String address;
        private final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        private final HttpClient http = HttpClient.newBuilder().cookieHandler(cookies).build();

        Browser(String address) {
            this.address = address;
        }

        HttpResponse<String> get(String path, String... headers) throws Exception {
            var request = HttpRequest.newBuilder(URI.create(address + path));
            if (headers.length > 0) {
                request.headers(headers);
            }
            return http.send(request.build(), BodyHandlers.ofString());
        }

        /** Trimite un formular cu codul CSRF, luat dintr-o pagină cu formular. */
        HttpResponse<String> post(String path, String... fields) throws Exception {
            var token = FORM_TOKEN.matcher(get("/login").body());
            token.find();
            return send(path, form(fields) + "&_csrf=" + token.group(1));
        }

        HttpResponse<String> postWithoutToken(String path, String... fields) throws Exception {
            return send(path, form(fields));
        }

        HttpResponse<String> login(String email, String password) throws Exception {
            return post("/login", "email", email, "password", password);
        }

        HttpResponse<String> register(String email, String password) throws Exception {
            return post("/register", "email", email, "password", password);
        }

        String sessionId() {
            return cookies.getCookieStore().getCookies().getFirst().getValue();
        }

        HttpResponse<String> send(String path, String body) throws Exception {
            return http.send(HttpRequest.newBuilder(URI.create(address + path))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(BodyPublishers.ofString(body)).build(), BodyHandlers.ofString());
        }

        private static String form(String... fields) {
            var form = new StringBuilder();
            for (int i = 0; i < fields.length; i += 2) {
                form.append(i == 0 ? "" : "&").append(fields[i]).append('=').append(URLEncoder.encode(fields[i + 1], StandardCharsets.UTF_8));
            }
            return form.toString();
        }
    }

    /** Pagina la care ne trimite răspunsul sau null. */
    static String location(HttpResponse<?> response) {
        return response.headers().firstValue("Location").orElse(null);
    }
}
