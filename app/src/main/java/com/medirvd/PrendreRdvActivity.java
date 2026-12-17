package com.medirvd;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;
import static com.medirvd.RendezVousRepository.format;

public class PrendreRdvActivity extends AppCompatActivity {
    private int patient, id;
    private Medecin doctor;
    private RendezVousRepository repo;
    private long day;
    private List<Long> slots;
    private Spinner times;
    private Button date, save;
    private EditText reason;

    static void open(Context context, int patient, int doctor, int id) {
        context.startActivity(new Intent(context, PrendreRdvActivity.class)
                .putExtra("mode", id == 0 ? "create" : "edit")
                .putExtra("patientId", patient).putExtra("medecinId", doctor).putExtra("rendezVousId", id));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        repo = new RendezVousRepository(this);
        id = getIntent().getIntExtra("rendezVousId", 0);
        String mode = getIntent().getStringExtra("mode");
        if (!(id == 0 ? "create" : "edit").equals(mode)) {
            finish();
            return;
        }
        patient = getIntent().getIntExtra("patientId", -1);
        int doctorId = getIntent().getIntExtra("medecinId", -1);
        RendezVous old = id == 0 ? null : repo.getById(id);
        doctor = new MedecinRepository(this).getMedecinById(doctorId);
        if (!repo.canManage(patient) || doctor == null || (id != 0 && (old == null ||
                !old.editable() || old.getPatientId() != patient || old.getMedecinId() != doctorId))) {
            Toast.makeText(this, "Ce rendez-vous ne peut plus être modifié.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        setContentView(R.layout.activity_prendre_rdv);
        date = findViewById(R.id.bookingDate);
        times = findViewById(R.id.bookingSlot);
        reason = findViewById(R.id.bookingReason);
        save = findViewById(R.id.bookingConfirm);
        ((TextView)findViewById(R.id.bookingTitle)).setText(old == null ? "Nouveau rendez-vous" : "Modifier le rendez-vous n° " + id);
        ((TextView)findViewById(R.id.bookingDoctor)).setText(doctor.getNom());
        Patient p = PatientRepository.getInstance(this).getById(patient);
        if (p == null) { finish(); return; }
        ((TextView)findViewById(R.id.bookingInfo)).setText(doctor.getSpecialite() + " · " +
                String.format(Locale.FRANCE, "%.0f DH", doctor.getTarif()) + "\n" + doctor.getJoursDisponibles() +
                " · " + doctor.getHeureDebut() + " – " + doctor.getHeureFin() + "\nPatient · " + p.getPrenom() + " " + p.getNom());
        save.setText(old == null ? "Confirmer la réservation" : "Enregistrer les modifications");
        if (old != null) reason.setText(old.getMotif());
        if (state != null) {
            day = state.getLong("day");
        } else if (old != null) {
            day = old.getDebut();
        } else {
            Calendar first = Calendar.getInstance();
            for (int i = 0; i < 30; i++, first.add(Calendar.DATE, 1)) {
                if (!repo.slots(patient, doctor, first.getTimeInMillis(), 0).isEmpty()) break;
            }
            day = first.getTimeInMillis();
        }
        refresh(state == null ? day : state.getLong("slot"));
        date.setOnClickListener(v -> calendar());
        save.setOnClickListener(v -> submit());
        findViewById(R.id.bookingBack).setOnClickListener(v -> finish());
    }

    private void calendar() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(day);
        DatePickerDialog picker = new DatePickerDialog(this, (view, year, month, d) -> {
            c.set(year, month, d, 12, 0, 0);
            day = c.getTimeInMillis();
            refresh(-1);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        picker.getDatePicker().setMinDate(System.currentTimeMillis());
        picker.show();
    }

    private void refresh(long selected) {
        date.setText(format(day, "EEEE d MMMM yyyy"));
        slots = repo.slots(patient, doctor, day, id);
        List<String> labels = new ArrayList<>();
        for (long start : slots) labels.add(format(start,"HH:mm") + " – " + format(start + 1800000L,"HH:mm"));
        times.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
        times.setVisibility(slots.isEmpty() ? View.GONE : View.VISIBLE);
        findViewById(R.id.bookingEmpty).setVisibility(slots.isEmpty() ? View.VISIBLE : View.GONE);
        save.setEnabled(!slots.isEmpty());
        if (!slots.isEmpty()) times.setSelection(Math.max(0, slots.indexOf(selected)));
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putLong("day", day);
        if (times != null && times.getSelectedItemPosition() >= 0)
            state.putLong("slot", slots.get(times.getSelectedItemPosition()));
    }

    private void submit() {
        int index = times.getSelectedItemPosition();
        if (index < 0 || index >= slots.size()) return;
        save.setEnabled(false);
        long start = slots.get(index);
        String motif = reason.getText().toString();
        int saved = id == 0 ? repo.insertRendezVous(patient, doctor.getId(), start, motif)
                : repo.updateRendezVous(id, patient, doctor.getId(), start, motif);
        if (saved <= 0) {
            Toast.makeText(this, "Réservation impossible. Vérifiez le créneau et le statut.", Toast.LENGTH_LONG).show();
            refresh(-1);
            return;
        }
        if (id == 0) {
            startActivity(new Intent(this, ConfirmationRdvActivity.class).putExtra("rendezVousId", saved));
        } else {
            Toast.makeText(this, "Rendez-vous modifié.", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
