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

    private Accounts accounts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        accounts = new Accounts(this);
        Class<?> target = accounts.destination();
        if (target != LoginActivity.class) {
            startActivity(new Intent(this, target));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        initViews();
        setupListeners();
        DemoAccounts.attach(this, btnDemoAccount, etEmail, etPassword);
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

        btnSeConnecter.setEnabled(false);
        new Thread(() -> {
            Runnable connect = accounts.authenticate(email, password);
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) return;
                btnSeConnecter.setEnabled(true);
                if (connect == null) {
                    tvLoginError.setText(R.string.err_auth_failed);
                    tvLoginError.setVisibility(View.VISIBLE);
                    return;
                }
                connect.run();
                accounts.openHome(this);
            });
        }).start();
    }
}
