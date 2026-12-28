package ro.calitateaaerului;

import java.sql.SQLException;
import java.util.regex.Pattern;

/** Login, cont nou și pagina contului. */
final class AccountHandlers {

    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s.]+");
    private static final int MAX_EMAIL = 254;
    private static final int MIN_PASSWORD = 10;

    private final UserRepository users;

    AccountHandlers(UserRepository users) {
        this.users = users;
    }

    Response loginPage(Request request) {
        return Response.html(200, Pages.login(request.session(), request.query));
    }

    /** Același răspuns, fie că emailul nu există, fie că parola e greșită. */
    Response login(Request request) throws SQLException {
        String email = UserRepository.normalize(request.form.getOrDefault("email", ""));
        Account account = users.findByEmail(email).orElse(null);
        if (!Passwords.matches(request.form.getOrDefault("password", ""), account)) {
            return Response.redirect("/login?error");
        }
        String page = request.session().returnTo;
        request.signIn(account);
        return Response.redirect(page == null ? "/account" : page);
    }

    Response logout(Request request) {
        request.signOut();
        return Response.redirect("/login?logout");
    }

    Response registerPage(Request request) {
        return Response.html(200, Pages.register(request.session(), "", null, null));
    }

    /** Se citesc doar emailul și parola. Un câmp „role” trimis în plus se ignoră. */
    Response register(Request request) throws SQLException {
        String email = UserRepository.normalize(request.form.getOrDefault("email", ""));
        String password = request.form.getOrDefault("password", "");
        String emailError = emailError(email);
        String passwordError = passwordError(password);
        if (emailError == null && passwordError == null) {
            if (users.create(email, Passwords.hash(password))) {
                return Response.redirect("/login?registered");
            }
            emailError = "Există deja un cont cu acest email. Intră în cont sau folosește alt email.";
        }
        return Response.html(200, Pages.register(request.session(), email, emailError, passwordError));
    }

    Response accountPage(Request request) {
        return Response.html(200, Pages.account(request.session()));
    }

    private static String emailError(String email) {
        if (email.isEmpty()) {
            return "Scrie adresa de email.";
        }
        if (email.length() > MAX_EMAIL) {
            return "Adresa de email e prea lungă.";
        }
        return EMAIL.matcher(email).matches() ? null : "Adresa de email nu e corectă. Exemplu: nume@exemplu.ro";
    }

    private static String passwordError(String password) {
        if (password.length() < MIN_PASSWORD) {
            return "Parola trebuie să aibă cel puțin 10 caractere.";
        }
        return Passwords.isTooLong(password) ? "Parola e prea lungă. Alege una de cel mult 36 de caractere." : null;
    }
}
