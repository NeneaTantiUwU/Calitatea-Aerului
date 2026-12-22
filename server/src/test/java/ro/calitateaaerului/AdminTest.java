package ro.calitateaaerului;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminTest {

    private static final RequestPostProcessor ADMIN = user("admin@example.com").roles("ADMIN");
    private static final RequestPostProcessor USER = user("ana@example.com").roles("USER");

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void emptyDatabase(@Autowired DataSource dataSource) throws Exception {
        TestDatabase.reset(dataSource);
    }

    private static MockHttpServletRequestBuilder setActive(int sensorId, boolean active) {
        return post("/admin/sensors/{id}/active", sensorId).with(csrf()).param("active", String.valueOf(active));
    }

    private int activeSensors() {
        return jdbc.sql("SELECT count(*) FROM sensors WHERE active").query(Integer.class).single();
    }

    @Test
    @DisplayName("administrarea: fără cont trimite la login, utilizatorul primește 403, administratorul intră")
    void access() throws Exception {
        mvc.perform(get("/admin")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/admin").with(USER)).andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(ADMIN)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("administratorul oprește un senzor, iar acesta dispare din API; apoi îl pornește la loc")
    void adminStopsSensor() throws Exception {
        mvc.perform(setActive(93201, false).with(ADMIN)).andExpect(redirectedUrl("/admin"));
        mvc.perform(get("/api/sensors")).andExpect(jsonPath("$[?(@.id == 93201)]").isEmpty());

        mvc.perform(setActive(93201, true).with(ADMIN)).andExpect(redirectedUrl("/admin"));
        mvc.perform(get("/api/sensors")).andExpect(jsonPath("$[?(@.id == 93201)]").isNotEmpty());
    }

    @Test
    @DisplayName("un utilizator obișnuit nu poate opri un senzor, nici trimițând cererea direct")
    void userCannotStopSensor() throws Exception {
        mvc.perform(setActive(93201, false).with(USER)).andExpect(status().isForbidden());
        mvc.perform(setActive(93201, false)).andExpect(redirectedUrl("/login"));
        assertThat(activeSensors()).isEqualTo(5);
    }

    @Test
    @DisplayName("fără protecția CSRF, nici administratorul nu poate opri un senzor")
    void csrfIsRequired() throws Exception {
        mvc.perform(post("/admin/sensors/93201/active").param("active", "false").with(ADMIN)).andExpect(status().isForbidden());
        assertThat(activeSensors()).isEqualTo(5);
    }

    @Test
    @DisplayName("un senzor inexistent dă 404")
    void unknownSensor() throws Exception {
        mvc.perform(setActive(7, false).with(ADMIN)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("jurnalul arată eroarea ca text, fără să execute cod din ea (XSS)")
    void journalIsEscaped() throws Exception {
        jdbc.sql("INSERT INTO ingestion_runs (sensor_id, started_at, saved, changed, error) VALUES (93201, now(), 0, 0, '<script>alert(1)</script>')").update();
        mvc.perform(get("/admin").with(ADMIN))
                .andExpect(content().string(containsString("&lt;script&gt;alert(1)&lt;/script&gt;")))
                .andExpect(content().string(not(containsString("<script>alert(1)"))));
    }
}
