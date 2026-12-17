package com.medirvd;

import java.util.List;

public interface MedecinDao {
    List<Medecin> getAllMedecins();
    Medecin getMedecinById(int id);
    List<Medecin> searchMedecins(String query, String specialite);
    List<String> getSpecialites();
}
