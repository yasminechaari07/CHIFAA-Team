package tn.chifaa.api.repository;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

/** schema.sql et data.sql, sur une base SQLite en mémoire. */
abstract class FictionalDataTestBase {

    protected Connection connection;

    @BeforeEach
    void createDatabase() throws Exception {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        run("schema.sql");
        run("data.sql");
    }

    @AfterEach
    void close() throws Exception {
        connection.close();
    }

    protected void run(String script) {
        ScriptUtils.executeSqlScript(connection,
                new EncodedResource(new ClassPathResource(script), StandardCharsets.UTF_8),
                false, false, "--", ";;", "/*", "*/");
    }

    protected String query(String sql) throws Exception {
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getString(1);
        }
    }
}
