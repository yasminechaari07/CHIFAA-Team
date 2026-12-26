package com.example.projet_chifaa.directory;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Copie de tout l'annuaire, pour le consulter sans réseau. Un seul fichier pour le téléphone :
 * l'annuaire est le même pour toutes et ne dit rien de l'utilisatrice.
 */
final class DirectoryCopy {

    private final File file;

    DirectoryCopy(File file) {
        this.file = file;
    }

    static DirectoryCopy of(Context context) {
        return new DirectoryCopy(new File(context.getNoBackupFilesDir(), "directory.json"));
    }

    /** Garde la réponse du serveur telle quelle ; remplace la copie précédente. */
    void save(String json) {
        try {
            Files.write(file.toPath(), json.getBytes(StandardCharsets.UTF_8));
        } catch (IOException exception) {
            // Téléphone plein, par exemple : l'annuaire reste lisible en ligne.
            Log.w("DirectoryCopy", "Copie impossible", exception);
        }
    }

    /** null s'il n'y a pas de copie lisible. */
    @Nullable
    List<HelpService> read() {
        if (!file.exists()) {
            return null;
        }
        try {
            return HelpService.listFromJson(
                    new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        } catch (IOException | JSONException exception) {
            Log.w("DirectoryCopy", "Copie illisible", exception);
            return null;
        }
    }

    @Nullable
    HelpService find(String id) {
        List<HelpService> services = read();
        return services == null ? null : services.stream()
                .filter(service -> service.id.equals(id)).findFirst().orElse(null);
    }

    /** Jour de l'enregistrement : un numéro a pu changer depuis. */
    LocalDate savedOn() {
        return Instant.ofEpochMilli(file.lastModified()).atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
