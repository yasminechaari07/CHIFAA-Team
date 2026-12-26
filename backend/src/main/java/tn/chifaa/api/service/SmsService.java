package tn.chifaa.api.service;

public interface SmsService {

    /**
     * Envoie un SMS sur l'appareil de test (jamais au numéro saisi par l'utilisatrice).
     *
     * @return false si l'envoi a échoué
     */
    boolean send(String text);
}
