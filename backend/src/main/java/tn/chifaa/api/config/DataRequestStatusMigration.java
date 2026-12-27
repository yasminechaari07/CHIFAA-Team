package tn.chifaa.api.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * M7 : ajoute data_requests.status aux bases créées avant cette colonne.
 *
 * <p>schema.sql ne modifie pas une table qui existe déjà, et SQLite n'a pas de
 * « ADD COLUMN IF NOT EXISTS ». Relancée à chaque démarrage, cette classe ne change
 * plus rien une fois la base à jour. Elle passe après schema.sql et data.sql.</p>
 */
@Component
@DependsOnDatabaseInitialization
public class DataRequestStatusMigration {

    private static final Logger log = LoggerFactory.getLogger(DataRequestStatusMigration.class);

    private final JdbcTemplate jdbc;

    public DataRequestStatusMigration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void migrate() {
        Integer columns = jdbc.queryForObject(
                "select count(*) from pragma_table_info('data_requests') where name = 'status'", Integer.class);
        if (columns == null || columns == 0) {
            jdbc.execute("alter table data_requests add column status TEXT NOT NULL DEFAULT 'PENDING'"
                    + " CHECK (status IN ('PENDING','IN_PROGRESS','CLOSED'))");
            log.info("Colonne data_requests.status ajoutée");
        }
        // Lignes écrites sans statut : anciennes demandes, et demandes TEST de data.sql.
        jdbc.update("update data_requests set status = 'CLOSED' where closed_at is not null and status <> 'CLOSED'");
        jdbc.update("update data_requests set status = 'IN_PROGRESS'"
                + " where closed_at is null and handled_by is not null and status = 'PENDING'");
    }
}
