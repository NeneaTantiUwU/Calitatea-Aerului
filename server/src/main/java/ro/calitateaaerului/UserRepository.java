package ro.calitateaaerului;

import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

/** Conturile din baza de date. */
final class UserRepository {

    private final Database database;

    UserRepository(Database database) {
        this.database = database;
    }

    /** „ Ana@Example.com” și „ana@example.com” sunt același cont. */
    static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    Optional<Account> findByEmail(String email) throws SQLException {
        return database.query("SELECT email, password_hash, role FROM users WHERE email = ?",
                row -> new Account(row.getString("email"), row.getString("password_hash"), row.getString("role")),
                email).stream().findFirst();
    }

    /** Creează un cont de utilizator. Întoarce false dacă emailul e folosit deja. */
    boolean create(String email, String passwordHash) throws SQLException {
        return database.update("INSERT INTO users (email, password_hash) VALUES (?, ?) ON CONFLICT (email) DO NOTHING",
                email, passwordHash) == 1;
    }
}
