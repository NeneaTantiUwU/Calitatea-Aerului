package ro.calitateaaerului;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Paginile HTML. Orice text care vine din afară trece prin `escape`, altfel ar putea conține cod (XSS). */
final class Pages {

    private static final DateTimeFormatter LOCAL_TIME =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.of("Europe/Bucharest"));

    private Pages() {
    }

    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String layout(String title, String content) {
        return """
                <!DOCTYPE html>
                <html lang="ro">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <meta name="color-scheme" content="light dark">
                  <title>%s · Calitatea aerului</title>
                </head>
                <body>
                <main>
                %s</main>
                </body>
                </html>
                """.formatted(title, content);
    }

    private static String formToken(Session session) {
        return "<input type=\"hidden\" name=\"%s\" value=\"%s\">".formatted(Request.FORM_TOKEN, session.formToken);
    }

    static String login(Session session, Map<String, String> query) {
        String message = "";
        if (query.containsKey("error")) {
            message = "<p role=\"alert\">Emailul sau parola nu sunt corecte. Încearcă din nou.</p>";
        } else if (query.containsKey("registered")) {
            message = "<p role=\"status\">Contul a fost creat. Acum poți intra.</p>";
        } else if (query.containsKey("logout")) {
            message = "<p role=\"status\">Ai ieșit din cont.</p>";
        }
        return layout("Intră în cont", """
                <h1>Intră în cont</h1>
                %s
                <form method="post" action="/login">%s
                  <p><label for="email">Email</label><br>
                    <input id="email" name="email" type="email" autocomplete="username" required autofocus></p>
                  <p><label for="password">Parolă</label><br>
                    <input id="password" name="password" type="password" autocomplete="current-password" required></p>
                  <p><button type="submit">Intră în cont</button></p>
                </form>
                <p>Nu ai cont? <a href="/register">Creează un cont</a></p>
                """.formatted(message, formToken(session)));
    }

    /** Erorile sunt null dacă datele sunt bune. Parola nu se trimite niciodată înapoi. */
    static String register(Session session, String email, String emailError, String passwordError) {
        return layout("Creează un cont", """
                <h1>Creează un cont</h1>
                <p>Ai nevoie de cont doar pentru setările tale. Datele despre aer se văd și fără cont.</p>
                <form method="post" action="/register" novalidate>%s
                  <p><label for="email">Email</label><br>
                    <input id="email" name="email" type="email" autocomplete="username" required value="%s"
                           aria-invalid="%s" aria-describedby="email-error"><br>
                    <strong id="email-error" role="alert">%s</strong></p>
                  <p><label for="password">Parolă</label><br>
                    <input id="password" name="password" type="password" autocomplete="new-password" minlength="10" required
                           aria-invalid="%s" aria-describedby="password-help password-error"><br>
                    <small id="password-help">Cel puțin 10 caractere.</small><br>
                    <strong id="password-error" role="alert">%s</strong></p>
                  <p><button type="submit">Creează contul</button></p>
                </form>
                <p>Ai deja cont? <a href="/login">Intră în cont</a></p>
                """.formatted(
                        formToken(session), escape(email),
                        emailError != null, emailError == null ? "" : emailError,
                        passwordError != null, passwordError == null ? "" : passwordError));
    }

    static String account(Session session) {
        return layout("Contul meu", """
                <h1>Contul meu</h1>
                <p>Email: %s</p>
                <p>Rol: %s</p>
                %s
                <form method="post" action="/logout">%s<button type="submit">Ieși din cont</button></form>
                """.formatted(
                        escape(session.account.email()), session.isAdmin() ? "administrator" : "utilizator",
                        session.isAdmin() ? "<p><a href=\"/admin\">Administrare</a></p>" : "", formToken(session)));
    }

    static String admin(Session session, List<AdminRepository.SensorStatus> sensors, List<AdminRepository.Run> runs) {
        String sensorRows = sensors.stream().map(sensor -> sensorRow(session, sensor)).collect(Collectors.joining());
        String journal = runs.isEmpty()
                ? "<p>Nu există preluări încă. Apar aici după ce pornește worker-ul.</p>\n"
                : """
                <table>
                  <thead><tr><th scope="col">Ora (România)</th><th scope="col">Număr</th><th scope="col">Sursă</th><th scope="col">Valori noi</th><th scope="col">Valori schimbate</th><th scope="col">Rezultat</th></tr></thead>
                  <tbody>
                %s  </tbody>
                </table>
                """.formatted(runs.stream().map(Pages::runRow).collect(Collectors.joining()));
        return layout("Administrare", """
                <h1>Administrare</h1>
                <p><a href="/account">Contul meu</a></p>

                <h2>Surse de date</h2>
                <p>Ce oprești nu mai colectează date, deci rămâne un gol până pornești la loc.</p>
                <table>
                  <thead><tr><th scope="col">Număr</th><th scope="col">Sursă</th><th scope="col">Stare</th><th scope="col">Acțiune</th></tr></thead>
                  <tbody>
                %s  </tbody>
                </table>

                <h2>Ultimele preluări</h2>
                %s""".formatted(sensorRows, journal));
    }

    private static String sensorRow(Session session, AdminRepository.SensorStatus sensor) {
        String source = escape(sensor.source());
        String action = sensor.active() ? "Oprește" : "Pornește";
        return """
                <tr>
                  <th scope="row">%d</th>
                  <td>%s</td>
                  <td>%s</td>
                  <td><form method="post" action="/admin/sensors/%d/active">%s
                    <input type="hidden" name="active" value="%s">
                    <button type="submit" aria-label="%s %s %d">%s</button></form></td>
                </tr>
                """.formatted(
                        sensor.id(), source, sensor.active() ? "pornit" : "oprit",
                        sensor.id(), formToken(session), !sensor.active(), action, source, sensor.id(), action);
    }

    private static String runRow(AdminRepository.Run run) {
        return "<tr><td>%s</td><td>%d</td><td>%s</td><td>%d</td><td>%d</td><td>%s</td></tr>\n".formatted(
                LOCAL_TIME.format(run.startedAt()), run.sensorId(), escape(run.source()), run.saved(), run.changed(),
                run.error() == null ? "reușit" : "eroare: " + escape(run.error()));
    }

    static Response forbidden() {
        return Response.html(403, layout("Acces refuzat", """
                <h1>Nu ai acces la această pagină</h1>
                <p>Pagina e doar pentru administrator sau formularul a expirat. Întoarce-te și încearcă din nou.</p>
                <p><a href="/account">Contul meu</a></p>
                """));
    }

    static Response error(int status, String message) {
        return Response.html(status, layout("Eroare", "<h1>%s</h1>\n".formatted(message)));
    }
}
