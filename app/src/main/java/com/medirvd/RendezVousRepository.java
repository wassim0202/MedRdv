package com.medirvd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import java.text.SimpleDateFormat;
import java.util.*;

public class RendezVousRepository implements RendezVousDao {
    private final DatabaseHelper helper;
    private final MedecinRepository doctors;
    private final SessionManager session;
    private final Accounts accounts;

    public RendezVousRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
        doctors = new MedecinRepository(context);
        session = new SessionManager(context);
        accounts = new Accounts(context);
    }

    static String format(long instant, String pattern) {
        return new SimpleDateFormat(pattern, Locale.FRANCE).format(new Date(instant));
    }

    private List<RendezVous> charger(int patientId, boolean prochain) {
        if (!canManage(patientId)) return Collections.emptyList();
        long now = System.currentTimeMillis();
        String sql = "SELECT r.id,r.medecin_id,m.nom,m.specialite,r.debut,r.statut,r.motif,r.createdAt " +
                "FROM rendez_vous r JOIN medecins m ON m.id=r.medecin_id WHERE r.patient_id=? ";
        String[] args = {String.valueOf(patientId)};
        if (prochain) {
            sql += "AND r.statut='CONFIRME' AND r.debut>? ORDER BY r.debut LIMIT 1";
            args = new String[]{args[0], String.valueOf(now)};
        } else {
            sql += "ORDER BY r.debut DESC, r.id DESC";
        }
        List<RendezVous> rows = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                rows.add(new RendezVous(c.getInt(0), patientId, c.getInt(1), c.getString(2),
                        c.getString(3), c.getLong(4), c.getString(5), c.getString(6), c.getLong(7)));
            }
        }
        return rows;
    }

    public List<RendezVous> getByPatientId(int patientId) {
        return charger(patientId, false);
    }

    public RendezVous getNextForPatient(int patientId) {
        List<RendezVous> rows = charger(patientId, true);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public boolean cancelRendezVous(int id, int patientId) {
        if (!canManage(patientId)) return false;
        ContentValues values = new ContentValues();
        values.put("statut", "ANNULE");
        return helper.getWritableDatabase().update("rendez_vous", values,
                "id=? AND patient_id=? AND statut='CONFIRME' AND debut>?",
                new String[]{String.valueOf(id), String.valueOf(patientId),
                        String.valueOf(System.currentTimeMillis())}) == 1;
    }


    boolean canManage(int patient) {
        if (patient <= 0 || !session.isLoggedIn()) return false;
        Accounts.Staff staff = accounts.currentStaff();
        return staff == null ? session.getPatientId() == patient : !staff.isDoctor();
    }

    @Override public RendezVous getById(int id) {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT r.patient_id,r.medecin_id,m.nom,m.specialite,r.debut,r.statut,r.motif,r.createdAt " +
                "FROM rendez_vous r JOIN medecins m ON m.id=r.medecin_id WHERE r.id=?",
                new String[]{String.valueOf(id)})) {
            if (!c.moveToFirst() || !canManage(c.getInt(0))) return null;
            return new RendezVous(id, c.getInt(0), c.getInt(1), c.getString(2), c.getString(3),
                    c.getLong(4), c.getString(5), c.getString(6), c.getLong(7));
        }
    }

    private int minutes(String heure) {
        String[] parts = heure.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    List<Long> slots(int patient, Medecin doctor, long day, int editing) {
        List<Long> result = new ArrayList<>();
        Calendar date = Calendar.getInstance();
        date.setTimeInMillis(day);
        List<String> days = Arrays.asList("Dim", "Lun", "Mar", "Mer", "Jeu", "Ven", "Sam");
        String[] range = doctor.getJoursDisponibles().split(" - ");
        int weekday = date.get(Calendar.DAY_OF_WEEK) - 1;
        if (range.length != 2 || weekday < days.indexOf(range[0]) || weekday > days.indexOf(range[1]))
            return result;
        date.set(Calendar.HOUR_OF_DAY, 0);
        date.set(Calendar.MINUTE, 0);
        date.set(Calendar.SECOND, 0);
        date.set(Calendar.MILLISECOND, 0);
        Calendar next = (Calendar) date.clone();
        next.add(Calendar.DATE, 1);
        Set<Long> busy = new HashSet<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT debut FROM rendez_vous WHERE statut='CONFIRME' AND id<>? AND debut>=? AND debut<? " +
                        "AND (patient_id=? OR medecin_id=?)", new String[]{String.valueOf(editing),
                        String.valueOf(date.getTimeInMillis()), String.valueOf(next.getTimeInMillis()),
                        String.valueOf(patient), String.valueOf(doctor.getId())})) {
            while (c.moveToNext()) busy.add(c.getLong(0));
        }
        long now = System.currentTimeMillis();
        int end = minutes(doctor.getHeureFin());
        for (int t = minutes(doctor.getHeureDebut()); t + 30 <= end; t += 30) {
            date.set(Calendar.HOUR_OF_DAY, t / 60);
            date.set(Calendar.MINUTE, t % 60);
            long start = date.getTimeInMillis();
            if (start > now && !busy.contains(start)) result.add(start);
        }
        return result;
    }

    // Vérification et écriture dans la même transaction. Les index uniques restent actifs.
    @Override public int insertRendezVous(int patient, int doctor, long start, String reason) {
        return save(0, patient, doctor, start, reason);
    }

    @Override public int updateRendezVous(int id, int patient, int doctor, long start, String reason) {
        return id > 0 ? save(id, patient, doctor, start, reason) : -1;
    }

    @Override public boolean isSlotAvailable(int patient, int doctorId, long start, int editing) {
        Medecin doctor = doctors.getMedecinById(doctorId);
        return canManage(patient) && doctor != null && slots(patient, doctor, start, editing).contains(start);
    }

    private int save(int id, int patient, int doctorId, long start, String reason) {
        if (!canManage(patient) || id < 0 || reason == null || reason.length() > 500) return -1;
        android.database.sqlite.SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            if (!isSlotAvailable(patient, doctorId, start, id)) return -1;
            long now = System.currentTimeMillis();
            if (start <= now) return -1;
            ContentValues values = new ContentValues();
            values.put("debut", start);
            values.put("motif", reason.trim());
            if (id == 0) {
                values.put("patient_id", patient);
                values.put("medecin_id", doctorId);
                values.put("createdAt", now);
                id = (int) db.insertOrThrow("rendez_vous", null, values);
            } else if (db.update("rendez_vous", values,
                    "id=? AND patient_id=? AND medecin_id=? AND statut='CONFIRME' AND debut>?",
                    new String[]{String.valueOf(id), String.valueOf(patient), String.valueOf(doctorId),
                            String.valueOf(now)}) != 1) return -1;
            db.setTransactionSuccessful();
            return id;
        } catch (SQLiteConstraintException e) {
            return -1;
        } finally {
            db.endTransaction();
        }
    }
}
