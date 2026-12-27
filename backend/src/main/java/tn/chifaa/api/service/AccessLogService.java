package tn.chifaa.api.service;

/** Journal d'accès : à appeler chaque fois que le personnel lit ou modifie des données d'utilisatrices. */
public interface AccessLogService {

    /** Valeur de recordRef quand toute une liste a été affichée. */
    String WHOLE_LIST = "liste";

    /**
     * @param action 'Read', 'Export', 'Edit' ou 'Delete'
     * @param purpose 'Safety follow-up', 'Support', 'Analysis', 'Maintenance', 'Audit' ou 'Other'
     */
    void record(String staffId, String tableName, String recordRef, String action, String purpose);
}
