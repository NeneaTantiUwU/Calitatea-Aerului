package ro.calitateaaerului;

import java.util.Locale;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class UserRepository {

    record Account(String email, String passwordHash, String role) {
    }

    private final JdbcClient jdbc;

    UserRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** „ Ana@Example.com” și „ana@example.com” sunt același cont. */
    static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    Optional<Account> findByEmail(String email) {
        return jdbc.sql("SELECT email, password_hash, role FROM users WHERE email = ?")
                .param(email)
                .query(Account.class)
                .optional();
    }

    /** Creează un cont de utilizator. Întoarce false dacă emailul e folosit deja. */
    boolean create(String email, String passwordHash) {
        return jdbc.sql("INSERT INTO users (email, password_hash) VALUES (?, ?) ON CONFLICT (email) DO NOTHING")
                .params(email, passwordHash)
                .update() == 1;
    }
}
