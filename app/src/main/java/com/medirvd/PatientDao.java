package com.medirvd;

import java.util.List;

/**
 * Interface DAO pour la gestion des données Patient en base locale (Étudiant 1).
 * Définit le contrat d'accès aux données pour l'authentification, l'inscription et le profil.
 */
public interface PatientDao {

    /**
     * Insère un nouveau patient en base.
     * @param patient L'objet patient à insérer
     * @return L'identifiant généré ou -1 en cas d'erreur
     */
    long insertPatient(Patient patient);

    /**
     * Recherche un patient par son adresse e-mail.
     * @param email L'adresse e-mail unique
     * @return Le patient trouvé ou null
     */
    Patient findPatientByEmail(String email);

    /**
     * Récupère un patient par son identifiant unique.
     * @param id L'identifiant du patient
     * @return Le patient trouvé ou null
     */
    Patient getById(long id);

    /**
     * Met à jour les informations d'un patient existant.
     * @param patient L'objet patient contenant les nouvelles valeurs
     * @return Le nombre de lignes modifiées (1 en cas de succès, 0 sinon)
     */
    int updatePatient(Patient patient);

    /**
     * Vérifie si un e-mail est déjà utilisé par un patient.
     * @param email L'adresse e-mail à vérifier
     * @return true si l'e-mail existe déjà, false sinon
     */
    boolean checkEmailExists(String email);

    /**
     * Récupère la liste de tous les patients enregistrés.
     * @return Liste des patients
     */
    List<Patient> getAllPatients();
}
