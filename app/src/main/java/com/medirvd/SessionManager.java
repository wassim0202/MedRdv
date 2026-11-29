package com.medirvd;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Gestionnaire de la session patient connectée dans MediRDV (Étudiant 1).
 * Stocke l'état de connexion et les données du patient en session locale via SharedPreferences.
 * Conforme aux exigences F1/F2 et partagé avec l'ensemble des modules (F3 à F8).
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
    }

    /**
     * Enregistre la session complète d'un patient connecté.
     */
    public void createSession(Patient patient) {
        if (patient == null) return;
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_PATIENT_ID, patient.getId());
        editor.putString(KEY_NOM, patient.getNom());
        editor.putString(KEY_PRENOM, patient.getPrenom());
        editor.putString(KEY_EMAIL, patient.getEmail());
        editor.putString(KEY_TELEPHONE, patient.getTelephone() != null ? patient.getTelephone() : "");
        editor.putString(KEY_ADRESSE, patient.getAdresse() != null ? patient.getAdresse() : "");
        editor.putString(KEY_DATE_NAISSANCE, patient.getDateNaissance() != null ? patient.getDateNaissance() : "");
        editor.putString(KEY_GROUPE_SANGUIN, patient.getGroupeSanguin() != null ? patient.getGroupeSanguin() : "");
        editor.putString(KEY_CIN, patient.getCin() != null ? patient.getCin() : "");
        editor.apply();
    }

    /**
     * Surcharge pour compatibilité avec le code existant.
     */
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

    /**
     * Enregistre uniquement l'identifiant patient en session (exigence PDF).
     */
    public void savePatientId(long patientId) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_PATIENT_ID, (int) patientId);
        editor.apply();
    }

    /**
     * Met à jour les coordonnées du profil en session.
     */
    public void updateProfilInfo(String nom, String prenom, String email, String telephone, String adresse) {
        editor.putString(KEY_NOM, nom);
        editor.putString(KEY_PRENOM, prenom);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_TELEPHONE, telephone);
        editor.putString(KEY_ADRESSE, adresse);
        editor.apply();
    }

    /**
     * Indique si un patient est actuellement connecté.
     */
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Retourne l'identifiant du patient connecté (-1 si déconnecté).
     */
    public int getPatientId() {
        return pref.getInt(KEY_PATIENT_ID, -1);
    }

    public String getNom() {
        return pref.getString(KEY_NOM, "");
    }

    public String getPrenom() {
        return pref.getString(KEY_PRENOM, "");
    }

    public String getNomComplet() {
        String prenom = getPrenom();
        String nom = getNom();
        if (prenom.isEmpty() && nom.isEmpty()) {
            return "Patient";
        }
        return (prenom + " " + nom).trim();
    }

    public String getEmail() {
        return pref.getString(KEY_EMAIL, "");
    }

    public String getTelephone() {
        return pref.getString(KEY_TELEPHONE, "");
    }

    public String getAdresse() {
        return pref.getString(KEY_ADRESSE, "");
    }

    public String getDateNaissance() {
        return pref.getString(KEY_DATE_NAISSANCE, "");
    }

    public String getGroupeSanguin() {
        return pref.getString(KEY_GROUPE_SANGUIN, "");
    }

    public String getCin() {
        return pref.getString(KEY_CIN, "");
    }

    /**
     * Déconnecte le patient et réinitialise la session.
     */
    public void logout() {
        editor.clear();
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();
    }
}
