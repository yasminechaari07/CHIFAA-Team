package com.example.projet_chifaa.api;

import android.os.Handler;
import android.os.Looper;

import com.example.projet_chifaa.BuildConfig;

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

    public static void requestCode(String phone, Callback callback) {
        post("/api/v1/auth/otp", body("phone", phone), callback, "demoCode");
    }

    public static void login(String phone, String code, Callback callback) {
        JSONObject request = body("phone", phone);
        try { request.put("code", code); } catch (Exception exception) { throw new IllegalStateException(exception); }
        post("/api/v1/auth/login", request, callback,
                "accessToken");
    }

    private static JSONObject body(String key, String value) {
        JSONObject result = new JSONObject();
        try { result.put(key, value); } catch (Exception exception) { throw new IllegalStateException(exception); }
        return result;
    }

    private static void post(String path, JSONObject body, Callback callback, String resultKey) {
        IO.execute(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(BuildConfig.API_BASE_URL + path).openConnection();
                connection.setRequestMethod("POST");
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
                String message = exception instanceof IllegalStateException
                        ? exception.getMessage() : "API CHIFAA injoignable. Vérifiez que le backend tourne sur le port 8080.";
                MAIN.post(() -> callback.complete(null, message));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }
}
