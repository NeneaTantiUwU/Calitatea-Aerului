package ro.calitateaaerului;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/** Pregătește o schemă goală, cu aceleași migrări pe care le rulează aplicația. */
final class TestDatabase {

    private TestDatabase() {
    }

    static void reset(DataSource dataSource) throws Exception {
        var jdbc = JdbcClient.create(dataSource);
        jdbc.sql("DROP SCHEMA IF EXISTS server_test CASCADE").update();
        jdbc.sql("CREATE SCHEMA server_test").update();

        List<Path> migrations;
        try (var files = Files.list(Path.of("../migrations"))) {
            migrations = files.filter(file -> file.toString().endsWith(".sql")).sorted().toList();
        }
        var populator = new ResourceDatabasePopulator();
        populator.setSqlScriptEncoding(StandardCharsets.UTF_8.name());
        migrations.forEach(file -> populator.addScript(new FileSystemResource(file)));
        populator.execute(dataSource);
    }
}
