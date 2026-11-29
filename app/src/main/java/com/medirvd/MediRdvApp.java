package com.medirvd;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * Classe Application principale pour MediRDV.
 * Désactive le mode sombre forcé afin d'éviter les problèmes de contraste
 * (champs de saisie blancs sur fond blanc sous One UI / MIUI / Android 12+).
 */
public class MediRdvApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
    }
}
