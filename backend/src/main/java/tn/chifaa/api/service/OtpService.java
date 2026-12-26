package tn.chifaa.api.service;

/** Code de vérification envoyé par SMS (simulé sur l'émulateur). */
public interface OtpService {

    /** Génère un nouveau code, l'envoie par SMS et renvoie sa durée de validité en secondes. */
    long sendCode(String phone);

    /**
     * Vérifie le code saisi. Renvoie un jeton de vérification à présenter à l'inscription.
     * Erreurs : 400 code incorrect, 410 code expiré ou absent, 429 trop d'essais.
     */
    String verifyCode(String phone, String code);

    /** Utilise le jeton une seule fois ; 403 s'il est absent, faux ou expiré. */
    void consumeVerification(String phone, String verificationToken);
}
