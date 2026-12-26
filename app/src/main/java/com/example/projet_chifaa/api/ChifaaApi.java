package com.example.projet_chifaa.api;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.example.projet_chifaa.BuildConfig;
import com.example.projet_chifaa.profile.UserProfile;

import org.json.JSONObject;

import java.io.BufferedReader;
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

    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ChifaaApi() {}

    /**
     * Enregistre l'utilisatrice dans la base : création (POST) si userPid est null,
     * sinon mise à jour (PUT). Le callback reçoit le userPid attribué par le serveur.
     */
    public static void saveUser(@Nullable String userPid, UserProfile profile, Callback callback) {
        JSONObject request = new JSONObject();
        try {
            request.put("ageBand", profile.ageBand.apiCode);
            request.put("governorate", profile.governorate.apiCode);
            request.put("preferredLanguage", profile.preferredLanguage.apiCode);
            request.put("accessChannel", "App");
            // L'âge est confirmé pendant l'inscription : impossible d'arriver ici sans.
            request.put("ageConfirmed18plus", true);
        } catch (Exception exception) { throw new IllegalStateException(exception); }
        if (userPid == null) {
            send("POST", "/api/users", request, callback, "userPid");
        } else {
            send("PUT", "/api/users/" + userPid, request, callback, "userPid");
        }
    }

    /** Demande un code : le serveur l'envoie par SMS à l'émulateur, jamais au numéro saisi. */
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
     * Crée le compte en une fois (users, identities, consents). Le callback reçoit le
     * userPid ; en cas de numéro déjà inscrit, l'erreur vérifie {@link #isConflict}.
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
        send("POST", "/api/auth/register", request, callback, "userPid");
    }

    /** Code HTTP contenu dans le message d'erreur, ou 0 si le serveur n'a pas répondu. */
    public static int statusOf(@Nullable String error) {
        if (error == null) return 0;
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\(HTTP ([0-9]{3})\\)$").matcher(error);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    /** Vrai si le serveur a répondu 409 : ce numéro a déjà un compte. */
    public static boolean isConflict(@Nullable String error) {
        return statusOf(error) == 409;
    }

    public static void login(String phone, String code, Callback callback) {
        JSONObject request = body("phone", phone);
        try { request.put("code", code); } catch (Exception exception) { throw new IllegalStateException(exception); }
        send("POST", "/api/v1/auth/login", request, callback,
                "accessToken");
    }

    private static JSONObject body(String key, String value) {
        JSONObject result = new JSONObject();
        try { result.put(key, value); } catch (Exception exception) { throw new IllegalStateException(exception); }
        return result;
    }

    private static void send(String method, String path, JSONObject body, Callback callback,
                             String resultKey) {
        IO.execute(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(BuildConfig.API_BASE_URL + path).openConnection();
                connection.setRequestMethod(method);
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                connection.setDoOutput(true);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(body.toString().getBytes(StandardCharsets.UTF_8));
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
                JSONObject response = new JSONObject(text.toString());
                String value = response.optString(resultKey, "");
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
