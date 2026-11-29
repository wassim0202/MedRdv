package com.medirvd;


/**
 Yassine Belhaf
 */
public class Medecin {

    private int id;
    private String nom;
    private String specialite;
    private String cabinet;
    private String adresse;
    private String telephone;
    private String email;
    private double tarif;
    private String joursDisponibles;
    private String heureDebut;
    private String heureFin;
    private String experience;
    private String noteRating;
    private String bio;

    public Medecin(int id, String nom, String specialite, String cabinet, String adresse,
                   String telephone, String email, double tarif, String joursDisponibles,
                   String heureDebut, String heureFin, String experience, String noteRating, String bio) {
        this.id = id;
        this.nom = nom;
        this.specialite = specialite;
        this.cabinet = cabinet;
        this.adresse = adresse;
        this.telephone = telephone;
        this.email = email;
        this.tarif = tarif;
        this.joursDisponibles = joursDisponibles;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
        this.experience = experience;
        this.noteRating = noteRating;
        this.bio = bio;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    public String getCabinet() { return cabinet; }
    public void setCabinet(String cabinet) { this.cabinet = cabinet; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getTarif() { return tarif; }
    public void setTarif(double tarif) { this.tarif = tarif; }

    public String getJoursDisponibles() { return joursDisponibles; }
    public void setJoursDisponibles(String joursDisponibles) { this.joursDisponibles = joursDisponibles; }

    public String getHeureDebut() { return heureDebut; }
    public void setHeureDebut(String heureDebut) { this.heureDebut = heureDebut; }

    public String getHeureFin() { return heureFin; }
    public void setHeureFin(String heureFin) { this.heureFin = heureFin; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public String getNoteRating() { return noteRating; }
    public void setNoteRating(String noteRating) { this.noteRating = noteRating; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
}