package com.medirvd;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;

/**
 Yassine Belhaf
 */
public class DetailMedecinActivity extends AppCompatActivity {

    private TextView tvNom, tvSpecialite, tvRatingExperience, tvCabinetAdresse, tvTel, tvTarif, tvHoraires, tvBio;
    private Medecin medecin;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!new Accounts(this).require(this, AccueilActivity.class)) return;
        setContentView(R.layout.activity_detail_medecin);

        sessionManager = new SessionManager(this);

        int medecinId = getIntent().getIntExtra("medecinId", 1);
        medecin = new MedecinRepository(this).getMedecinById(medecinId);

        initViews();
        afficherInformationsMedecin();

        Button btnPrendreRdv = findViewById(R.id.btnPrendreRdv);
        Button btnAppelerCabinet = findViewById(R.id.btnAppelerCabinet);
        Button btnRetour = findViewById(R.id.btnRetourDetail);

        // Action 1 : Prendre un rendez-vous
        btnPrendreRdv.setOnClickListener(v -> ouvrirReservation());

        // Action 2 : Appeler le cabinet du médecin
        btnAppelerCabinet.setOnClickListener(v -> appelerCabinet());

        if (btnRetour != null) {
            btnRetour.setOnClickListener(v -> finish());
        }
    }

    private void initViews() {
        tvNom = findViewById(R.id.tvNomMedecinDetail);
        tvSpecialite = findViewById(R.id.tvSpecialiteDetail);
        tvRatingExperience = findViewById(R.id.tvRatingExperience);
        tvCabinetAdresse = findViewById(R.id.tvCabinetAdresseDetail);
        tvTel = findViewById(R.id.tvTelDetail);
        tvTarif = findViewById(R.id.tvTarifDetailVal);
        tvHoraires = findViewById(R.id.tvHorairesDetail);
        tvBio = findViewById(R.id.tvBioDetail);
    }

    private void afficherInformationsMedecin() {
        if (medecin != null) {
            tvNom.setText(medecin.getNom());
            tvSpecialite.setText(medecin.getSpecialite());
            tvRatingExperience.setText(medecin.getNoteRating() + " • " + medecin.getExperience());
            tvCabinetAdresse.setText(medecin.getCabinet() + "\n" + medecin.getAdresse());
            tvTel.setText(medecin.getTelephone());
            tvTarif.setText("Tarif consultation : " + String.format("%.0f", medecin.getTarif()) + " DH");
            tvHoraires.setText(medecin.getJoursDisponibles() + " (" + medecin.getHeureDebut() + " - " + medecin.getHeureFin() + ")");
            tvBio.setText(medecin.getBio());
        }
    }

    private void ouvrirReservation() {
        if (medecin != null) PrendreRdvActivity.open(this, sessionManager.getPatientId(), medecin.getId(), 0);
    }

    private void appelerCabinet() {
        if (medecin != null && medecin.getTelephone() != null) {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + medecin.getTelephone()));
            startActivity(intent);
        } else {
            Toast.makeText(this, "Numéro non disponible", Toast.LENGTH_SHORT).show();
        }
    }
}