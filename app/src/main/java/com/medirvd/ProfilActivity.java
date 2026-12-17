package com.medirvd;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;


/**
 Yassine Belhaf
 */
public class ProfilActivity extends AppCompatActivity {

    private TextView tvProfilNomComplet, tvProfilCin, tvProfilEmailVal, tvProfilTelVal, tvProfilAdresseVal, tvProfilNaissanceSangVal;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!new Accounts(this).require(this, AccueilActivity.class)) return;
        setContentView(R.layout.activity_profil);

        sessionManager = new SessionManager(this);

        initViews();
        afficherInformationsProfil();

        Button btnModifierProfil = findViewById(R.id.btnModifierProfil);
        Button btnChangerMdp = findViewById(R.id.btnChangerMdp);
        Button btnRetour = findViewById(R.id.btnRetourProfil);

        // Action 1 : Modifier les informations du profil via un Dialog (sans changer d'interface)
        btnModifierProfil.setOnClickListener(v -> afficherDialogModificationProfil());

        // Action 2 : Changer le mot de passe via un Dialog (sans changer d'interface)
        btnChangerMdp.setOnClickListener(v -> afficherDialogChangerMotDePasse());

        if (btnRetour != null) {
            btnRetour.setOnClickListener(v -> finish());
        }
    }

    private void initViews() {
        tvProfilNomComplet = findViewById(R.id.tvProfilNomComplet);
        tvProfilCin = findViewById(R.id.tvProfilCin);
        tvProfilEmailVal = findViewById(R.id.tvProfilEmailVal);
        tvProfilTelVal = findViewById(R.id.tvProfilTelVal);
        tvProfilAdresseVal = findViewById(R.id.tvProfilAdresseVal);
        tvProfilNaissanceSangVal = findViewById(R.id.tvProfilNaissanceSangVal);
    }

    private void afficherInformationsProfil() {
        tvProfilNomComplet.setText(sessionManager.getNomComplet());
        tvProfilCin.setText(sessionManager.getCin().isEmpty() ? "Compte patient" : "CIN · " + sessionManager.getCin());
        tvProfilEmailVal.setText(sessionManager.getEmail());
        tvProfilTelVal.setText(sessionManager.getTelephone());
        tvProfilAdresseVal.setText(sessionManager.getAdresse().isEmpty() ? "Adresse non renseignée" : sessionManager.getAdresse());
        String birth = sessionManager.getDateNaissance();
        String group = sessionManager.getGroupeSanguin();
        tvProfilNaissanceSangVal.setText((birth.isEmpty() ? "Naissance non renseignée" : birth) +
                (group.isEmpty() ? "" : " · Groupe " + group));
    }

    /**
     * Ouvre un dialogue pour modifier les informations directement sur cet écran.
     */
    private void afficherDialogModificationProfil() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifier mes informations");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profil, null);
        builder.setView(dialogView);

        EditText etNom = dialogView.findViewById(R.id.etEditNom);
        EditText etPrenom = dialogView.findViewById(R.id.etEditPrenom);
        EditText etEmail = dialogView.findViewById(R.id.etEditEmail);
        EditText etTel = dialogView.findViewById(R.id.etEditTel);
        EditText etAdresse = dialogView.findViewById(R.id.etEditAdresse);

        etNom.setText(sessionManager.getNom());
        etPrenom.setText(sessionManager.getPrenom());
        etEmail.setText(sessionManager.getEmail());
        etTel.setText(sessionManager.getTelephone());
        etAdresse.setText(sessionManager.getAdresse());

        AlertDialog edit = builder.setPositiveButton("Enregistrer", null)
                .setNegativeButton("Annuler", null).create();
        edit.show();
        edit.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nouveauNom = etNom.getText().toString().trim();
            String nouveauPrenom = etPrenom.getText().toString().trim();
            String nouvelEmail = etEmail.getText().toString().trim();
            String nouveauTel = etTel.getText().toString().trim();
            String nouvelleAdresse = etAdresse.getText().toString().trim();

            if (!Telephone.valid(nouveauTel)) {
                etTel.setError(getString(R.string.err_phone));
                etTel.requestFocus();
                return;
            }
            if (!nouveauNom.isEmpty() && !nouveauPrenom.isEmpty()) {
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(nouvelEmail).matches() ||
                        (!nouvelEmail.equalsIgnoreCase(sessionManager.getEmail()) &&
                        PatientRepository.getInstance(this).checkEmailExists(nouvelEmail))) {
                    Toast.makeText(this, "Adresse e-mail invalide ou déjà utilisée.", Toast.LENGTH_LONG).show();
                    return;
                }
                Patient patient = PatientRepository.getInstance(this).getById(sessionManager.getPatientId());
                if (patient != null) {
                    patient.setNom(nouveauNom);
                    patient.setPrenom(nouveauPrenom);
                    patient.setEmail(nouvelEmail);
                    patient.setTelephone(Telephone.normalize(nouveauTel));
                    patient.setAdresse(nouvelleAdresse);
                    if (!PatientRepository.getInstance(this).updatePatient(patient)) return;
                    sessionManager.createSession(patient);
                }
                edit.dismiss();
                afficherInformationsProfil();
                Toast.makeText(this, "Informations mises à jour avec succès !", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Le nom et prénom ne peuvent être vides.", Toast.LENGTH_SHORT).show();
            }
        });


    }

    /**
     * Ouvre un dialogue pour changer le mot de passe.
     */
    private void afficherDialogChangerMotDePasse() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Changer le mot de passe");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null);
        builder.setView(dialogView);

        EditText etOldPassword = dialogView.findViewById(R.id.etOldPassword);
        EditText etNewPassword = dialogView.findViewById(R.id.etNewPassword);
        EditText etConfirmPassword = dialogView.findViewById(R.id.etConfirmPassword);

        builder.setPositiveButton("Valider", (dialog, which) -> {
            String oldPass = etOldPassword.getText().toString();
            String newPass = etNewPassword.getText().toString();
            String confirmPass = etConfirmPassword.getText().toString();

            Patient patient = PatientRepository.getInstance(this).getById(sessionManager.getPatientId());
            if (patient == null) {
                Toast.makeText(this, "Patient introuvable.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!PasswordUtils.verifyPassword(oldPass, patient.getPasswordHash())) {
                Toast.makeText(this, "Mot de passe actuel incorrect.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newPass.length() < 6) {
                Toast.makeText(this, "Le nouveau mot de passe doit faire au moins 6 caractères.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPass.equals(confirmPass)) {
                Toast.makeText(this, "Les nouveaux mots de passe ne correspondent pas.", Toast.LENGTH_SHORT).show();
                return;
            }

            patient.setPasswordHash(PasswordUtils.hashPassword(newPass));
            PatientRepository.getInstance(this).updatePatient(patient);
            Toast.makeText(this, "Mot de passe modifié avec succès !", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}