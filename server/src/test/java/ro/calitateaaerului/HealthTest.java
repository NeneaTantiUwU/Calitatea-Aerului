package ro.calitateaaerului;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HealthTest {

    @Autowired
    MockMvc mvc;

    @Test
    @DisplayName("/health răspunde 200 când baza de date merge")
    void databaseUp() throws Exception {
        mvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"status\":\"ok\"}"));
    }

    @Test
    @DisplayName("/health răspunde 503, fără detalii interne, când baza de date nu merge")
    void databaseDown() throws Exception {
        var noDatabase = new DriverManagerDataSource("jdbc:postgresql://localhost:1/nimic", "postgres", "secret");
        var mvcWithoutDatabase = MockMvcBuilders.standaloneSetup(new HealthController(JdbcClient.create(noDatabase))).build();

        mvcWithoutDatabase.perform(get("/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string("{\"status\":\"error\"}"));
    }
}
