package tn.chifaa.api.security;

import java.util.Arrays;
import java.util.Optional;

/** Rôles du personnel qui ont un espace. 'dbCode' est la valeur de la colonne staff.role. */
public enum StaffRole {
    DATA_STEWARD("Data steward", "DS"),
    CLINICAL_REVIEWER("Clinical reviewer", "CR"),
    SAFETY_REVIEWER("Safety reviewer", "SR"),
    CONTENT_TEAM("Content team", "CT"),
    ADMIN("Admin", "AD");

    private final String dbCode;
    /** Début des codes de ce rôle : 'DS' pour 'DS-01'. */
    private final String idPrefix;

    StaffRole(String dbCode, String idPrefix) {
        this.dbCode = dbCode;
        this.idPrefix = idPrefix;
    }

    public String idPrefix() {
        return idPrefix;
    }

    public String dbCode() {
        return dbCode;
    }

    /** Vide si le rôle n'existe pas. */
    public static Optional<StaffRole> fromDb(String dbCode) {
        return Arrays.stream(values()).filter(role -> role.dbCode.equals(dbCode)).findFirst();
    }
}
