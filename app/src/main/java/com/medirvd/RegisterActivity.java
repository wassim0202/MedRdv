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
 * Interface 3 - Inscription (RegisterActivity) - Étudiant 1.
 * Permet à un nouveau patient de créer un compte.
 * Valide les champs obligatoires, l'unicité de l'e-mail, la force et concordance des mots de passe.
 * Insère le patient en base SQLite avec mot de passe haché (SHA-256) et initialise la session.
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilNom, tilPrenom, tilEmail, tilTelephone, tilPassword, tilConfirmPassword;
    private EditText etNom, etPrenom, etEmail, etTelephone, etPassword, etConfirmPassword;
    private TextView tvRegisterError, tvAllerConnexion;
    private Button btnSinscrire;

    private PatientRepository patientRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!new Accounts(this).require(this, LoginActivity.class)) return;
        setContentView(R.layout.activity_register);

        patientRepository = PatientRepository.getInstance(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        tilNom = findViewById(R.id.tilRegisterNom);
        tilPrenom = findViewById(R.id.tilRegisterPrenom);
        tilEmail = findViewById(R.id.tilRegisterEmail);
        tilTelephone = findViewById(R.id.tilRegisterTelephone);
        tilPassword = findViewById(R.id.tilRegisterPassword);
        tilConfirmPassword = findViewById(R.id.tilRegisterConfirmPassword);

        etNom = findViewById(R.id.etRegisterNom);
        etPrenom = findViewById(R.id.etRegisterPrenom);
        etEmail = findViewById(R.id.etRegisterEmail);
        etTelephone = findViewById(R.id.etRegisterTelephone);
        etPassword = findViewById(R.id.etRegisterPassword);
        etConfirmPassword = findViewById(R.id.etRegisterConfirmPassword);

        tvRegisterError = findViewById(R.id.tvRegisterError);
        btnSinscrire = findViewById(R.id.btnSinscrire);
        tvAllerConnexion = findViewById(R.id.tvAllerConnexion);
    }

    private void setupListeners() {
        btnSinscrire.setOnClickListener(v -> validerEtInscrire());

        // Retour vers la connexion
        tvAllerConnexion.setOnClickListener(v -> {
            finish(); // Retourne à LoginActivity si appelée depuis celle-ci
        });
    }

    private void validerEtInscrire() {
        // Réinitialisation des erreurs
        reinitialiserErreurs();

        String nom = etNom.getText() != null ? etNom.getText().toString().trim() : "";
        String prenom = etPrenom.getText() != null ? etPrenom.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String telephone = etTelephone.getText() != null ? etTelephone.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        // 1. Validation des champs obligatoires
        if (nom.isEmpty()) {
            tilNom.setError(getString(R.string.err_empty_fields));
            etNom.requestFocus();
            return;
        }

        if (prenom.isEmpty()) {
            tilPrenom.setError(getString(R.string.err_empty_fields));
            etPrenom.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.err_empty_fields));
            etEmail.requestFocus();
            return;
        }

        // 2. Format de l'adresse e-mail
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            etEmail.requestFocus();
            return;
        }

        if (!Telephone.valid(telephone)) {
            tilTelephone.setError(getString(R.string.err_phone));
            etTelephone.requestFocus();
            return;
        }

        // 3. Validation de la longueur du mot de passe (minimum 6 caractères)
        if (password.isEmpty() || password.length() < 6) {
            tilPassword.setError(getString(R.string.err_password_too_short));
            etPassword.requestFocus();
            return;
        }

        // 4. Égalité des deux mots de passe
        if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.err_passwords_mismatch));
            etConfirmPassword.requestFocus();
            return;
        }

        // 5. Vérifier que l'e-mail n'existe pas déjà
        if (patientRepository.checkEmailExists(email)) {
            tilEmail.setError(getString(R.string.err_email_already_used));
            tvRegisterError.setText(R.string.err_email_already_used);
            tvRegisterError.setVisibility(View.VISIBLE);
            etEmail.requestFocus();
            return;
        }

        // 6. Création et insertion du nouveau patient
        String passwordHash = PasswordUtils.hashPassword(password);
        Patient nouveauPatient = new Patient(nom, prenom, email, passwordHash, Telephone.normalize(telephone));

        long generatedId = patientRepository.insertPatient(nouveauPatient);

        if (generatedId != -1) {
            nouveauPatient.setId((int) generatedId);

            // Initialiser la session du nouveau patient
            sessionManager.createSession(nouveauPatient);

            Toast.makeText(this, getString(R.string.register_success), Toast.LENGTH_SHORT).show();

            // Navigation vers l'accueil
            Intent intent = new Intent(RegisterActivity.this, AccueilActivity.class);
            intent.putExtra("patientId", (int) generatedId);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            tvRegisterError.setText(R.string.err_registration_failed);
            tvRegisterError.setVisibility(View.VISIBLE);
        }
    }

    private void reinitialiserErreurs() {
        tilNom.setError(null);
        tilPrenom.setError(null);
        tilEmail.setError(null);
        tilTelephone.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
        tvRegisterError.setVisibility(View.GONE);
    }
}
