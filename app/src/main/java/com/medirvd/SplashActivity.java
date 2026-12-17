package com.medirvd;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Interface 1 - Écran de démarrage (SplashActivity) - Étudiant 1.
 * Point d'entrée principal de l'application MediRDV.
 * Vérifie l'état de la session et redirige vers AccueilActivity ou LoginActivity.
 */
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION_MS = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Délai court de démarrage (1.5 seconde)
        new Handler(Looper.getMainLooper()).postDelayed(this::verifierSessionEtRediriger, SPLASH_DURATION_MS);
    }

    /**
     * Contrôle la session et la persistance en base locale.
     */
    private void verifierSessionEtRediriger() {
        Accounts accounts = new Accounts(this);
        startActivity(new Intent(this, accounts.destination()));
        finish();
    }
}
