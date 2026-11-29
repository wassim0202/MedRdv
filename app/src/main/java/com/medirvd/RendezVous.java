package com.medirvd;

/**
 * Modèle de données représentant un Rendez-vous dans MediRDV.
 */
public class RendezVous {

    private int id;
    private int patientId;
    private int medecinId;
    private String nomMedecin;
    private String specialiteMedecin;
    private String date;
    private String heure;
    private String statut; // "CONFIRME", "ANNULE", "TERMINE"

    public RendezVous(int id, int patientId, int medecinId, String nomMedecin, String specialiteMedecin,
                      String date, String heure, String statut) {
        this.id = id;
        this.patientId = patientId;
        this.medecinId = medecinId;
        this.nomMedecin = nomMedecin;
        this.specialiteMedecin = specialiteMedecin;
        this.date = date;
        this.heure = heure;
        this.statut = statut;
    }

    public int getId() {
        return id;
    }

    public int getPatientId() {
        return patientId;
    }

    public int getMedecinId() {
        return medecinId;
    }

    public String getNomMedecin() {
        return nomMedecin;
    }

    public String getSpecialiteMedecin() {
        return specialiteMedecin;
    }

    public String getDate() {
        return date;
    }

    public String getHeure() {
        return heure;
    }

    public String getStatut() {
        return statut;
    }
}