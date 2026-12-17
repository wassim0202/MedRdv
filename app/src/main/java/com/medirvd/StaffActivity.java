package com.medirvd;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.*;

public class StaffActivity extends AppCompatActivity {
    private Accounts accounts;
    private SQLiteDatabase db;
    private LinearLayout page;
    private boolean history;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        accounts = new Accounts(this);
        db = DatabaseHelper.getInstance(this).getWritableDatabase();
        history = state != null && state.getBoolean("history");
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(getColor(R.color.background_light));
        page = column();
        scroll.addView(page);
        setContentView(scroll);
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean("history", history);
        super.onSaveInstanceState(state);
    }

    @Override protected void onResume() {
        super.onResume();
        render();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private LinearLayout column() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(12), dp(16), dp(12));
        return box;
    }

    private void label(LinearLayout box, String value, int size, boolean heading) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(getColor(heading ? R.color.blue_dark : R.color.text_primary));
        if (box.getBackground() != null) text.setTextColor(getColor(R.color.white));
        if (heading) text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setPadding(0, dp(4), 0, dp(4));
        if (box == page) text.setPadding(0, dp(16), 0, dp(2));
        box.addView(text);
    }

    private void action(LinearLayout box, String title, View.OnClickListener click) {
        Button button = new com.google.android.material.button.MaterialButton(this);
        button.setText(title);
        button.setAllCaps(false);
        button.setOnClickListener(click);
        if (title.startsWith("Voir") || title.startsWith("Annuler")) {
            boolean cancel = title.startsWith("Annuler");
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    cancel ? 0xFFFFEBEE : getColor(R.color.blue_chip)));
            button.setTextColor(getColor(cancel ? R.color.red_cancel : R.color.blue_accent));
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(6);
        button.setLayoutParams(params);
        box.addView(button);
    }

    private void render() {
        Accounts.Staff staff = accounts.currentStaff();
        if (staff == null) {
            accounts.openHome(this);
            return;
        }
        boolean doctor = staff.isDoctor();
        setTitle(doctor ? "Espace médecin" : "Espace secrétaire");
        page.removeAllViews();
        LinearLayout banner = column();
        banner.setBackgroundResource(R.drawable.bg_banner);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(-1, -2);
        headerParams.setMargins(0, dp(6), 0, dp(14));
        page.addView(banner, headerParams);
        TextView role = new TextView(this);
        role.setText(getTitle());
        role.setTextSize(16);
        role.setTypeface(Typeface.DEFAULT_BOLD);
        role.setTextColor(0xFFAAFAE9);
        role.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.graphics.drawable.Drawable logo = getDrawable(R.drawable.ic_logo_medirvd);
        logo.setBounds(0, 0, dp(32), dp(32));
        role.setCompoundDrawablesRelative(logo, null, null, null);
        role.setCompoundDrawablePadding(dp(8));
        banner.addView(role);
        label(banner, doctor ? staff.name : "Planning du cabinet", 24, true);
        label(banner, staff.email, 15, false);
        TextView exit = new TextView(this);
        exit.setText("Déconnexion");
        exit.setGravity(android.view.Gravity.CENTER_VERTICAL);
        exit.setTextColor(0xFFA3F6E7);
        exit.setMinHeight(dp(48));
        exit.setOnClickListener(v -> {
            new SessionManager(this).logout();
            accounts.openHome(this);
        });
        banner.addView(exit);
        if (!doctor && DemoAccounts.enabled()) action(page, "Consulter SQLite", v -> showDatabase());
        if (!doctor) action(page, "Planifier un rendez-vous", v -> choosePatient());
        action(page, history ? "Voir les rendez-vous à venir" : "Voir l’historique", v -> {
            history = !history;
            render();
        });
        long now = System.currentTimeMillis();
        String sql = "SELECT r.id,r.debut,r.statut,p.prenom,p.nom,p.telephone,m.nom,r.patient_id,r.medecin_id,r.motif " +
                "FROM rendez_vous r JOIN patients p ON p.id=r.patient_id JOIN medecins m ON m.id=r.medecin_id " +
                "WHERE " + (history ? "(r.statut!='CONFIRME' OR r.debut<=?)" : "r.statut='CONFIRME' AND r.debut>?") +
                (doctor ? " AND r.medecin_id=?" : "") + " ORDER BY r.debut " + (history ? "DESC" : "ASC");
        String[] args = doctor ? new String[]{String.valueOf(now), String.valueOf(staff.doctorId)}
                : new String[]{String.valueOf(now)};
        try (Cursor c = db.rawQuery(sql, args)) {
            label(page, (history ? "Historique" : doctor ? "Mon planning" : "Rendez-vous à venir") +
                    "  ·  " + c.getCount(), 19, true);
            if (c.getCount() == 0) {
                ImageView icon = new ImageView(this);
                icon.setImageResource(R.drawable.ic_agenda_art);
                LinearLayout.LayoutParams image = new LinearLayout.LayoutParams(dp(116), dp(116));
                image.gravity = android.view.Gravity.CENTER_HORIZONTAL;
                image.topMargin = dp(32);
                page.addView(icon, image);
                TextView message = new TextView(this);
                message.setGravity(android.view.Gravity.CENTER);
                message.setTextColor(getColor(R.color.text_secondary));
                message.setTextSize(16);
                message.setText(history ? "Aucun rendez-vous passé ou annulé." : "Aucun rendez-vous à venir.");
                page.addView(message);
            }
            while (c.moveToNext()) {
                int id = c.getInt(0);
                CardView card = new CardView(this);
                card.setRadius(dp(20));
                card.setCardElevation(dp(1));
                card.setCardBackgroundColor(getColor(R.color.card_background));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                params.topMargin = dp(12);
                page.addView(card, params);
                LinearLayout box = column();
                card.addView(box);
                label(box, RendezVousRepository.format(c.getLong(1), "EEE d MMM yyyy · HH:mm"), 16, true);
                label(box, c.getString(3) + " " + c.getString(4), 18, false);
                if (!doctor) {
                    label(box, c.getString(6), 15, false);
                    if (!c.isNull(5)) label(box, c.getString(5), 15, false);
                }
                if (doctor && !c.getString(9).isEmpty()) label(box, "Motif · " + c.getString(9), 15, false);
                if (!doctor && !history) {
                    int patient = c.getInt(7), medecin = c.getInt(8);
                    action(box, "Modifier", v -> PrendreRdvActivity.open(this, patient, medecin, id));
                }
                String status = c.getString(2);
                TextView badge = new TextView(this);
                boolean cancelled = "ANNULE".equals(status);
                badge.setText(cancelled ? "Annulé" : "TERMINE".equals(status) ? "Terminé" :
                        history ? "Passé" : "Confirmé");
                badge.setTextColor(getColor(cancelled ? R.color.red_cancel : R.color.blue_accent));
                badge.setTypeface(Typeface.DEFAULT_BOLD);
                badge.setTextSize(13);
                badge.setBackgroundResource(R.drawable.bg_chip);
                if (cancelled) badge.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFFFEBEE));
                badge.setPadding(dp(12), dp(5), dp(12), dp(5));
                LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(-2, -2);
                badgeParams.setMargins(0, dp(6), 0, dp(6));
                box.addView(badge, badgeParams);
                if ("CONFIRME".equals(status) && (doctor || !history)) {
                    String title = doctor ? "Terminer la consultation" : "Annuler le rendez-vous";
                    action(box, title, v -> new AlertDialog.Builder(this)
                            .setTitle(title + " ?").setNegativeButton("Retour", null)
                            .setPositiveButton("Confirmer", (dialog, which) -> change(id, doctor)).show());
                }
            }
        }
    }

    private void change(int id, boolean doctor) {
        Accounts.Staff staff = accounts.currentStaff();
        if (staff == null || staff.isDoctor() != doctor) return;
        ContentValues values = new ContentValues();
        values.put("statut", doctor ? "TERMINE" : "ANNULE");
        int count = db.update("rendez_vous", values, "id=? AND statut='CONFIRME' AND " +
                (doctor ? "medecin_id=?" : "debut>?"), new String[]{String.valueOf(id),
                String.valueOf(doctor ? staff.doctorId : System.currentTimeMillis())});
        if (count == 0) Toast.makeText(this, "Rendez-vous indisponible.", Toast.LENGTH_SHORT).show();
        render();
    }

    // Requêtes fixes en lecture seule, sans empreintes de mots de passe.
    private void showDatabase() {
        Accounts.Staff staff = accounts.currentStaff();
        if (staff == null || staff.isDoctor() || !DemoAccounts.enabled()) return;
        String[] tables = {"utilisateurs", "patients", "personnel", "medecins", "rendez_vous"};
        String[] queries = {
                "SELECT role,email FROM utilisateurs ORDER BY role,email",
                "SELECT id,prenom,nom,email FROM patients ORDER BY id DESC",
                "SELECT id,role,email,medecin_id FROM personnel ORDER BY id",
                "SELECT id,nom,specialite FROM medecins ORDER BY id",
                "SELECT id,patient_id,medecin_id,datetime(debut/1000,'unixepoch','localtime') AS date_locale,datetime(createdAt/1000,'unixepoch','localtime') AS creation,statut FROM rendez_vous ORDER BY debut DESC"
        };
        new AlertDialog.Builder(this).setTitle("medirvd.db · Lecture seule")
                .setItems(tables, (dialog, index) -> {
                    List<String> rows = new ArrayList<>();
                    try (Cursor c = db.rawQuery(queries[index], null)) {
                        while (c.moveToNext()) {
                            StringBuilder row = new StringBuilder();
                            for (int i = 0; i < c.getColumnCount(); i++) {
                                if (c.isNull(i)) continue;
                                if (row.length() > 0) row.append('\n');
                                row.append(c.getColumnName(i)).append(" = ").append(c.getString(i));
                            }
                            rows.add(row.toString());
                        }
                    }
                    AlertDialog.Builder list = new AlertDialog.Builder(this)
                            .setTitle(tables[index] + " · " + rows.size())
                            .setNegativeButton("Retour", (d, w) -> showDatabase())
                            .setPositiveButton("Fermer", null);
                    if (rows.isEmpty()) list.setMessage("Aucune donnée enregistrée.");
                    else list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows), null);
                    list.show();
                }).show();
    }

    private void choosePatient() {
        List<Integer> ids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        try (Cursor c = db.rawQuery("SELECT id,prenom,nom,email FROM patients ORDER BY nom,prenom", null)) {
            while (c.moveToNext()) {
                ids.add(c.getInt(0));
                names.add(c.getString(1) + " " + c.getString(2) + "\n" + c.getString(3));
            }
        }
        new AlertDialog.Builder(this).setTitle("Choisir le patient")
                .setItems(names.toArray(new String[0]), (d, i) -> chooseDoctor(ids.get(i)))
                .show();
    }

    private void chooseDoctor(int patient) {
        List<Medecin> doctors = new MedecinRepository(this).getAllMedecins();
        String[] names = new String[doctors.size()];
        for (int i = 0; i < names.length; i++) names[i] = doctors.get(i).getNom();
        new AlertDialog.Builder(this).setTitle("Choisir le médecin").setItems(names, (d, i) -> {
            history = false;
            PrendreRdvActivity.open(this, patient, doctors.get(i).getId(), 0);
        }).show();
    }
}
