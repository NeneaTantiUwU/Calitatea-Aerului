package ro.calitateaaerului;

import static org.assertj.core.api.Assertions.assertThat;
import static ro.calitateaaerului.TestApp.location;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ro.calitateaaerului.TestApp.Browser;

class AccountTest {

    private static final String EMAIL = "ana@example.com";
    private static final String PASSWORD = "parola-de-test";

    TestApp app;
    Browser browser;

    @BeforeEach
    void start() throws Exception {
        app = new TestApp();
        browser = app.browser();
    }

    @AfterEach
    void stop() {
        app.close();
    }

    private int users() throws Exception {
        return app.count("SELECT count(*) FROM users");
    }

    @Test
    @DisplayName("contul nou are rolul utilizator, iar parola e salvată doar criptată")
    void passwordIsHashed() throws Exception {
        assertThat(location(browser.register(EMAIL, PASSWORD))).isEqualTo("/login?registered");

        assertThat(app.text("SELECT email FROM users")).isEqualTo(EMAIL);
        assertThat(app.text("SELECT role FROM users")).isEqualTo("USER");
        assertThat(app.text("SELECT password_hash FROM users")).startsWith("$2").doesNotContain(PASSWORD);
    }

    @Test
    @DisplayName("un email folosit deja e refuzat, chiar scris cu litere mari")
    void duplicateEmail() throws Exception {
        browser.register(EMAIL, PASSWORD);
        var response = browser.register(" ANA@Example.com ", PASSWORD);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("Există deja un cont");
        assertThat(users()).isEqualTo(1);
    }

    @ParameterizedTest(name = "{0} / {1}")
    @CsvSource({
        "'', parola-de-test, Scrie adresa de email",
        "ana, parola-de-test, Adresa de email nu e corectă",
        "ana@example.com, '', cel puțin 10 caractere",
        "ana@example.com, 123456789, cel puțin 10 caractere",
        "ana@example.com, ăăăăăăăăăăăăăăăăăăăăăăăăăăăăăăăăăăăăă, Parola e prea lungă",
    })
    @DisplayName("datele greșite sunt refuzate, cu mesaj clar")
    void invalidInput(String email, String password, String message) throws Exception {
        var response = browser.register(email, password);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains(message);
        assertThat(users()).isZero();
    }

    @Test
    @DisplayName("parola nu apare înapoi în pagină după o greșeală")
    void passwordIsNotEchoed() throws Exception {
        assertThat(browser.register("ana", PASSWORD).body()).doesNotContain(PASSWORD);
    }

    @Test
    @DisplayName("nimeni nu se poate face singur administrator prin formular")
    void roleCannotBeSent() throws Exception {
        browser.post("/register", "email", EMAIL, "password", PASSWORD, "role", "ADMIN");
        assertThat(app.text("SELECT role FROM users")).isEqualTo("USER");
    }

    @Test
    @DisplayName("login cu date corecte, indiferent de literele mari din email")
    void login() throws Exception {
        browser.register(EMAIL, PASSWORD);
        assertThat(location(browser.login("Ana@example.com", PASSWORD))).isEqualTo("/account");
        assertThat(browser.get("/account").body()).contains("Email: " + EMAIL, "Rol: utilizator");
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"ana@example.com, parola-gresita", "necunoscut@example.com, parola-de-test", "''' OR ''1''=''1', parola-de-test"})
    @DisplayName("login greșit: același răspuns, fie că emailul există sau nu")
    void loginFails(String email, String password) throws Exception {
        browser.register(EMAIL, PASSWORD);
        assertThat(location(browser.login(email, password))).isEqualTo("/login?error");
        assertThat(location(browser.get("/account"))).isEqualTo("/login");
    }

    @Test
    @DisplayName("merg și conturile create înainte, cu criptarea făcută de Spring")
    void oldHashesStillWork() throws Exception {
        // „parola-de-test”, criptată cu bcrypt 2a și costul 10, cum făcea vechiul server.
        String hash = at.favre.lib.crypto.bcrypt.BCrypt.with(at.favre.lib.crypto.bcrypt.BCrypt.Version.VERSION_2A)
                .hashToString(10, PASSWORD.toCharArray());
        assertThat(hash).startsWith("$2a$10$");
        app.database.update("INSERT INTO users (email, password_hash) VALUES (?, ?)", EMAIL, hash);
        assertThat(location(browser.login(EMAIL, PASSWORD))).isEqualTo("/account");
    }

    @Test
    @DisplayName("codul sesiunii se schimbă la login, iar după ieșire nu mai e bun")
    void sessionChanges() throws Exception {
        browser.register(EMAIL, PASSWORD);
        String before = browser.sessionId();
        browser.login(EMAIL, PASSWORD);
        String signedIn = browser.sessionId();
        assertThat(signedIn).isNotEqualTo(before);

        assertThat(location(browser.post("/logout"))).isEqualTo("/login?logout");
        assertThat(location(app.browser().get("/account", "Cookie", "SESSION=" + signedIn))).isEqualTo("/login");
    }

    @Test
    @DisplayName("contul meu cere login")
    void accountNeedsLogin() throws Exception {
        assertThat(location(browser.get("/account"))).isEqualTo("/login");
    }

    @Test
    @DisplayName("un formular fără protecția CSRF e refuzat")
    void csrfIsRequired() throws Exception {
        assertThat(browser.postWithoutToken("/register", "email", EMAIL, "password", PASSWORD).statusCode()).isEqualTo(403);
        browser.get("/login");
        assertThat(browser.postWithoutToken("/register", "email", EMAIL, "password", PASSWORD, "_csrf", "inventat").statusCode()).isEqualTo(403);
        assertThat(users()).isZero();
    }

    @ParameterizedTest
    @CsvSource({"/login", "/register", "/api/sensors", "/health"})
    @DisplayName("paginile publice merg fără cont")
    void publicPages(String path) throws Exception {
        assertThat(browser.get(path).statusCode()).isEqualTo(200);
    }

    @Test
    @DisplayName("cererile greșite primesc un răspuns clar, nu blochează serverul")
    void badRequests() throws Exception {
        assertThat(browser.get("/nu-exista").statusCode()).isEqualTo(404);
        assertThat(browser.send("/register", "email=%zz").statusCode()).isEqualTo(400);
        assertThat(browser.post("/health").statusCode()).isEqualTo(405);
        assertThat(browser.register(EMAIL, "x".repeat(20_000)).statusCode()).isEqualTo(413);
        assertThat(browser.get("/health").statusCode()).isEqualTo(200);
    }
}
