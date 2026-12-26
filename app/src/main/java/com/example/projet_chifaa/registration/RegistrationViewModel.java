package com.example.projet_chifaa.registration;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.example.projet_chifaa.profile.AgeBand;
import com.example.projet_chifaa.profile.Governorate;
import com.example.projet_chifaa.profile.PreferredLanguage;
import com.example.projet_chifaa.profile.UserProfile;
import com.example.projet_chifaa.session.DemoAccount;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

/**
 * État de l'inscription ou de la connexion, partagé entre les étapes.
 *
 * <p>Il survit à une rotation du téléphone, mais reste uniquement en mémoire :
 * il disparaît à la fermeture du parcours.</p>
 */
public class RegistrationViewModel extends ViewModel {

    private final Map<ConsentType, ConsentStatus> consents = new EnumMap<>(ConsentType.class);

    private boolean started;
    /** null tant qu'aucune réponse n'a été donnée. */
    @Nullable
    private Boolean adult;
    private String nickname = "";
    private String phone = "";
    private String demoCode;
    private String verificationToken;
    /** Profil saisi pendant l'inscription ; null tant que l'étape profil n'est pas validée. */
    @Nullable
    private UserProfile profile;

    void setPhone(String phone) { this.phone = phone; }
    /** Numéro au format international (+216...). */
    public String getPhone() { return phone; }
    public String getNickname() { return nickname; }
    void setDemoCode(String demoCode) { this.demoCode = demoCode; }
    String getDemoCode() { return demoCode; }
    /** Jeton reçu quand le code SMS est validé ; exigé par le serveur pour créer le compte. */
    void setVerificationToken(String verificationToken) { this.verificationToken = verificationToken; }
    public String getVerificationToken() { return verificationToken; }

    public RegistrationViewModel() {
        // Aucun consentement n'est accordé par défaut.
        for (ConsentType type : ConsentType.values()) {
            consents.put(type, ConsentStatus.PENDING);
        }
    }

    void start() {
        started = true;
    }

    /** Faux si Android a fermé l'application en arrière-plan : les réponses sont perdues. */
    boolean isStarted() {
        return started;
    }

    @Nullable
    public Boolean getAdult() {
        return adult;
    }

    public void setAdult(@Nullable Boolean adult) {
        this.adult = adult;
    }

    public ConsentStatus getConsent(ConsentType type) {
        return consents.get(type);
    }

    /** Enregistre une réponse sans toucher aux autres consentements. */
    public void setConsent(ConsentType type, ConsentStatus status) {
        consents.put(type, status);
    }

    @Nullable
    public UserProfile getProfile() {
        return profile;
    }

    public void setProfile(UserProfile profile) {
        this.profile = profile;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname.trim();
    }

    /**
     * Crée le compte fictif de l'inscription.
     *
     * @throws IllegalStateException si une règle du parcours n'est pas respectée
     */
    public DemoAccount createAccount() {
        if (!Boolean.TRUE.equals(adult)) {
            throw new IllegalStateException("Âge non confirmé");
        }
        if (consents.containsValue(ConsentStatus.PENDING)) {
            throw new IllegalStateException("Consentement sans réponse");
        }
        if (consents.get(ConsentType.SERVICE) != ConsentStatus.ACCEPTED) {
            throw new IllegalStateException("Compte impossible sans accord pour le service");
        }
        if (profile == null) {
            throw new IllegalStateException("Profil non rempli");
        }
        DemoAccount account = new DemoAccount(nickname, consents);
        account.setProfile(profile);
        return account;
    }

    /**
     * Compte connecté, reconstruit avec les données du serveur. Une finalité absente
     * de la liste n'est pas acceptée.
     */
    static DemoAccount existingAccount(String userPid, String accessToken, String ageBand,
                                       String governorate, String preferredLanguage,
                                       Collection<String> consentPurposes) {
        Map<ConsentType, ConsentStatus> consents = new EnumMap<>(ConsentType.class);
        for (ConsentType type : ConsentType.values()) {
            consents.put(type, consentPurposes.contains(type.apiCode)
                    ? ConsentStatus.ACCEPTED : ConsentStatus.REFUSED);
        }
        DemoAccount account = new DemoAccount("", consents);
        account.setUserPid(userPid);
        account.setAccessToken(accessToken);

        AgeBand age = null;
        for (AgeBand value : AgeBand.values()) {
            if (value.apiCode.equals(ageBand)) age = value;
        }
        Governorate place = null;
        for (Governorate value : Governorate.values()) {
            if (value.apiCode.equals(governorate)) place = value;
        }
        PreferredLanguage language = null;
        for (PreferredLanguage value : PreferredLanguage.values()) {
            if (value.apiCode.equals(preferredLanguage)) language = value;
        }
        if (age != null && place != null && language != null) {
            account.setProfile(new UserProfile(age, place, language));
        }
        return account;
    }
}
