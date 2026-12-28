package ro.calitateaaerului;

import java.util.Map;

/** Ce trimitem înapoi. `location` e pagina la care mutăm vizitatorul sau null. */
record Response(int status, String contentType, String body, String location) {

    static Response html(int status, String body) {
        return new Response(status, "text/html", body, null);
    }

    static Response json(int status, Object value) {
        return new Response(status, "application/json", Json.write(value), null);
    }

    static Response jsonError(int status, String message) {
        return json(status, Map.of("error", message));
    }

    static Response redirect(String location) {
        return new Response(302, "text/plain", "", location);
    }
}
