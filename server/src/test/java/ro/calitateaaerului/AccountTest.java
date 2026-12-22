package ro.calitateaaerului;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccountTest {

    private static final String EMAIL = "ana@example.com";
    private static final String PASSWORD = "parola-de-test";

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void emptyDatabase(@Autowired DataSource dataSource) throws Exception {
        TestDatabase.reset(dataSource);
    }

    private ResultActions register(String email, String password) throws Exception {
        return mvc.perform(post("/register").with(csrf()).param("email", email).param("password", password));
    }

    private int users() {
        return jdbc.sql("SELECT count(*) FROM users").query(Integer.class).single();
    }

    @Test
    @DisplayName("contul nou are rolul utilizator, iar parola e salvată doar criptată")
    void passwordIsHashed() throws Exception {
        register(EMAIL, PASSWORD).andExpect(redirectedUrl("/login?registered"));

        var row = jdbc.sql("SELECT email, password_hash, role FROM users").query().singleRow();
        assertThat(row).containsEntry("email", EMAIL).containsEntry("role", "USER");
        assertThat((String) row.get("password_hash")).startsWith("$2").doesNotContain(PASSWORD);
    }

    @Test
    @DisplayName("un email folosit deja e refuzat, chiar scris cu litere mari")
    void duplicateEmail() throws Exception {
        register(EMAIL, PASSWORD);
        register(" ANA@Example.com ", PASSWORD).andExpect(status().isOk()).andExpect(content().string(containsString("Există deja un cont")));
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
        register(email, password).andExpect(status().isOk()).andExpect(content().string(containsString(message)));
        assertThat(users()).isZero();
    }

    @Test
    @DisplayName("parola nu apare înapoi în pagină după o greșeală")
    void passwordIsNotEchoed() throws Exception {
        register("ana", PASSWORD).andExpect(content().string(not(containsString(PASSWORD))));
    }

    @Test
    @DisplayName("nimeni nu se poate face singur administrator prin formular")
    void roleCannotBeSent() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("email", EMAIL).param("password", PASSWORD).param("role", "ADMIN"));
        assertThat(jdbc.sql("SELECT role FROM users").query(String.class).single()).isEqualTo("USER");
    }

    @Test
    @DisplayName("login cu date corecte, indiferent de literele mari din email")
    void login() throws Exception {
        register(EMAIL, PASSWORD);
        mvc.perform(formLogin().userParameter("email").user("Ana@example.com").password(PASSWORD))
                .andExpect(authenticated().withUsername(EMAIL).withRoles("USER"))
                .andExpect(redirectedUrl("/account"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"ana@example.com, parola-gresita", "necunoscut@example.com, parola-de-test", "''' OR ''1''=''1', parola-de-test"})
    @DisplayName("login greșit: același răspuns, fie că emailul există sau nu")
    void loginFails(String email, String password) throws Exception {
        register(EMAIL, PASSWORD);
        mvc.perform(formLogin().userParameter("email").user(email).password(password))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @DisplayName("contul meu cere login")
    void accountNeedsLogin() throws Exception {
        mvc.perform(get("/account")).andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("un formular fără protecția CSRF e refuzat")
    void csrfIsRequired() throws Exception {
        mvc.perform(post("/register").param("email", EMAIL).param("password", PASSWORD)).andExpect(status().isForbidden());
        assertThat(users()).isZero();
    }

    @ParameterizedTest
    @CsvSource({"/login", "/register", "/api/sensors", "/health"})
    @DisplayName("paginile publice merg fără cont")
    void publicPages(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isOk());
    }
}
