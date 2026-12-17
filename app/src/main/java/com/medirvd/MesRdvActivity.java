package com.medirvd;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;


/**
 Yassine Belhaf
 */
public class MesRdvActivity extends AppCompatActivity {

    private RecyclerView rvMesRdv;
    private LinearLayout layoutEmptyRdv;
    private RendezVousAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!new Accounts(this).require(this, AccueilActivity.class)) return;
        setContentView(R.layout.activity_mes_rdv);

        SessionManager sessionManager = new SessionManager(this);


        TextView tvMesRdvPatientId = findViewById(R.id.tvMesRdvPatientId);
        if (tvMesRdvPatientId != null) {
            tvMesRdvPatientId.setText("Historique des rendez-vous de " + sessionManager.getNomComplet());
        }

        rvMesRdv = findViewById(R.id.rvMesRdv);
        layoutEmptyRdv = findViewById(R.id.layoutEmptyRdv);
        Button btnRetour = findViewById(R.id.btnRetourMesRdv);

        rvMesRdv.setLayoutManager(new LinearLayoutManager(this));



        if (btnRetour != null) {
            btnRetour.setOnClickListener(v -> finish());
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (rvMesRdv != null) chargerRendezVous(new SessionManager(this).getPatientId());
    }

    private void chargerRendezVous(int patientId) {
        List<RendezVous> liste = new RendezVousRepository(this).getByPatientId(patientId);

        if (liste.isEmpty()) {
            rvMesRdv.setVisibility(View.GONE);
            layoutEmptyRdv.setVisibility(View.VISIBLE);
        } else {
            rvMesRdv.setVisibility(View.VISIBLE);
            layoutEmptyRdv.setVisibility(View.GONE);

            if (adapter == null) {
                adapter = new RendezVousAdapter(this, liste, () -> chargerRendezVous(patientId));
                rvMesRdv.setAdapter(adapter);
            } else {
                adapter.updateList(liste);
            }
        }
    }
}