package com.medirvd;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestionnaire des données des médecins (Repository).
 * Fournit des données fictives complètes pour les tests et la recherche.
 */
public class MedecinRepository {

    private static MedecinRepository instance;
    private final List<Medecin> listeMedecins;

    private MedecinRepository() {
        listeMedecins = new ArrayList<>();
        initialiserDonneesFictives();
    }

    public static synchronized MedecinRepository getInstance() {
        if (instance == null) {
            instance = new MedecinRepository();
        }
        return instance;
    }

    private void initialiserDonneesFictives() {
        listeMedecins.add(new Medecin(1, "Dr Amine Benali", "Cardiologue", "Cabinet de Cardiologie Benali",
                "123 Avenue Hassan II, Casablanca", "0522112233", "dr.benali@medirvd.ma", 300.0,
                "Lun - Ven", "09:00", "17:00", "15 ans d'expérience", "4.9 ★ (120 avis)",
                "Spécialiste en cardiologie interventionnelle et suivi des maladies cardiovasculaires. Ancien chef de clinique."));

        listeMedecins.add(new Medecin(2, "Dr Sara El Mansouri", "Dermatologue", "Clinique Derma Care",
                "45 Boulevard Mohamed V, Rabat", "0537445566", "dr.elmansouri@medirvd.ma", 350.0,
                "Lun - Jeu", "10:00", "16:00", "10 ans d'expérience", "4.8 ★ (95 avis)",
                "Experte en dermatologie esthétique, laser médical et traitements de la peau pour enfants et adultes."));

        listeMedecins.add(new Medecin(3, "Dr Youssef Alaoui", "Généraliste", "Cabinet Médical Alaoui",
                "12 Rue Allal Ben Abdellah, Fès", "0535778899", "dr.alaoui@medirvd.ma", 200.0,
                "Lun - Sam", "08:30", "18:00", "12 ans d'expérience", "4.7 ★ (150 avis)",
                "Médecin de famille passionné par la médecine préventive, la prise en charge globale et les soins continus."));

        listeMedecins.add(new Medecin(4, "Dr Nadia Karim", "Pédiatre", "Espace Santé Enfant",
                "88 Avenue des FAR, Marrakech", "0524332211", "dr.karim@medirvd.ma", 250.0,
                "Mar - Sam", "09:00", "15:30", "8 ans d'expérience", "4.9 ★ (210 avis)",
                "Spécialisée en pédiatrie générale, développement de l'enfant, nutrition infantile et suivi vaccinal."));

        listeMedecins.add(new Medecin(5, "Dr Omar Bennis", "Ophtalmologue", "Centre Vision Bennis",
                "15 Rue Ibn Sina, Agadir", "0528667788", "dr.bennis@medirvd.ma", 300.0,
                "Lun - Ven", "09:30", "17:30", "18 ans d'expérience", "4.8 ★ (88 avis)",
                "Chirurgien de la réfraction et spécialiste du traitement de la myopie, de la cataracte et des affections de la rétine."));

        listeMedecins.add(new Medecin(6, "Dr Salma Idrissi", "Dentiste", "Cabinet Dentaire Idrissi",
                "78 Avenue de France, Tangier", "0539113355", "dr.idrissi@medirvd.ma", 250.0,
                "Lun - Sam", "09:00", "17:00", "7 ans d'expérience", "4.9 ★ (130 avis)",
                "Soins dentaires complets, implantologie, blanchiment esthétique et orthodontie invisible."));

        listeMedecins.add(new Medecin(7, "Dr Mehdi Tazi", "Neurologue", "Centre de Neurologie Tazi",
                "30 Boulevard Zektouni, Casablanca", "0522998877", "dr.tazi@medirvd.ma", 400.0,
                "Mar - Ven", "10:00", "16:00", "20 ans d'expérience", "5.0 ★ (75 avis)",
                "Consultations spécialisées en neurologie, prise en charge des migraines chroniques et troubles du sommeil."));
    }

    public List<Medecin> getAllMedecins() {
        return new ArrayList<>(listeMedecins);
    }

    public Medecin getMedecinById(int id) {
        for (Medecin m : listeMedecins) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    public void updateMedecinInfo(int id, String nom, String specialite, String cabinet, String adresse, String telephone, double tarif) {
        Medecin m = getMedecinById(id);
        if (m != null) {
            m.setNom(nom);
            m.setSpecialite(specialite);
            m.setCabinet(cabinet);
            m.setAdresse(adresse);
            m.setTelephone(telephone);
            m.setTarif(tarif);
        }
    }

    public List<Medecin> searchMedecins(String query, String specialite) {
        List<Medecin> resultats = new ArrayList<>();
        String queryMin = (query != null) ? query.trim().toLowerCase() : "";
        boolean toutSpecialite = (specialite == null || specialite.equalsIgnoreCase("Toutes les spécialités") || specialite.isEmpty());

        for (Medecin m : listeMedecins) {
            boolean correspondNom = queryMin.isEmpty() || m.getNom().toLowerCase().contains(queryMin);
            boolean correspondSpecialite = toutSpecialite || m.getSpecialite().equalsIgnoreCase(specialite);

            if (correspondNom && correspondSpecialite) {
                resultats.add(m);
            }
        }
        return resultats;
    }

    public List<String> getSpecialites() {
        List<String> specialites = new ArrayList<>();
        specialites.add("Toutes les spécialités");

        for (Medecin m : listeMedecins) {
            if (!specialites.contains(m.getSpecialite())) {
                specialites.add(m.getSpecialite());
            }
        }
        return specialites;
    }
}