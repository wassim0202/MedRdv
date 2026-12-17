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
    private static final int DATABASE_VERSION = 5;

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

        createMedicalTables(db);
        addBookingFields(db);
        createStaff(db);
        DemoAccounts.seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) createMedicalTables(db);
        if (oldVersion < 3) createStaff(db);
        if (oldVersion < 4) DemoAccounts.seed(db);
        if (oldVersion < 5) addBookingFields(db);
    }

    private void addBookingFields(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE rendez_vous ADD COLUMN motif TEXT NOT NULL DEFAULT ''");
        // Les anciennes réservations n'ont pas de date de création connue.
        db.execSQL("ALTER TABLE rendez_vous ADD COLUMN createdAt INTEGER");
    }

    private void createStaff(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE personnel (id INTEGER PRIMARY KEY, email TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                "password_hash TEXT NOT NULL, role TEXT NOT NULL, medecin_id INTEGER UNIQUE REFERENCES medecins(id), " +
                "CHECK ((role='MEDECIN' AND medecin_id IS NOT NULL) OR " +
                "(role='SECRETAIRE' AND medecin_id IS NULL)))");
        for (String operation : new String[]{"INSERT", "UPDATE OF email"}) {
            String suffix = operation.startsWith("INSERT") ? "insert" : "update";
            for (String table : new String[]{"patients", "personnel"}) {
                String other = table.equals("patients") ? "personnel" : "patients";
                db.execSQL("CREATE TRIGGER unique_" + table + "_" + suffix + " BEFORE " + operation +
                        " ON " + table + " WHEN EXISTS(SELECT 1 FROM " + other +
                        " WHERE email=NEW.email COLLATE NOCASE) BEGIN SELECT RAISE(ABORT,'Email indisponible'); END");
            }
        }
        db.execSQL("CREATE VIEW utilisateurs AS SELECT email,'PATIENT' AS role,id AS patient_id,NULL AS medecin_id " +
                "FROM patients UNION ALL SELECT email,role,NULL,medecin_id FROM personnel");
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    private void createMedicalTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE medecins (id INTEGER PRIMARY KEY, nom TEXT NOT NULL, specialite TEXT NOT NULL, " +
                "cabinet TEXT, adresse TEXT, telephone TEXT, email TEXT, tarif REAL, jours TEXT, " +
                "debut TEXT, fin TEXT, experience TEXT, note TEXT, bio TEXT)");
        db.execSQL("CREATE TABLE rendez_vous (id INTEGER PRIMARY KEY, " +
                "patient_id INTEGER NOT NULL REFERENCES patients(id), " +
                "medecin_id INTEGER NOT NULL REFERENCES medecins(id), " +
                "debut INTEGER NOT NULL, statut TEXT NOT NULL DEFAULT 'CONFIRME' " +
                "CHECK(statut IN ('CONFIRME','ANNULE','TERMINE')))");
        db.execSQL("CREATE UNIQUE INDEX slot_medecin ON rendez_vous(medecin_id,debut) WHERE statut='CONFIRME'");
        db.execSQL("CREATE UNIQUE INDEX slot_patient ON rendez_vous(patient_id,debut) WHERE statut='CONFIRME'");
        db.execSQL("CREATE INDEX historique ON rendez_vous(patient_id,debut)");

        String insert = "INSERT INTO medecins (id,nom,specialite,cabinet,adresse,telephone,email,tarif,jours,debut,fin,experience,note,bio) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        db.execSQL(insert, new Object[]{1, "Dr Amine Benali", "Cardiologue", "Cabinet de Cardiologie Benali",
                "123 Avenue Hassan II, Casablanca", "0522112233", "dr.benali@medirvd.ma", 300.0,
                "Lun - Ven", "09:00", "17:00", "15 ans d'expérience", "4.9 ★ (120 avis)",
                "Spécialiste en cardiologie interventionnelle et suivi des maladies cardiovasculaires. Ancien chef de clinique."});

        db.execSQL(insert, new Object[]{2, "Dr Sara El Mansouri", "Dermatologue", "Clinique Derma Care",
                "45 Boulevard Mohamed V, Rabat", "0537445566", "dr.elmansouri@medirvd.ma", 350.0,
                "Lun - Jeu", "10:00", "16:00", "10 ans d'expérience", "4.8 ★ (95 avis)",
                "Experte en dermatologie esthétique, laser médical et traitements de la peau pour enfants et adultes."});

        db.execSQL(insert, new Object[]{3, "Dr Youssef Alaoui", "Généraliste", "Cabinet Médical Alaoui",
                "12 Rue Allal Ben Abdellah, Fès", "0535778899", "dr.alaoui@medirvd.ma", 200.0,
                "Lun - Sam", "08:30", "18:00", "12 ans d'expérience", "4.7 ★ (150 avis)",
                "Médecin de famille passionné par la médecine préventive, la prise en charge globale et les soins continus."});

        db.execSQL(insert, new Object[]{4, "Dr Nadia Karim", "Pédiatre", "Espace Santé Enfant",
                "88 Avenue des FAR, Marrakech", "0524332211", "dr.karim@medirvd.ma", 250.0,
                "Mar - Sam", "09:00", "15:30", "8 ans d'expérience", "4.9 ★ (210 avis)",
                "Spécialisée en pédiatrie générale, développement de l'enfant, nutrition infantile et suivi vaccinal."});

        db.execSQL(insert, new Object[]{5, "Dr Omar Bennis", "Ophtalmologue", "Centre Vision Bennis",
                "15 Rue Ibn Sina, Agadir", "0528667788", "dr.bennis@medirvd.ma", 300.0,
                "Lun - Ven", "09:30", "17:30", "18 ans d'expérience", "4.8 ★ (88 avis)",
                "Chirurgien de la réfraction et spécialiste du traitement de la myopie, de la cataracte et des affections de la rétine."});

        db.execSQL(insert, new Object[]{6, "Dr Salma Idrissi", "Dentiste", "Cabinet Dentaire Idrissi",
                "78 Avenue de France, Tangier", "0539113355", "dr.idrissi@medirvd.ma", 250.0,
                "Lun - Sam", "09:00", "17:00", "7 ans d'expérience", "4.9 ★ (130 avis)",
                "Soins dentaires complets, implantologie, blanchiment esthétique et orthodontie invisible."});

        db.execSQL(insert, new Object[]{7, "Dr Mehdi Tazi", "Neurologue", "Centre de Neurologie Tazi",
                "30 Boulevard Zektouni, Casablanca", "0522998877", "dr.tazi@medirvd.ma", 400.0,
                "Mar - Ven", "10:00", "16:00", "20 ans d'expérience", "5.0 ★ (75 avis)",
                "Consultations spécialisées en neurologie, prise en charge des migraines chroniques et troubles du sommeil."});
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
        Cursor cursor = db.query("utilisateurs", new String[]{COL_EMAIL},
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
