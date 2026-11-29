package com.medirvd;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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
        setContentView(R.layout.activity_detail_medecin);

        sessionManager = new SessionManager(this);

        int medecinId = getIntent().getIntExtra("medecinId", 1);
        medecin = MedecinRepository.getInstance().getMedecinById(medecinId);

        initViews();
        afficherInformationsMedecin();

        Button btnPrendreRdv = findViewById(R.id.btnPrendreRdv);
        Button btnAppelerCabinet = findViewById(R.id.btnAppelerCabinet);
        Button btnRetour = findViewById(R.id.btnRetourDetail);

        // Action 1 : Prendre un rendez-vous (Affiche une boîte de dialogue de confirmation)
        btnPrendreRdv.setOnClickListener(v -> afficherDialogPrendreRdv());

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

    /**
     * Dialogue de confirmation pour prendre un rendez-vous.
     */
    private void afficherDialogPrendreRdv() {
        if (medecin == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmer le Rendez-vous");
        builder.setMessage("Souhaitez-vous confirmer un rendez-vous avec le " + medecin.getNom() +
                " (" + medecin.getSpecialite() + ") ?\n\nDate proposée : Mercredi 30 Avril 2025 à 10:00\nTarif : " + medecin.getTarif() + " DH");
        builder.setIcon(R.drawable.ic_calendar);

        builder.setPositiveButton("Confirmer le RDV", (dialog, which) -> {
            RendezVousRepository.getInstance().ajouterRendezVous(
                    sessionManager.getPatientId(),
                    medecin.getId(),
                    medecin.getNom(),
                    medecin.getSpecialite(),
                    "Mercredi 30 Avril 2025",
                    "10:00"
            );
            Toast.makeText(this, "Rendez-vous confirmé avec succès !", Toast.LENGTH_LONG).show();
        });

        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss());
        builder.show();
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