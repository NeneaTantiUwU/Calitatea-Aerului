package ro.calitateaaerului;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

/** Ce a cerut vizitatorul. */
final class Request {

    /** Câmpul ascuns din formulare. */
    static final String FORM_TOKEN = "_csrf";

    final String method;
    final String path;
    /** Ce e după „?” în adresă. */
    final Map<String, String> query;
    /** Câmpurile formularului trimis. */
    final Map<String, String> form;
    /** Numărul din adresă, pentru rute ca „/admin/sensors/{id}/active”. */
    int id;

    private final Sessions sessions;
    private Session session;

    Request(String method, String path, String query, String form, Sessions sessions, String sessionId) {
        this.method = method;
        this.path = path;
        this.query = parse(query);
        this.form = parse(form);
        this.sessions = sessions;
        this.session = sessions.find(sessionId);
    }

    /** Sesiunea se creează doar când o pagină are nevoie de ea. */
    Session session() {
        if (session == null) {
            session = sessions.create(null);
        }
        return session;
    }

    Session sessionOrNull() {
        return session;
    }

    /** Codul sesiunii se schimbă la login, ca unul aflat dinainte să nu mai folosească nimănui. */
    void signIn(Account account) {
        signOut();
        session = sessions.create(account);
    }

    void signOut() {
        if (session != null) {
            sessions.remove(session);
            session = null;
        }
    }

    boolean hasValidFormToken() {
        return session != null && MessageDigest.isEqual(
                session.formToken.getBytes(StandardCharsets.UTF_8),
                form.getOrDefault(FORM_TOKEN, "").getBytes(StandardCharsets.UTF_8));
    }

    /** „a=1&b=doi+cuvinte” devine {a: "1", b: "doi cuvinte"}. */
    private static Map<String, String> parse(String text) {
        var values = new HashMap<String, String>();
        if (text == null || text.isEmpty()) {
            return values;
        }
        for (String pair : text.split("&")) {
            String[] parts = pair.split("=", 2);
            values.put(decode(parts[0]), parts.length == 2 ? decode(parts[1]) : "");
        }
        return values;
    }

    private static String decode(String text) {
        return URLDecoder.decode(text, StandardCharsets.UTF_8);
    }
}
