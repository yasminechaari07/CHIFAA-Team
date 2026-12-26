package com.example.projet_chifaa.api;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;

/** Message à afficher quand une demande au serveur échoue. */
public final class ApiErrors {

    private ApiErrors() {
        // Classe utilitaire : pas d'instance.
    }

    @StringRes
    public static int messageOf(String error) {
        switch (ChifaaApi.statusOf(error)) {
            case 401: return R.string.error_session_expired;
            case 403: return R.string.error_health_consent;
            default: return R.string.error_api_unreachable;
        }
    }
}
