package com.medirvd;

import android.content.Context;
import java.util.List;

/**
 * Repository pour l'accès aux données des patients (Étudiant 1).
 * Point d'accès unique pour les opérations de gestion de compte, authentification et profil.
 */
public class PatientRepository {

    private static PatientRepository instance;
    private final PatientDao patientDao;

    private PatientRepository(Context context) {
        this.patientDao = DatabaseHelper.getInstance(context);
    }

    public static synchronized PatientRepository getInstance(Context context) {
        if (instance == null) {
            instance = new PatientRepository(context.getApplicationContext());
        }
        return instance;
    }

    /**
     * Insère un nouveau patient en base avec hachage de son mot de passe.
     * @param patient Patient à insérer
     * @return Identifiant généré ou -1 en cas d'échec / e-mail déjà existant
     */
    public long insertPatient(Patient patient) {
        if (patient == null || patient.getEmail() == null) {
            return -1;
        }
        if (checkEmailExists(patient.getEmail())) {
            return -1; // E-mail déjà utilisé
        }
        return patientDao.insertPatient(patient);
    }

    /**
     * Recherche un patient par son adresse e-mail.
     */
    public Patient findPatientByEmail(String email) {
        if (email == null) return null;
        return patientDao.findPatientByEmail(email.trim().toLowerCase());
    }

    /**
     * Recherche un patient par son identifiant unique.
     */
    public Patient getById(long id) {
        return patientDao.getById(id);
    }

    /**
     * Met à jour les informations d'un patient.
     */
    public boolean updatePatient(Patient patient) {
        if (patient == null) return false;
        return patientDao.updatePatient(patient) > 0;
    }

    /**
     * Vérifie si l'adresse e-mail existe déjà en base.
     */
    public boolean checkEmailExists(String email) {
        if (email == null) return false;
        return patientDao.checkEmailExists(email.trim().toLowerCase());
    }

    /**
     * Tente d'authentifier un patient avec son e-mail et son mot de passe en clair.
     * @param email Adresse e-mail du patient
     * @param rawPassword Mot de passe saisi en clair
     * @return Le Patient si les identifiants sont valides, null sinon
     */
    public Patient authenticate(String email, String rawPassword) {
        if (email == null || rawPassword == null) {
            return null;
        }
        Patient patient = findPatientByEmail(email);
        if (patient == null) {
            return null;
        }
        if (PasswordUtils.verifyPassword(rawPassword, patient.getPasswordHash())) {
            return patient;
        }
        return null;
    }

    /**
     * Récupère la liste de tous les patients (pour administration ou tests).
     */
    public List<Patient> getAllPatients() {
        return patientDao.getAllPatients();
    }
}
