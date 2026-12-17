package com.medirvd;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;


/**
 Yassine Belhaf
 */
public class ListeMedecinsActivity extends AppCompatActivity {

    private EditText etSearchNom;
    private Spinner spinnerSpecialite;
    private Button btnClearFilters;
    private TextView tvCountMedecins;
    private RecyclerView rvMedecins;
    private LinearLayout layoutEmptyState;

    private MedecinRepository medecinRepository;
    private MedecinAdapter adapter;
    private List<Medecin> listeMedecinsActuelle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!new Accounts(this).require(this, AccueilActivity.class)) return;
        setContentView(R.layout.activity_liste_medecins);

        findViewById(R.id.backHome).setOnClickListener(v -> finish());
        initViews();
        medecinRepository = new MedecinRepository(this);

        setupRecyclerView();
        setupSpecialiteSpinner();
        setupSearchAndFilters();
    }

    private void initViews() {
        etSearchNom = findViewById(R.id.etSearchNom);
        spinnerSpecialite = findViewById(R.id.spinnerSpecialite);
        btnClearFilters = findViewById(R.id.btnClearFilters);
        tvCountMedecins = findViewById(R.id.tvCountMedecins);
        rvMedecins = findViewById(R.id.rvMedecins);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
    }

    private void setupRecyclerView() {
        rvMedecins.setLayoutManager(new LinearLayoutManager(this));
        listeMedecinsActuelle = medecinRepository.getAllMedecins();
        adapter = new MedecinAdapter(this, listeMedecinsActuelle);
        rvMedecins.setAdapter(adapter);

        mettreAJourCompteurEtVueVide(listeMedecinsActuelle.size());
    }

    private void setupSpecialiteSpinner() {
        List<String> specialites = medecinRepository.getSpecialites();
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                specialites
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSpecialite.setAdapter(spinnerAdapter);
    }

    private void setupSearchAndFilters() {
        etSearchNom.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                appliquerFiltres();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        spinnerSpecialite.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                appliquerFiltres();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnClearFilters.setOnClickListener(v -> effacerFiltres());
    }

    private void appliquerFiltres() {
        String nomRecherche = etSearchNom.getText().toString();
        String specialiteSelectionnee = (spinnerSpecialite.getSelectedItem() != null)
                ? spinnerSpecialite.getSelectedItem().toString()
                : "Toutes les spécialités";

        listeMedecinsActuelle = medecinRepository.searchMedecins(nomRecherche, specialiteSelectionnee);
        adapter.updateList(listeMedecinsActuelle);

        mettreAJourCompteurEtVueVide(listeMedecinsActuelle.size());
    }

    private void effacerFiltres() {
        etSearchNom.setText("");
        spinnerSpecialite.setSelection(0);
        appliquerFiltres();
    }

    private void mettreAJourCompteurEtVueVide(int totalResultats) {
        tvCountMedecins.setText(totalResultats == 1 ? "1 médecin" : totalResultats + " médecins");

        if (totalResultats == 0) {
            rvMedecins.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvMedecins.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }
}