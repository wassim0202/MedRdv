package com.medirvd;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteConstraintException;
import android.util.Base64;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Accounts {
    private final SQLiteDatabase db;
    private final SessionManager session;
    private final PatientRepository patients;

    Accounts(Context context) {
        db = DatabaseHelper.getInstance(context).getWritableDatabase();
        session = new SessionManager(context);
        patients = PatientRepository.getInstance(context);
    }

    static final class Staff {
        final int doctorId;
        final String name;
        final String email;

        Staff(Cursor row) {
            doctorId = row.getInt(0);
            name = row.getString(1);
            email = row.getString(2);
        }

        boolean isDoctor() { return doctorId > 0; }
    }

    Staff currentStaff() {
        if (!session.isLoggedIn() || session.staffId() < 1) return null;
        try (Cursor c = db.rawQuery("SELECT s.medecin_id,m.nom,s.email FROM personnel s " +
                "LEFT JOIN medecins m ON m.id=s.medecin_id WHERE s.id=?",
                new String[]{String.valueOf(session.staffId())})) {
            return c.moveToFirst() ? new Staff(c) : null;
        }
    }

    private boolean configured() {
        try (Cursor c = db.rawQuery("SELECT 1 FROM personnel LIMIT 1", null)) {
            return c.moveToFirst();
        }
    }

    Class<?> destination() {
        if (!configured()) return SetupActivity.class;
        if (currentStaff() != null) return StaffActivity.class;
        if (session.isLoggedIn() && patients.getById(session.getPatientId()) != null)
            return AccueilActivity.class;
        if (session.isLoggedIn()) session.logout();
        return LoginActivity.class;
    }

    boolean require(Activity activity, Class<?> expected) {
        if (destination() == expected) return true;
        openHome(activity);
        return false;
    }

    void openHome(Activity activity) {
        activity.startActivity(new Intent(activity, destination())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        activity.finish();
    }

    // PBKDF2 disponible dès Android 7, sel distinct pour chaque compte.
    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 150000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }

    private static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.encodeToString(salt, Base64.NO_WRAP) + ":" +
                Base64.encodeToString(derive(password, salt), Base64.NO_WRAP);
    }

    boolean setup(int doctor, String doctorEmail, String doctorPass, String secretaryEmail, String secretaryPass) {
        String first = hash(doctorPass);
        String second = hash(secretaryPass);
        db.beginTransaction();
        try {
            if (configured()) return false;
            String sql = "INSERT INTO personnel(email,password_hash,role,medecin_id) VALUES(?,?,?,?)";
            db.execSQL(sql, new Object[]{doctorEmail.toLowerCase(Locale.ROOT),first,"MEDECIN",doctor});
            db.execSQL(sql, new Object[]{secretaryEmail.toLowerCase(Locale.ROOT),second,"SECRETAIRE",null});
            db.setTransactionSuccessful();
            return true;
        } catch (SQLiteConstraintException e) {
            return false;
        } finally {
            db.endTransaction();
        }
    }

    Runnable authenticate(String email, String password) {
        try (Cursor c = db.rawQuery("SELECT id,password_hash FROM personnel WHERE email=?",
                new String[]{email.trim()})) {
            if (c.moveToFirst()) {
                int id = c.getInt(0);
                String[] parts = c.getString(1).split(":");
                if (!MessageDigest.isEqual(Base64.decode(parts[1], Base64.NO_WRAP),
                        derive(password, Base64.decode(parts[0], Base64.NO_WRAP)))) return null;
                return () -> session.connectStaff(id);
            }
        }
        Patient patient = patients.authenticate(email, password);
        return patient == null ? null : () -> session.createSession(patient);
    }
}
