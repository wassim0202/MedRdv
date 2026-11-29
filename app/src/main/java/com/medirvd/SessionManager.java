package com.medirvd;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Gestionnaire de la session patient connectée dans MediRDV.
 * Stocke et permet la modification des informations du profil.
 */
public class SessionManager {

    private static final String PREF_NAME = "MediRDV_Session";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_PATIENT_ID = "patientId";
    private static final String KEY_NOM = "patientNom";
    private static final String KEY_PRENOM = "patientPrenom";
    private static final String KEY_EMAIL = "patientEmail";
    private static final String KEY_TELEPHONE = "patientTelephone";
    private static final String KEY_ADRESSE = "patientAdresse";
    private static final String KEY_DATE_NAISSANCE = "patientDateNaissance";
    private static final String KEY_GROUPE_SANGUIN = "patientGroupeSanguin";
    private static final String KEY_CIN = "patientCin";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();

        if (!pref.contains(KEY_IS_LOGGED_IN)) {
            creerSessionParDefaut();
        }
    }

    public void createSession(int patientId, String nom, String prenom, String email) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_PATIENT_ID, patientId);
        editor.putString(KEY_NOM, nom);
        editor.putString(KEY_PRENOM, prenom);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_TELEPHONE, "0661234567");
        editor.putString(KEY_ADRESSE, "15 Avenue des FAR, Rabat");
        editor.putString(KEY_DATE_NAISSANCE, "14/05/1998");
        editor.putString(KEY_GROUPE_SANGUIN, "A+");
        editor.putString(KEY_CIN, "AB123456");
        editor.apply();
    }

    public void updateProfilInfo(String nom, String prenom, String email, String telephone, String adresse) {
        editor.putString(KEY_NOM, nom);
        editor.putString(KEY_PRENOM, prenom);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_TELEPHONE, telephone);
        editor.putString(KEY_ADRESSE, adresse);
        editor.apply();
    }

    private void creerSessionParDefaut() {
        createSession(1, "Tazi", "Karim", "karim.tazi@email.com");
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public int getPatientId() {
        return pref.getInt(KEY_PATIENT_ID, 1);
    }

    public String getNom() {
        return pref.getString(KEY_NOM, "Tazi");
    }

    public String getPrenom() {
        return pref.getString(KEY_PRENOM, "Karim");
    }

    public String getNomComplet() {
        return getPrenom() + " " + getNom();
    }

    public String getEmail() {
        return pref.getString(KEY_EMAIL, "karim.tazi@email.com");
    }

    public String getTelephone() {
        return pref.getString(KEY_TELEPHONE, "0661234567");
    }

    public String getAdresse() {
        return pref.getString(KEY_ADRESSE, "15 Avenue des FAR, Rabat");
    }

    public String getDateNaissance() {
        return pref.getString(KEY_DATE_NAISSANCE, "14/05/1998");
    }

    public String getGroupeSanguin() {
        return pref.getString(KEY_GROUPE_SANGUIN, "A+");
    }

    public String getCin() {
        return pref.getString(KEY_CIN, "AB123456");
    }

    public void logout() {
        editor.clear();
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();
    }
}