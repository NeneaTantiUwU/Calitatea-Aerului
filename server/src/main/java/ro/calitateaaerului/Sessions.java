package ro.calitateaaerului;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/** Sesiunile, ținute în memorie: la repornirea serverului toți intră din nou în cont. */
final class Sessions {

    private static final Duration IDLE = Duration.ofMinutes(30);
    /** Vizitatorii fără cont nu pot umple memoria. */
    private static final int MAX_SESSIONS = 10_000;

    private final SecureRandom random = new SecureRandom();
    /** În ordinea folosirii: prima e cea nefolosită de cel mai mult timp. */
    private final Map<String, Session> sessions = new LinkedHashMap<>(16, 0.75f, true);

    /** Sesiunea cu acest cod sau null, dacă nu există ori a expirat. */
    synchronized Session find(String id) {
        removeExpired();
        Session session = id == null ? null : sessions.get(id);
        if (session != null) {
            session.lastUsed = Instant.now();
        }
        return session;
    }

    synchronized Session create(Account account) {
        removeExpired();
        if (sessions.size() >= MAX_SESSIONS) {
            // Întâi iese un vizitator fără cont, ca nimeni să nu fie scos din cont de trafic.
            var all = sessions.values();
            all.remove(all.stream().filter(session -> session.account == null).findFirst().orElse(all.iterator().next()));
        }
        var session = new Session(secret(), secret(), account);
        sessions.put(session.id, session);
        return session;
    }

    synchronized void remove(Session session) {
        sessions.remove(session.id);
    }

    private void removeExpired() {
        Instant limit = Instant.now().minus(IDLE);
        var oldest = sessions.values().iterator();
        while (oldest.hasNext() && oldest.next().lastUsed.isBefore(limit)) {
            oldest.remove();
        }
    }

    private String secret() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
