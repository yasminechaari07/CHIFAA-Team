package tn.chifaa.api.service;

/** M7 : export des données de l'utilisatrice connectée. */
public interface DataExportService {

    /** Fichier JSON, en UTF-8. */
    byte[] exportJson(String userPid);

    /** Fichier CSV, en UTF-8 : une ligne par valeur (section ; enregistrement ; champ ; valeur). */
    byte[] exportCsv(String userPid);
}
