package com.medirvd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestionnaire SQLite local pour la persistance des données MediRDV (Étudiant 1).
 * Implémente PatientDao pour fournir un stockage persistant et durable.
 */
public class DatabaseHelper extends SQLiteOpenHelper implements PatientDao {

    private static final String DATABASE_NAME = "medirvd.db";
    private static final int DATABASE_VERSION = 1;

    // Table Patient
    public static final String TABLE_PATIENT = "patients";
    public static final String COL_ID = "id";
    public static final String COL_NOM = "nom";
    public static final String COL_PRENOM = "prenom";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD_HASH = "password_hash";
    public static final String COL_TELEPHONE = "telephone";
    public static final String COL_ADRESSE = "adresse";
    public static final String COL_DATE_NAISSANCE = "date_naissance";
    public static final String COL_GROUPE_SANGUIN = "groupe_sanguin";
    public static final String COL_CIN = "cin";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTablePatient = "CREATE TABLE " + TABLE_PATIENT + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOM + " TEXT NOT NULL, " +
                COL_PRENOM + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_PASSWORD_HASH + " TEXT NOT NULL, " +
                COL_TELEPHONE + " TEXT, " +
                COL_ADRESSE + " TEXT, " +
                COL_DATE_NAISSANCE + " TEXT, " +
                COL_GROUPE_SANGUIN + " TEXT, " +
                COL_CIN + " TEXT" +
                ")";
        db.execSQL(createTablePatient);

        // Insertion du patient de démonstration initial (Karim Tazi, id=1, mdp: password123)
        ContentValues cv = new ContentValues();
        cv.put(COL_NOM, "Tazi");
        cv.put(COL_PRENOM, "Karim");
        cv.put(COL_EMAIL, "karim.tazi@email.com");
        cv.put(COL_PASSWORD_HASH, PasswordUtils.hashPassword("password123"));
        cv.put(COL_TELEPHONE, "0661234567");
        cv.put(COL_ADRESSE, "15 Avenue des FAR, Rabat");
        cv.put(COL_DATE_NAISSANCE, "14/05/1998");
        cv.put(COL_GROUPE_SANGUIN, "A+");
        cv.put(COL_CIN, "AB123456");
        db.insert(TABLE_PATIENT, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PATIENT);
        onCreate(db);
    }

    @Override
    public long insertPatient(Patient patient) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NOM, patient.getNom());
        cv.put(COL_PRENOM, patient.getPrenom());
        cv.put(COL_EMAIL, patient.getEmail().trim().toLowerCase());
        cv.put(COL_PASSWORD_HASH, patient.getPasswordHash());
        cv.put(COL_TELEPHONE, patient.getTelephone());
        cv.put(COL_ADRESSE, patient.getAdresse() != null ? patient.getAdresse() : "");
        cv.put(COL_DATE_NAISSANCE, patient.getDateNaissance() != null ? patient.getDateNaissance() : "");
        cv.put(COL_GROUPE_SANGUIN, patient.getGroupeSanguin() != null ? patient.getGroupeSanguin() : "");
        cv.put(COL_CIN, patient.getCin() != null ? patient.getCin() : "");

        long id = db.insert(TABLE_PATIENT, null, cv);
        if (id != -1) {
            patient.setId((int) id);
        }
        return id;
    }

    @Override
    public Patient findPatientByEmail(String email) {
        if (email == null) return null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PATIENT, null,
                COL_EMAIL + " = ?", new String[]{email.trim().toLowerCase()},
                null, null, null);

        Patient patient = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                patient = cursorToPatient(cursor);
            }
            cursor.close();
        }
        return patient;
    }

    @Override
    public Patient getById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PATIENT, null,
                COL_ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null);

        Patient patient = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                patient = cursorToPatient(cursor);
            }
            cursor.close();
        }
        return patient;
    }

    @Override
    public int updatePatient(Patient patient) {
        if (patient == null) return 0;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NOM, patient.getNom());
        cv.put(COL_PRENOM, patient.getPrenom());
        cv.put(COL_EMAIL, patient.getEmail().trim().toLowerCase());
        if (patient.getPasswordHash() != null && !patient.getPasswordHash().isEmpty()) {
            cv.put(COL_PASSWORD_HASH, patient.getPasswordHash());
        }
        cv.put(COL_TELEPHONE, patient.getTelephone());
        cv.put(COL_ADRESSE, patient.getAdresse());
        cv.put(COL_DATE_NAISSANCE, patient.getDateNaissance());
        cv.put(COL_GROUPE_SANGUIN, patient.getGroupeSanguin());
        cv.put(COL_CIN, patient.getCin());

        return db.update(TABLE_PATIENT, cv, COL_ID + " = ?", new String[]{String.valueOf(patient.getId())});
    }

    @Override
    public boolean checkEmailExists(String email) {
        if (email == null) return false;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PATIENT, new String[]{COL_ID},
                COL_EMAIL + " = ?", new String[]{email.trim().toLowerCase()},
                null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) {
            cursor.close();
        }
        return exists;
    }

    @Override
    public List<Patient> getAllPatients() {
        List<Patient> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PATIENT, null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToPatient(cursor));
            }
            cursor.close();
        }
        return list;
    }

    private Patient cursorToPatient(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
        String nom = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOM));
        String prenom = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRENOM));
        String email = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL));
        String passwordHash = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD_HASH));
        String telephone = cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEPHONE));
        String adresse = cursor.getString(cursor.getColumnIndexOrThrow(COL_ADRESSE));
        String dateNaissance = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE_NAISSANCE));
        String groupeSanguin = cursor.getString(cursor.getColumnIndexOrThrow(COL_GROUPE_SANGUIN));
        String cin = cursor.getString(cursor.getColumnIndexOrThrow(COL_CIN));

        return new Patient(id, nom, prenom, email, passwordHash, telephone, adresse, dateNaissance, groupeSanguin, cin);
    }
}
