package com.example.projet_chifaa.api;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.example.projet_chifaa.BuildConfig;
import com.example.projet_chifaa.profile.UserProfile;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Small HTTP client for the CHIFAA API used by the Android debug build. */
public final class ChifaaApi {
    public interface Callback { void complete(String value, String error); }

    /** Erreur de {@link #exportMyData} : le serveur a répondu, mais le fichier n'a pas pu être écrit. */
    public static final String FILE_ERROR = "Fichier non enregistré";
    /** Un export complet est plus long à préparer qu'une réponse ordinaire. */
    private static final int EXPORT_TIMEOUT = 30000;

    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ChifaaApi() {}

    /**
     * Met à jour le profil du compte connecté : le serveur refuse tout autre compte.
     * Le callback reçoit le userPid.
     */
    public static void saveUser(String accessToken, String userPid, UserProfile profile, Callback callback) {
        JSONObject request = new JSONObject();
        try {
            request.put("ageBand", profile.ageBand.apiCode);
            request.put("governorate", profile.governorate.apiCode);
            request.put("preferredLanguage", profile.preferredLanguage.apiCode);
            request.put("accessChannel", "App");
            // L'âge est confirmé pendant l'inscription : impossible d'arriver ici sans.
            request.put("ageConfirmed18plus", true);
        } catch (Exception exception) { throw new IllegalStateException(exception); }
        send("PUT", "/api/users/" + Uri.encode(userPid), request, accessToken, callback, "userPid");
    }

    /** Inscription : demande un code. Le serveur l'envoie par SMS à l'émulateur, jamais au numéro saisi. */
    public static void requestCode(String phone, Callback callback) {
        send("POST", "/api/auth/otp", body("phone", phone), callback, "expiresIn");
    }

    /** Vérifie le code ; le callback reçoit le jeton à joindre à la création du compte. */
    public static void verifyCode(String phone, String code, Callback callback) {
        JSONObject request = body("phone", phone);
        try { request.put("code", code); } catch (Exception exception) { throw new IllegalStateException(exception); }
        send("POST", "/api/auth/otp/verify", request, callback, "verificationToken");
    }

    /**
     * Crée le compte en une fois (users, identities, consents). Le callback reçoit la
     * réponse JSON (userPid, accessToken) ; en cas de numéro déjà inscrit, l'erreur vérifie {@link #isConflict}.
     */
    public static void register(String phone, String verificationToken, String nickname,
                                UserProfile profile,
                                String consentVersion, boolean serviceUse, boolean healthData,
                                boolean survey, Callback callback) {
        JSONObject request = new JSONObject();
        try {
            request.put("phone", phone);
            request.put("verificationToken", verificationToken);
            request.put("nickname", nickname);
            // L'âge est confirmé à la première étape : impossible d'arriver ici sans.
            request.put("ageConfirmed18plus", true);
            request.put("ageBand", profile.ageBand.apiCode);
            request.put("governorate", profile.governorate.apiCode);
            request.put("preferredLanguage", profile.preferredLanguage.apiCode);
            request.put("consentVersion", consentVersion);
            request.put("serviceUseConsent", serviceUse);
            request.put("healthDataConsent", healthData);
            request.put("surveyConsent", survey);
        } catch (Exception exception) { throw new IllegalStateException(exception); }
        send("POST", "/api/auth/register", request, callback, null);
    }

