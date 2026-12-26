package com.example.projet_chifaa.api;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.content.ContextCompat;

import com.example.projet_chifaa.BuildConfig;

/**
 * Accès au backend local pendant le développement.
 *
 * <p>Depuis Android 17, joindre une adresse du réseau local (10.0.2.2 = le PC vu depuis
 * l'émulateur) demande la permission ACCESS_LOCAL_NETWORK, accordée par l'utilisatrice.
 * Sans elle, les connexions expirent en silence. Seule la version debug la déclare.</p>
 */
public final class LocalNetworkAccess {

    public static final String PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final int ANDROID_17 = 37;

    private LocalNetworkAccess() {
        // Classe utilitaire : pas d'instance.
    }

    /** Vrai s'il faut encore demander la permission avant d'appeler l'API. */
    public static boolean mustAsk(Context context) {
        return BuildConfig.DEBUG
                && Build.VERSION.SDK_INT >= ANDROID_17
                && ContextCompat.checkSelfPermission(context, PERMISSION)
                != PackageManager.PERMISSION_GRANTED;
    }
}
