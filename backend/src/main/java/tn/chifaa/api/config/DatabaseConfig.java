package tn.chifaa.api.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/** Creates the project-local SQLite file and initializes its schema on first launch. */
@Configuration
public class DatabaseConfig {

    @Bean
    public HikariDataSource dataSource(DataSourceProperties properties) throws IOException {
        Files.createDirectories(Path.of("data"));
        HikariDataSource pool = properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class).build();
        pool.setPoolName("chifaa-sqlite");
        pool.setMaximumPoolSize(1);
        pool.setConnectionInitSql("PRAGMA foreign_keys=ON");
        return pool;
    }

    @Bean
    public DataSourceInitializer sqliteSchema(HikariDataSource dataSource) {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("schema-sqlite.sql"));
        DataSourceInitializer initializer = new DataSourceInitializer();
        initializer.setDataSource(dataSource);
        initializer.setDatabasePopulator(populator);
        return initializer;
    }
}