    /** Code HTTP contenu dans le message d'erreur, ou 0 si le serveur n'a pas répondu. */
    public static int statusOf(@Nullable String error) {
        if (error == null) return 0;
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\(HTTP ([0-9]{3})\\)$").matcher(error);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    /** Vrai si le serveur n'a pas répondu du tout : pas de réseau, ou serveur arrêté. */
    public static boolean isOffline(@Nullable String error) {
        return error != null && statusOf(error) == 0;
    }

    /** Vrai si le serveur a répondu 409 : ce numéro a déjà un compte. */
    public static boolean isConflict(@Nullable String error) {
        return statusOf(error) == 409;
    }

    /** Connexion : demande un code ; erreur 404, sans SMS, si le numéro n'a pas de compte. */
    public static void requestLoginCode(String phone, Callback callback) {
        send("POST", "/api/v1/auth/login/otp", body("phone", phone), callback, "expiresIn");
    }

    /** Connexion : le callback reçoit le jeton du compte existant. */
    public static void login(String phone, String code, Callback callback) {
        JSONObject request = body("phone", phone);
        try { request.put("code", code); } catch (Exception exception) { throw new IllegalStateException(exception); }
        send("POST", "/api/v1/auth/login", request, callback,
                "accessToken");
    }

    /** Compte désigné par le jeton ; le callback reçoit la réponse JSON (user, consentPurposes). */
    public static void loadAccount(String accessToken, Callback callback) {
        send("GET", "/api/v1/auth/me", null, accessToken, callback, null);
    }

    /** « Mon parcours » : réponses enregistrées, en JSON. */
    public static void loadJourney(String accessToken, Callback callback) {
        send("GET", "/api/health/journey", null, accessToken, callback, null);
    }

    public static void saveJourney(String accessToken, JSONObject journey, Callback callback) {
        send("PUT", "/api/health/journey", journey, accessToken, callback, null);
    }

    /** Nouveau bilan : date et effets secondaires. */
    public static void createCheckin(String accessToken, JSONObject checkin, Callback callback) {
        send("POST", "/api/health/checkins", checkin, accessToken, callback, null);
    }

    /** Bilans enregistrés, du plus ancien au plus récent (tableau JSON). */
    public static void loadCheckins(String accessToken, Callback callback) {
        send("GET", "/api/health/checkins", null, accessToken, callback, null);
    }

    /** Choix fertilité ; le callback reçoit la réponse JSON (interested : true, false ou null). */
    public static void loadFertility(String accessToken, Callback callback) {
        send("GET", "/api/health/fertility", null, accessToken, callback, null);
    }

    public static void saveFertility(String accessToken, @Nullable Boolean interested, Callback callback) {
        send("PUT", "/api/health/fertility",
                body("interested", interested == null ? JSONObject.NULL : interested),
                accessToken, callback, null);
    }

    /** Fiches visibles de la bibliothèque (tableau JSON) ; un filtre null est ignoré.
     * La recherche porte sur le titre et le texte. */
    public static void loadSheets(String accessToken, @Nullable String topic,
                                  @Nullable String language, @Nullable String query, Callback callback) {
        Uri.Builder path = new Uri.Builder().path("/api/library/sheets");
        if (topic != null) path.appendQueryParameter("topic", topic);
        if (language != null) path.appendQueryParameter("language", language);
        if (query != null) path.appendQueryParameter("q", query);
        send("GET", path.build().toString(), null, accessToken, callback, null);
    }

    /** Fiche complète, en JSON ; erreur 404 si elle n'est pas ou plus visible. */
    public static void loadSheet(String accessToken, String contentId, Callback callback) {
        send("GET", "/api/library/sheets/" + Uri.encode(contentId), null, accessToken, callback, null);
    }

    /** Services de l'annuaire (tableau JSON) ; un filtre null est ignoré. */
    public static void loadServices(String accessToken, @Nullable String governorate,
                                    @Nullable String serviceType, Callback callback) {
        Uri.Builder path = new Uri.Builder().path("/api/directory/services");
        if (governorate != null) path.appendQueryParameter("governorate", governorate);
        if (serviceType != null) path.appendQueryParameter("serviceType", serviceType);
        send("GET", path.build().toString(), null, accessToken, callback, null);
    }

    /** Service en JSON ; erreur 404 s'il n'est plus dans l'annuaire. */
    public static void loadService(String accessToken, String id, Callback callback) {
        send("GET", "/api/directory/services/" + Uri.encode(id), null, accessToken, callback, null);
    }

    /** Modules du jeu proposés aux utilisatrices (tableau JSON). */
    public static void loadGameModules(String accessToken, Callback callback) {
        send("GET", "/api/game/modules", null, accessToken, callback, null);
    }

    /** Demandes de l'utilisatrice sur ses données (tableau JSON). */
    public static void loadMyRequests(String accessToken, Callback callback) {
        send("GET", "/api/my-data/requests", null, accessToken, callback, null);
    }

    /** Nouvelle demande ; erreur 409 si une demande du même type est déjà ouverte. */
    public static void sendMyRequest(String accessToken, String type, Callback callback) {
        send("POST", "/api/my-data/requests", body("type", type), accessToken, callback, null);
    }

    /** Consentements de l'utilisatrice, du plus ancien au plus récent (tableau JSON). */
    public static void loadMyConsents(String accessToken, Callback callback) {
        send("GET", "/api/my-data/consents", null, accessToken, callback, null);
    }

    /** Retire un seul consentement ; erreur 409 s'il n'est plus en cours. */
    public static void withdrawMyConsent(String accessToken, String consentId, Callback callback) {
        send("POST", "/api/my-data/consents/" + Uri.encode(consentId) + "/withdraw", null, accessToken,
                callback, null);
    }

    /**
     * Écrit l'export de ses données dans le fichier choisi, octet par octet : send() perdrait les
     * fins de ligne du CSV.
     *
     * @param format « json » ou « csv »
     * @param callback erreur {@link #FILE_ERROR} si le téléphone n'a pas pu écrire le fichier
     */
    public static void exportMyData(ContentResolver resolver, String accessToken, String format,
                                    Uri target, Callback callback) {
        IO.execute(() -> {
            HttpURLConnection connection = null;
            String error = null;
            try {
                connection = (HttpURLConnection) new URL(BuildConfig.API_BASE_URL
                        + "/api/my-data/export?format=" + Uri.encode(format)).openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(EXPORT_TIMEOUT);
                connection.setRequestProperty("Authorization", "Bearer " + accessToken);
                int status = connection.getResponseCode();
                if (status != 200) {
                    throw new IllegalStateException("Erreur API (HTTP " + status + ")");
                }
                // Tout est reçu avant d'écrire : une coupure ne laisse pas un fichier à moitié rempli.
                ByteArrayOutputStream content = new ByteArrayOutputStream();
                try (InputStream input = connection.getInputStream()) {
                    copy(input, content);
                }
                if (!write(resolver, target, content)) {
                    error = FILE_ERROR;
                }
            } catch (Exception exception) {
                android.util.Log.w("ChifaaApi", "L'export a échoué", exception);
                error = exception instanceof IllegalStateException
                        ? exception.getMessage() : "API CHIFAA injoignable";
            } finally {
                if (connection != null) connection.disconnect();
            }
            String result = error;
            MAIN.post(() -> callback.complete(null, result));
        });
    }

    private static void copy(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[8192];
        int length;
        while ((length = input.read(buffer)) != -1) {
            output.write(buffer, 0, length);
        }
    }

    private static boolean write(ContentResolver resolver, Uri target, ByteArrayOutputStream content) {
        try (OutputStream output = resolver.openOutputStream(target, "wt")) {
            if (output == null) return false;
            content.writeTo(output);
            return true;
        } catch (IOException | RuntimeException exception) {
            android.util.Log.w("ChifaaApi", "Fichier d'export non écrit", exception);
            return false;
        }
    }

    /** Ouvre une conversation ; le callback reçoit la réponse JSON (sessionId, privacyNotice). */
    public static void openChat(String accessToken, Callback callback) {
        send("POST", "/api/chat/sessions", new JSONObject(), accessToken, callback, null);
    }

    /** Conversations de l'utilisatrice, de la plus récente à la plus ancienne (tableau JSON). */
    public static void loadChats(String accessToken, Callback callback) {
        send("GET", "/api/chat/sessions", null, accessToken, callback, null);
    }

    public static void loadMessages(String accessToken, String sessionId, Callback callback) {
        send("GET", messagesPath(sessionId), null, accessToken, callback, null);
    }

    /** Le callback reçoit le message enregistré et sa réponse (tableau JSON). */
    public static void sendMessage(String accessToken, String sessionId, String text, Callback callback) {
        send("POST", messagesPath(sessionId), body("text", text), accessToken, callback, null);
    }

    /** Note de 1 à 5 sur une réponse. */
    public static void rateAnswer(String accessToken, String sessionId, String messageId, int rating,
                                  Callback callback) {
        send("PUT", messagesPath(sessionId) + "/" + Uri.encode(messageId) + "/feedback",
                body("rating", rating), accessToken, callback, null);
    }

    private static String messagesPath(String sessionId) {
        return "/api/chat/sessions/" + Uri.encode(sessionId) + "/messages";
    }

    private static JSONObject body(String key, Object value) {
        JSONObject result = new JSONObject();
        try { result.put(key, value); } catch (Exception exception) { throw new IllegalStateException(exception); }
        return result;
    }

    private static void send(String method, String path, JSONObject body, Callback callback,
                             @Nullable String resultKey) {
        send(method, path, body, null, callback, resultKey);
    }

    /** Le callback reçoit le champ resultKey de la réponse, ou toute la réponse s'il est null. */
    static void send(String method, String path, @Nullable JSONObject body,
                     @Nullable String accessToken, Callback callback,
                     @Nullable String resultKey) {
        IO.execute(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(BuildConfig.API_BASE_URL + path).openConnection();
                connection.setRequestMethod(method);
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                if (accessToken != null) {
                    connection.setRequestProperty("Authorization", "Bearer " + accessToken);
                }
                if (body != null) {
                    connection.setDoOutput(true);
                    try (OutputStream output = connection.getOutputStream()) {
                        output.write(body.toString().getBytes(StandardCharsets.UTF_8));
                    }
                }
                int status = connection.getResponseCode();
                InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
                StringBuilder text = new StringBuilder();
                if (stream != null) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream,
                            StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) text.append(line);
                    }
                }
                if (status < 200 || status >= 300) {
                    throw new IllegalStateException("Erreur API (HTTP " + status + ")");
                }
                String value = resultKey == null ? text.toString()
                        : new JSONObject(text.toString()).optString(resultKey, "");
                MAIN.post(() -> callback.complete(value, null));
            } catch (Exception exception) {
                // Visible dans Logcat (filtre « ChifaaApi ») : cause exacte de l'échec.
                android.util.Log.w("ChifaaApi", method + " " + path + " a échoué", exception);
                String message = exception instanceof IllegalStateException
                        ? exception.getMessage() : "API CHIFAA injoignable. Vérifiez que le backend tourne sur le port 8081.";
                MAIN.post(() -> callback.complete(null, message));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }
}
