package com.medirvd;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;


public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Si la session est déjà active, passer directement à l'accueil
        SessionManager sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, AccueilActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        Button btnSeConnecter = findViewById(R.id.btnSeConnecter);
        if (btnSeConnecter != null) {
            btnSeConnecter.setOnClickListener(v -> {
                // Simuler la connexion d'un patient
                sessionManager.createSession(1, "Tazi", "Karim", "karim.tazi@email.com");
                Toast.makeText(this, "Connexion réussie !", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, AccueilActivity.class));
                finish();
            });
        }
    }
}