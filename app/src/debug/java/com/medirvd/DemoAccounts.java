package com.medirvd;

import android.app.Activity;
import android.database.sqlite.SQLiteDatabase;
import android.widget.Button;
import android.widget.EditText;

import android.database.DatabaseUtils;
import androidx.appcompat.app.AlertDialog;

// Données fictives réservées à la variante debug.
final class DemoAccounts {
    private static final String[] EMAILS = {
            "karim.tazi@email.com", "medecin@example.com", "secretariat@example.com"
    };
    private static final String[] PASSWORDS = {"password123", "MedDemo01", "SecretDemo02"};

    static boolean enabled() { return true; }

    private static boolean available(SQLiteDatabase db, String email) {
        return DatabaseUtils.longForQuery(db,
                "SELECT COUNT(*) FROM utilisateurs WHERE email=? COLLATE NOCASE", new String[]{email}) == 0;
    }

    static void seed(SQLiteDatabase db) {
        // Une migration ne doit jamais remplacer le mot de passe d'un compte existant.
        if (available(db, EMAILS[0])) {
            db.execSQL("INSERT INTO patients(nom,prenom,email,password_hash,telephone,adresse,date_naissance,groupe_sanguin,cin) " +
                    "VALUES(?,?,?,?,?,?,?,?,?)", new Object[]{"Tazi","Karim",EMAILS[0],
                    PasswordUtils.hashPassword(PASSWORDS[0]),"0661234567","15 Avenue des FAR, Rabat",
                    "14/05/1998","A+","AB123456"});
        }
        // Empreintes PBKDF2 précalculées pour éviter deux dérivations sur le thread principal.
        if (available(db, EMAILS[1])) {
            db.execSQL("INSERT INTO personnel(email,password_hash,role,medecin_id) " +
                    "SELECT ?,?,'MEDECIN',m.id FROM medecins m WHERE NOT EXISTS " +
                    "(SELECT 1 FROM personnel p WHERE p.medecin_id=m.id) ORDER BY m.id LIMIT 1",
                    new Object[]{EMAILS[1],"3RRM5p1NHZ5DGBLU2hZNYg==:OFYbjoVARo+AAKHWTJv0evpHoZh4TkR2QsAGn0vkqSc="});
        }
        if (available(db, EMAILS[2])) {
            db.execSQL("INSERT INTO personnel(email,password_hash,role) VALUES(?,?,'SECRETAIRE')",
                    new Object[]{EMAILS[2],"pHJs9MTzsSxpYLqKSxkHKw==:oC9JL0M3jCmuDljOkm7+gmdczNrA+zD6E4rYzYB5lMo="});
        }
    }

    static void attach(Activity activity, Button button, EditText email, EditText password) {
        button.setOnClickListener(v -> new AlertDialog.Builder(activity)
                .setTitle("Compte de test")
                .setItems(new String[]{"Patient","Médecin","Secrétaire"}, (dialog,index) -> {
                    email.setText(EMAILS[index]);
                    password.setText(PASSWORDS[index]);
                    activity.findViewById(R.id.btnSeConnecter).performClick();
                }).show());
    }
}
