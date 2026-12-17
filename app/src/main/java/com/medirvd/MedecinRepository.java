package com.medirvd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import java.util.ArrayList;
import java.util.List;

public class MedecinRepository implements MedecinDao {
    private final DatabaseHelper helper;

    public MedecinRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    private List<Medecin> query(String where, String[] args) {
        List<Medecin> result = new ArrayList<>();
        String columns = "id,nom,specialite,cabinet,adresse,telephone,email,tarif,jours,debut,fin,experience,note,bio";
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT " + columns + " FROM medecins " + where + " ORDER BY id", args)) {
            while (c.moveToNext()) {
                result.add(new Medecin(c.getInt(0), c.getString(1), c.getString(2), c.getString(3),
                        c.getString(4), c.getString(5), c.getString(6), c.getDouble(7), c.getString(8),
                        c.getString(9), c.getString(10), c.getString(11), c.getString(12), c.getString(13)));
            }
        }
        return result;
    }

    public List<Medecin> getAllMedecins() {
        return query("", null);
    }

    public Medecin getMedecinById(int id) {
        List<Medecin> rows = query("WHERE id=?", new String[]{String.valueOf(id)});
        return rows.isEmpty() ? null : rows.get(0);
    }

    public void updateMedecinInfo(int id, String nom, String specialite, String cabinet,
                                 String adresse, String telephone, double tarif) {
        ContentValues values = new ContentValues();
        values.put("nom", nom);
        values.put("specialite", specialite);
        values.put("cabinet", cabinet);
        values.put("adresse", adresse);
        values.put("telephone", telephone);
        values.put("tarif", tarif);
        helper.getWritableDatabase().update("medecins", values, "id=?", new String[]{String.valueOf(id)});
    }

    public List<Medecin> searchMedecins(String query, String specialite) {
        List<Medecin> resultats = new ArrayList<>();
        String queryMin = (query != null) ? query.trim().toLowerCase() : "";
        boolean toutSpecialite = (specialite == null || specialite.equalsIgnoreCase("Toutes les spécialités") || specialite.isEmpty());

        for (Medecin m : getAllMedecins()) {
            boolean correspondNom = queryMin.isEmpty() || m.getNom().toLowerCase().contains(queryMin);
            boolean correspondSpecialite = toutSpecialite || m.getSpecialite().equalsIgnoreCase(specialite);

            if (correspondNom && correspondSpecialite) {
                resultats.add(m);
            }
        }
        return resultats;
    }

    public List<String> getSpecialites() {
        List<String> specialites = new ArrayList<>();
        specialites.add("Toutes les spécialités");

        for (Medecin m : getAllMedecins()) {
            if (!specialites.contains(m.getSpecialite())) {
                specialites.add(m.getSpecialite());
            }
        }
        return specialites;
    }
}