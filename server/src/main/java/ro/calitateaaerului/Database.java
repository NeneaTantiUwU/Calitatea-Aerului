package ro.calitateaaerului;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Legătura cu PostgreSQL. Fiecare comandă își deschide conexiunea și o închide la final.
 * Valorile se trimit separat de SQL, prin semnul „?”, deci nu pot schimba comanda (SQL injection).
 */
final class Database {

    /** Transformă un rând din rezultat într-un obiect. */
    interface RowReader<T> {
        T read(ResultSet row) throws SQLException;
    }

    private final String url;
    private final Properties settings = new Properties();

    Database(String url, String user, String password) {
        this.url = url;
        settings.setProperty("user", user);
        settings.setProperty("password", password);
        // Secunde. Dacă baza de date nu răspunde, vizitatorul primește o eroare, nu așteaptă la nesfârșit.
        settings.setProperty("connectTimeout", "3");
        settings.setProperty("loginTimeout", "3");
        settings.setProperty("socketTimeout", "30");
    }

    Connection connect() throws SQLException {
        return DriverManager.getConnection(url, settings);
    }

    <T> List<T> query(String sql, RowReader<T> reader, Object... values) throws SQLException {
        try (var connection = connect(); var statement = prepare(connection, sql, values); var rows = statement.executeQuery()) {
            var results = new ArrayList<T>();
            while (rows.next()) {
                results.add(reader.read(rows));
            }
            return results;
        }
    }

    /** Întoarce numărul de rânduri schimbate. */
    int update(String sql, Object... values) throws SQLException {
        try (var connection = connect(); var statement = prepare(connection, sql, values)) {
            return statement.executeUpdate();
        }
    }

    private static PreparedStatement prepare(Connection connection, String sql, Object... values) throws SQLException {
        var statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
        return statement;
    }
}
