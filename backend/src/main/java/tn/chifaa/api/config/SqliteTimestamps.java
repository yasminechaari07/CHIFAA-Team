package tn.chifaa.api.config;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/** Converts SQLite's ISO timestamp text values to API date-time values. */
public final class SqliteTimestamps {
    private SqliteTimestamps() {}

    public static OffsetDateTime parse(String value) {
        if (value == null) return null;
        String normalized = value.replace(' ', 'T');
        if (normalized.endsWith("Z") || normalized.matches(".*[+-]\\d{2}:\\d{2}$")) {
            return OffsetDateTime.parse(normalized);
        }
        return OffsetDateTime.parse(normalized + "Z");
    }
}
