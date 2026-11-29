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
        SessionManager sessionManager = new SessionManager(this);
        PatientRepository patientRepository = PatientRepository.getInstance(this);

        Intent destinationIntent;

        if (sessionManager.isLoggedIn()) {
            int patientId = sessionManager.getPatientId();
            Patient patient = patientRepository.getById(patientId);

            if (patient != null) {
                // Session valide et patient existant en base -> AccueilActivity
                destinationIntent = new Intent(SplashActivity.this, AccueilActivity.class);
                destinationIntent.putExtra("patientId", patientId);
            } else {
                // Incohérence ou compte supprimé -> Réinitialiser session et aller vers LoginActivity
                sessionManager.logout();
                destinationIntent = new Intent(SplashActivity.this, LoginActivity.class);
            }
        } else {
            // Aucune session active -> LoginActivity
            destinationIntent = new Intent(SplashActivity.this, LoginActivity.class);
        }

        startActivity(destinationIntent);
        finish(); // Empêche le retour en arrière vers le splash screen
    }
}
