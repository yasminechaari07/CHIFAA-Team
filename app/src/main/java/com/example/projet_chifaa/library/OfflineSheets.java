package com.example.projet_chifaa.library;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.projet_chifaa.session.DemoAccount;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Copies des fiches déjà ouvertes, pour les relire sans réseau : un fichier JSON par fiche,
 * dans l'espace privé de l'app, avec un dossier par compte.
 */
final class OfflineSheets {

    private final File folder;

    OfflineSheets(File folder) {
        this.folder = folder;
    }

    /** Dossier jamais sauvegardé dans le cloud : les fiches lues peuvent en dire long. */
    static OfflineSheets of(Context context, DemoAccount account) {
        String owner = account.getUserPid() != null ? account.getUserPid() : account.pseudonym;
        return new OfflineSheets(new File(context.getNoBackupFilesDir(), "sheets/" + owner));
    }

    /** Garde la réponse du serveur telle quelle ; remplace une copie plus ancienne. */
    void save(String id, String json) {
        try {
            Files.createDirectories(folder.toPath());
            Files.write(file(id).toPath(), json.getBytes(StandardCharsets.UTF_8));
        } catch (IOException exception) {
            // Téléphone plein, par exemple : la fiche reste lisible en ligne.
            Log.w("OfflineSheets", "Copie impossible", exception);
        }
    }

    void remove(String id) {
        file(id).delete();
    }

    /** Copie lisible, ou null. Une copie expirée est supprimée. */
    @Nullable
    Sheet find(String id, LocalDate today) {
        File file = file(id);
        if (!file.exists()) {
            return null;
        }
        try {
            Sheet sheet = Sheet.fromJson(
                    new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
            // Même règle que le serveur : visible jusqu'au jour d'expiration compris.
            if (sheet.expiryDate == null || !sheet.expiryDate.isBefore(today)) {
                return sheet;
            }
        } catch (IOException | JSONException exception) {
            Log.w("OfflineSheets", "Copie illisible", exception);
        }
        file.delete();
        return null;
    }

    /** Toutes les copies lisibles, dans l'ordre des identifiants. */
    List<Sheet> findAll(LocalDate today) {
        List<Sheet> sheets = new ArrayList<>();
        String[] names = folder.list();
        if (names != null) {
            Arrays.sort(names);
            for (String name : names) {
                Sheet sheet = find(name.replace(".json", ""), today);
                if (sheet != null) {
                    sheets.add(sheet);
                }
            }
        }
        return sheets;
    }

    private File file(String id) {
        return new File(folder, id + ".json");
    }
}
