package com.medirvd;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

/**
 Yassine Belhaf
 */
public class AccueilActivity extends AppCompatActivity {

    private TextView tvBienvenue, tvStatsSummary;
    private CardView cardProchainRdv;
    private CardView cardAucunRdv;
    private TextView tvRdvNomMedecin, tvRdvSpecialite, tvRdvDate, tvRdvHeure, tvRdvStatut;
    private Button btnCardTrouverMedecin, btnDeconnexion;
    private CardView btnTrouverMedecin, btnMesRdv, btnMonProfil;
    private ImageView btnMenuQuick;

    private SessionManager sessionManager;
    private RendezVousRepository rendezVousRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);

        initViews();
        sessionManager = new SessionManager(this);
        rendezVousRepository = RendezVousRepository.getInstance();

        setupClickListeners();
        chargerDonneesAccueil();
    }

    private void initViews() {
        tvBienvenue = findViewById(R.id.tvBienvenue);
        tvStatsSummary = findViewById(R.id.tvStatsSummary);
        cardProchainRdv = findViewById(R.id.cardProchainRdv);
        cardAucunRdv = findViewById(R.id.cardAucunRdv);
        tvRdvNomMedecin = findViewById(R.id.tvRdvNomMedecin);
        tvRdvSpecialite = findViewById(R.id.tvRdvSpecialite);
        tvRdvDate = findViewById(R.id.tvRdvDate);
        tvRdvHeure = findViewById(R.id.tvRdvHeure);
        tvRdvStatut = findViewById(R.id.tvRdvStatut);

        btnCardTrouverMedecin = findViewById(R.id.btnCardTrouverMedecin);
        btnTrouverMedecin = findViewById(R.id.btnTrouverMedecin);
        btnMesRdv = findViewById(R.id.btnMesRdv);
        btnMonProfil = findViewById(R.id.btnMonProfil);
        btnDeconnexion = findViewById(R.id.btnDeconnexion);
        btnMenuQuick = findViewById(R.id.btnMenuQuick);
    }

    private void setupClickListeners() {
        View.OnClickListener observerTrouverMedecin = v -> ouvrirListeMedecins();
        btnTrouverMedecin.setOnClickListener(observerTrouverMedecin);
        btnCardTrouverMedecin.setOnClickListener(observerTrouverMedecin);

        btnMesRdv.setOnClickListener(v -> {
            Intent intent = new Intent(AccueilActivity.this, MesRdvActivity.class);
            intent.putExtra("patientId", sessionManager.getPatientId());
            startActivity(intent);
        });

        btnMonProfil.setOnClickListener(v -> {
            Intent intent = new Intent(AccueilActivity.this, ProfilActivity.class);
            intent.putExtra("patientId", sessionManager.getPatientId());
            startActivity(intent);
        });

        btnDeconnexion.setOnClickListener(v -> meDeconnecter());
        btnMenuQuick.setOnClickListener(v -> afficherDialogAPropos());
    }

    private void chargerDonneesAccueil() {
        String prenomPatient = sessionManager.getPrenom();
        tvBienvenue.setText(getString(R.string.welcome_patient, prenomPatient));

        int nbMedecins = MedecinRepository.getInstance().getAllMedecins().size();
        tvStatsSummary.setText(nbMedecins + " médecins disponibles aujourd'hui");

        int patientId = sessionManager.getPatientId();
        RendezVous prochainRdv = rendezVousRepository.getProchainRendezVous(patientId);

        if (prochainRdv != null) {
            cardProchainRdv.setVisibility(View.VISIBLE);
            cardAucunRdv.setVisibility(View.GONE);

            tvRdvNomMedecin.setText(prochainRdv.getNomMedecin());
            tvRdvSpecialite.setText(prochainRdv.getSpecialiteMedecin());
            tvRdvDate.setText(prochainRdv.getDate());
            tvRdvHeure.setText(prochainRdv.getHeure());
            tvRdvStatut.setText(prochainRdv.getStatut());
        } else {
            cardProchainRdv.setVisibility(View.GONE);
            cardAucunRdv.setVisibility(View.VISIBLE);
        }
    }

    private void ouvrirListeMedecins() {
        Intent intent = new Intent(AccueilActivity.this, ListeMedecinsActivity.class);
        startActivity(intent);
    }

    private void afficherDialogAPropos() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_message)
                .setIcon(R.drawable.ic_info)
                .setPositiveButton(R.string.btn_ok, (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void meDeconnecter() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setIcon(R.drawable.ic_logout)
                .setPositiveButton(R.string.btn_yes, (dialog, which) -> {
                    sessionManager.logout();
                    Toast.makeText(this, "Déconnexion réussie.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(AccueilActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.btn_cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerDonneesAccueil();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_accueil, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_about) {
            afficherDialogAPropos();
            return true;
        } else if (id == R.id.action_logout) {
            meDeconnecter();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}