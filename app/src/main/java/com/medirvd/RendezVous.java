package com.medirvd;

public final class RendezVous {
    private final int id, patientId, medecinId;
    private final String nomMedecin, specialiteMedecin, motif, statut;
    private final long debut, createdAt;

    public RendezVous(int id, int patientId, int medecinId, String nomMedecin, String specialiteMedecin,
                      long debut, String statut, String motif, long createdAt) {
        this.id = id;
        this.patientId = patientId;
        this.medecinId = medecinId;
        this.nomMedecin = nomMedecin;
        this.specialiteMedecin = specialiteMedecin;
        this.debut = debut;
        this.statut = statut;
        this.motif = motif;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getPatientId() { return patientId; }
    public int getMedecinId() { return medecinId; }
    public String getNomMedecin() { return nomMedecin; }
    public String getSpecialiteMedecin() { return specialiteMedecin; }
    public String getDate() { return RendezVousRepository.format(debut, "EEEE d MMMM yyyy"); }
    public String getHeure() { return RendezVousRepository.format(debut, "HH:mm"); }
    public long getDebut() { return debut; }
    public long getCreatedAt() { return createdAt; }
    public String getMotif() { return motif; }
    public String getStatut() {
        return "CONFIRME".equals(statut) && !editable() ? "TERMINE" : statut;
    }
    public boolean editable() {
        return "CONFIRME".equals(statut) && debut > System.currentTimeMillis();
    }
}
