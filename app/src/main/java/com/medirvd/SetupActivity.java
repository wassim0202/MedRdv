package com.medirvd;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.*;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public class SetupActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Accounts accounts = new Accounts(this);
        if (!accounts.require(this, SetupActivity.class)) return;
        setContentView(R.layout.activity_setup);
        Spinner doctor = findViewById(R.id.doctor);
        List<Medecin> doctors = new MedecinRepository(this).getAllMedecins();
        List<String> names = new ArrayList<>();
        for (Medecin m : doctors) names.add(m.getNom());
        doctor.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
        EditText de = findViewById(R.id.doctorEmail), dp = findViewById(R.id.doctorPassword);
        EditText se = findViewById(R.id.secretaryEmail), sp = findViewById(R.id.secretaryPassword);
        doctor.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(AdapterView<?> parent) {}
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (state == null || de.getText().length() == 0 || doctor.getTag() != null)
                    de.setText(doctors.get(pos).getEmail());
                doctor.setTag(pos);
            }
        });
        Button save = findViewById(R.id.createStaff);
        save.setOnClickListener(v -> {
            String email = de.getText().toString().trim(), other = se.getText().toString().trim();
            String pass = dp.getText().toString(), second = sp.getText().toString();
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches() ||
                    !Patterns.EMAIL_ADDRESS.matcher(other).matches() || email.equalsIgnoreCase(other)) {
                Toast.makeText(this, "Indiquez deux adresses e-mail valides et distinctes.", Toast.LENGTH_LONG).show();
                return;
            }
            if (pass.length() < 8 || second.length() < 8 || pass.equals(second)) {
                Toast.makeText(this, "Choisissez deux mots de passe différents de 8 caractères minimum.", Toast.LENGTH_LONG).show();
                return;
            }
            int id = doctors.get(doctor.getSelectedItemPosition()).getId();
            save.setEnabled(false);
            save.setText("Création en cours…");
            new Thread(() -> {
                boolean ok = accounts.setup(id, email, pass, other, second);
                runOnUiThread(() -> {
                    if (isDestroyed() || isFinishing()) return;
                    if (ok || accounts.destination() != SetupActivity.class) {
                        new SessionManager(this).logout();
                        accounts.openHome(this);
                    } else {
                        save.setEnabled(true);
                        save.setText("Créer les deux comptes");
                        Toast.makeText(this, "Adresse déjà utilisée par un patient.", Toast.LENGTH_LONG).show();
                    }
                });
            }).start();
        });
    }
}
