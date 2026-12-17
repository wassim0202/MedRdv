package com.medirvd;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import static com.medirvd.RendezVousRepository.format;

public class ConfirmationRdvActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        int id = getIntent().getIntExtra("rendezVousId", -1);
        RendezVous row = new RendezVousRepository(this).getById(id);
        if (row == null) {
            Toast.makeText(this, "Rendez-vous introuvable.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        Medecin doctor = new MedecinRepository(this).getMedecinById(row.getMedecinId());
        Patient patient = PatientRepository.getInstance(this).getById(row.getPatientId());
        boolean secretary = new Accounts(this).currentStaff() != null;
        boolean details = getIntent().getBooleanExtra("details", false);
        String status = "ANNULE".equals(row.getStatut()) ? "Annulé" : row.editable() ? "Confirmé" : "Terminé";
        setContentView(R.layout.activity_confirmation_rdv);
        ((TextView)findViewById(R.id.bookingTitle)).setText(details || !row.editable() ?
                "Détails du rendez-vous" : "Réservation confirmée");
        ((TextView)findViewById(R.id.bookingDoctor)).setText(doctor.getNom());
        ((TextView)findViewById(R.id.bookingInfo)).setText(doctor.getSpecialite() + "\nN° " + id + " · " + status);
        TextView summary = findViewById(R.id.bookingSummary);
        String created = row.getCreatedAt() == 0 ? "Inconnue" : format(row.getCreatedAt(), "dd/MM/yyyy 'à' HH:mm");
        summary.setText(format(row.getDebut(), "EEEE d MMMM yyyy 'à' HH:mm") + "\n\n" +
                doctor.getCabinet() + "\n" + doctor.getAdresse() + "\n\nPatient · " +
                patient.getPrenom() + " " + patient.getNom() + "\n\nMotif · " +
                (row.getMotif().isEmpty() ? "Non renseigné" : row.getMotif()) + "\n\nDate de création · " + created);
        Button primary = findViewById(R.id.bookingConfirm);
        Button back = findViewById(R.id.bookingBack);
        primary.setText(secretary ? "Voir le planning" : "Voir mes rendez-vous");
        primary.setOnClickListener(v -> {
            if (secretary) { finish(); return; }
            startActivity(new Intent(this, MesRdvActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
            finish();
        });
        if (secretary) back.setVisibility(View.GONE);
        else {
            back.setText("Retour à l’accueil");
            back.setOnClickListener(v -> {
                startActivity(new Intent(this, AccueilActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
            });
        }
    }
}
