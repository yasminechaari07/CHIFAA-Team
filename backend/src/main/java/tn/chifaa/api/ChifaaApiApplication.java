package tn.chifaa.api;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ChifaaApiApplication {

    public static void main(String[] args) throws IOException {
        // SQLite ne crée pas le dossier du fichier de base : on le crée avant le démarrage.
        String dbFile = System.getenv().getOrDefault("CHIFAA_DB_FILE", "./data/chifaa.db");
        Path parent = Path.of(dbFile).toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        SpringApplication.run(ChifaaApiApplication.class, args);
    }
}
