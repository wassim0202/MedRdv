package com.medirvd;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

/**
 * Interface 2 - Connexion (LoginActivity) - Étudiant 1.
 * Permet au patient de s'authentifier avec son e-mail et son mot de passe.
 * Gère la validation des champs, l'authentification avec mot de passe haché (SHA-256)
 * et la persistance de session dans SessionManager.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private EditText etEmail, etPassword;
    private TextView tvLoginError, tvAllerInscription;
    private Button btnSeConnecter, btnDemoAccount;

    private PatientRepository patientRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        patientRepository = PatientRepository.getInstance(this);

        // Si l'utilisateur est déjà connecté, redirection directe vers AccueilActivity
        if (sessionManager.isLoggedIn()) {
            naviguerVersAccueil(sessionManager.getPatientId());
            return;
        }

        setContentView(R.layout.activity_login);

        initViews();
        setupListeners();
    }

    private void initViews() {
        tilEmail = findViewById(R.id.tilLoginEmail);
        tilPassword = findViewById(R.id.tilLoginPassword);
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        tvLoginError = findViewById(R.id.tvLoginError);
        btnSeConnecter = findViewById(R.id.btnSeConnecter);
        btnDemoAccount = findViewById(R.id.btnDemoAccount);
        tvAllerInscription = findViewById(R.id.tvAllerInscription);
    }

    private void setupListeners() {
        btnSeConnecter.setOnClickListener(v -> tenterConnexion());

        // Bouton de démonstration pour faciliter les tests du TP
        btnDemoAccount.setOnClickListener(v -> {
            etEmail.setText("karim.tazi@email.com");
            etPassword.setText("password123");
            tilEmail.setError(null);
            tilPassword.setError(null);
            tvLoginError.setVisibility(View.GONE);
        });

        // Navigation vers l'inscription
        tvAllerInscription.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void tenterConnexion() {
        // Réinitialiser les messages d'erreur
        tilEmail.setError(null);
        tilPassword.setError(null);
        tvLoginError.setVisibility(View.GONE);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        // 1. Validation des champs non vides
        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.err_empty_fields));
            etEmail.requestFocus();
            return;
        }

        // 2. Validation du format d'email
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            etEmail.requestFocus();
            return;
        }

        // 3. Validation du mot de passe
        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.err_empty_fields));
            etPassword.requestFocus();
            return;
        }

        // 4. Authentification via le Repository
        Patient patient = patientRepository.authenticate(email, password);

        if (patient != null) {
            // Succès de la connexion : Enregistrement de la session
            sessionManager.createSession(patient);
            Toast.makeText(this, getString(R.string.login_success), Toast.LENGTH_SHORT).show();

            naviguerVersAccueil(patient.getId());
        } else {
            // Échec d'authentification : Affichage d'un message clair
            tvLoginError.setText(R.string.err_auth_failed);
            tvLoginError.setVisibility(View.VISIBLE);
        }
    }

    private void naviguerVersAccueil(int patientId) {
        Intent intent = new Intent(LoginActivity.this, AccueilActivity.class);
        intent.putExtra("patientId", patientId);
        startActivity(intent);
        finish();
    }
}
