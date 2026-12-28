package ro.calitateaaerului;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Primește cererile HTTP, verifică accesul și cheamă codul rutei. Folosește serverul HTTP din Java.
 * HTTPS e treaba lui Caddy, care stă în fața aplicației (D-015).
 */
final class WebServer {

    private static final System.Logger LOG = System.getLogger(WebServer.class.getName());
    private static final String SESSION_COOKIE = "SESSION";
    private static final int MAX_FORM_BYTES = 10_000;

    private final HttpServer http;
    private final ExecutorService threads = Executors.newVirtualThreadPerTaskExecutor();
    private final List<Route> routes;
    private final Sessions sessions = new Sessions();

    /** Portul 0 înseamnă „oricare liber”, pentru teste. */
    WebServer(int port, List<Route> routes) throws IOException {
        this.routes = routes;
        http = HttpServer.create(new InetSocketAddress(port), 0);
        http.setExecutor(threads);
        http.createContext("/", this::exchange);
    }

    void start() {
        http.start();
    }

    void stop() {
        http.stop(0);
        threads.close();
    }

    int port() {
        return http.getAddress().getPort();
    }

    private void exchange(HttpExchange exchange) throws IOException {
        try (exchange) {
            String cookie = cookie(exchange);
            Request request = null;
            Response response;
            try {
                request = read(exchange, cookie);
                response = request == null ? Pages.error(413, "Formularul e prea mare") : respond(request);
            } catch (IllegalArgumentException error) {
                response = Pages.error(400, "Cererea nu e corectă");
            } catch (Exception error) {
                LOG.log(System.Logger.Level.ERROR, "{0} {1}: {2}", exchange.getRequestMethod(), exchange.getRequestURI().getPath(), error);
                response = Pages.error(500, "Ceva nu a mers. Încearcă din nou peste câteva minute");
            }
            if (request != null) {
                sendCookie(exchange, cookie, request.sessionOrNull());
            }
            send(exchange, response);
        }
    }

    private Response respond(Request request) throws Exception {
        if (request.method.equals("POST") && !request.hasValidFormToken()) {
            return Pages.forbidden();
        }
        boolean known = false;
        for (Route route : routes) {
            var match = route.path().matcher(request.path);
            if (!match.matches()) {
                continue;
            }
            known = true;
            if (!route.method().equals(request.method)) {
                continue;
            }
            if (match.groupCount() == 1) {
                request.id = Integer.parseInt(match.group(1));
            }
            Response refused = refuse(route, request);
            return refused != null ? refused : route.handler().handle(request);
        }
        return known ? Pages.error(405, "Metoda nu e permisă aici") : Pages.error(404, "Pagina nu există");
    }

    /** Răspunsul pentru cine nu are voie la rută sau null, dacă are. */
    private static Response refuse(Route route, Request request) {
        if (route.access() == Route.Access.PUBLIC) {
            return null;
        }
        Session session = request.sessionOrNull();
        if (session == null || session.account == null) {
            if (request.method.equals("GET")) {
                request.session().returnTo = request.path;
            }
            return Response.redirect("/login");
        }
        return route.access() == Route.Access.ADMIN && !session.isAdmin() ? Pages.forbidden() : null;
    }

    /** Citește cererea. Întoarce null dacă formularul e prea mare. */
    private Request read(HttpExchange exchange, String cookie) throws IOException {
        byte[] body = exchange.getRequestBody().readNBytes(MAX_FORM_BYTES + 1);
        if (body.length > MAX_FORM_BYTES) {
            return null;
        }
        // HEAD cere doar antetul aceleiași pagini.
        String method = exchange.getRequestMethod().equals("HEAD") ? "GET" : exchange.getRequestMethod();
        var address = exchange.getRequestURI();
        return new Request(method, address.getPath(), address.getRawQuery(), new String(body, StandardCharsets.UTF_8), sessions, cookie);
    }

    private static String cookie(HttpExchange exchange) {
        for (String header : exchange.getRequestHeaders().getOrDefault("Cookie", List.of())) {
            for (String cookie : header.split(";")) {
                String[] parts = cookie.strip().split("=", 2);
                if (parts.length == 2 && parts[0].equals(SESSION_COOKIE)) {
                    return parts[1];
                }
            }
        }
        return null;
    }

    /** Trimite cookie-ul doar dacă s-a schimbat. JavaScript nu îl poate citi, iar alte site-uri nu îl pot folosi. */
    private static void sendCookie(HttpExchange exchange, String received, Session session) {
        String settings = "; Path=/; HttpOnly; SameSite=Lax" + (isHttps(exchange) ? "; Secure" : "");
        if (session != null && !session.id.equals(received)) {
            exchange.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE + "=" + session.id + settings);
        } else if (session == null && received != null) {
            exchange.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE + "=; Max-Age=0" + settings);
        }
    }

    /** Caddy spune în acest antet cum a venit vizitatorul. */
    private static boolean isHttps(HttpExchange exchange) {
        return "https".equals(exchange.getRequestHeaders().getFirst("X-Forwarded-Proto"));
    }

    private static void send(HttpExchange exchange, Response response) throws IOException {
        var headers = exchange.getResponseHeaders();
        headers.set("Content-Type", response.contentType() + "; charset=utf-8");
        headers.set("Cache-Control", "no-store");
        headers.set("X-Content-Type-Options", "nosniff");
        headers.set("X-Frame-Options", "DENY");
        if (isHttps(exchange)) {
            headers.set("Strict-Transport-Security", "max-age=31536000");
        }
        if (response.location() != null) {
            headers.set("Location", response.location());
        }
        byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
        boolean empty = body.length == 0 || exchange.getRequestMethod().equals("HEAD");
        exchange.sendResponseHeaders(response.status(), empty ? -1 : body.length);
        if (!empty) {
            exchange.getResponseBody().write(body);
        }
    }
}
