package com.example.projet_chifaa.api;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.session.StaffAccount;
import com.example.projet_chifaa.session.StaffSession;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Demandes du back-office. Le jeton du membre connecté est ajouté à chaque demande :
 * c'est le serveur qui vérifie que son rôle y a droit.
 */
public final class StaffApi {

    private StaffApi() {
        // Classe utilitaire : pas d'instance.
    }

    /** Connexion ; le callback reçoit la réponse JSON (accessToken, staffId, role). */
    public static void login(String login, String password, ChifaaApi.Callback callback) {
        JSONObject request = new JSONObject();
        try {
            request.put("login", login);
            request.put("password", password);
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        ChifaaApi.send("POST", "/api/staff/login", request, null, callback, null);
    }

    public static void get(String path, ChifaaApi.Callback callback) {
        send("GET", path, null, callback);
    }

    public static void post(String path, @Nullable JSONObject body, ChifaaApi.Callback callback) {
        send("POST", path, body, callback);
    }

    public static void put(String path, JSONObject body, ChifaaApi.Callback callback) {
        send("PUT", path, body, callback);
    }

    private static void send(String method, String path, @Nullable JSONObject body,
                             ChifaaApi.Callback callback) {
        StaffAccount account = StaffSession.getAccount();
        ChifaaApi.send(method, "/api/staff" + path, body,
                account == null ? null : account.accessToken, callback, null);
    }

    /** Message à afficher quand une demande du back-office échoue. */
    @StringRes
    public static int messageOf(@Nullable String error) {
        switch (ChifaaApi.statusOf(error)) {
            case 400: return R.string.staff_error_invalid;
            case 401: return R.string.error_session_expired;
            case 403: return R.string.staff_error_forbidden;
            case 404: return R.string.staff_error_not_found;
            case 409: return R.string.staff_error_conflict;
            default: return R.string.error_api_unreachable;
        }
    }
}
