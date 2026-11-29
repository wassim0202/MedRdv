package com.medirvd;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository pour gérer les rendez-vous fictifs des patients.
 */
public class RendezVousRepository {

    private static RendezVousRepository instance;
    private final List<RendezVous> listeRdv;

    private RendezVousRepository() {
        listeRdv = new ArrayList<>();
        // Données fictives initiales
        listeRdv.add(new RendezVous(1, 1, 1, "Dr Amine Benali", "Cardiologue", "Mardi 15 Avril 2025", "10:30", "CONFIRME"));
        listeRdv.add(new RendezVous(2, 1, 2, "Dr Sara El Mansouri", "Dermatologue", "Jeudi 20 Mai 2025", "14:00", "CONFIRME"));
        listeRdv.add(new RendezVous(3, 1, 4, "Dr Nadia Karim", "Pédiatre", "Lundi 10 Février 2025", "11:00", "TERMINE"));
    }

    public static synchronized RendezVousRepository getInstance() {
        if (instance == null) {
            instance = new RendezVousRepository();
        }
        return instance;
    }

    public List<RendezVous> getRendezVousForPatient(int patientId) {
        List<RendezVous> patientRdv = new ArrayList<>();
        for (RendezVous rdv : listeRdv) {
            if (rdv.getPatientId() == patientId) {
                patientRdv.add(rdv);
            }
        }
        return patientRdv;
    }

    public RendezVous getProchainRendezVous(int patientId) {
        for (RendezVous rdv : listeRdv) {
            if (rdv.getPatientId() == patientId && "CONFIRME".equalsIgnoreCase(rdv.getStatut())) {
                return rdv;
            }
        }
        return null;
    }

    public boolean annulerRendezVous(int rdvId) {
        for (int i = 0; i < listeRdv.size(); i++) {
            RendezVous rdv = listeRdv.get(i);
            if (rdv.getId() == rdvId) {
                listeRdv.set(i, new RendezVous(
                        rdv.getId(), rdv.getPatientId(), rdv.getMedecinId(),
                        rdv.getNomMedecin(), rdv.getSpecialiteMedecin(),
                        rdv.getDate(), rdv.getHeure(), "ANNULE"
                ));
                return true;
            }
        }
        return false;
    }

    public void ajouterRendezVous(int patientId, int medecinId, String nomMedecin, String specialite, String date, String heure) {
        int newId = listeRdv.size() + 1;
        listeRdv.add(0, new RendezVous(newId, patientId, medecinId, nomMedecin, specialite, date, heure, "CONFIRME"));
    }
}