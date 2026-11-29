package com.medirvd;

import java.io.Serializable;

/**
 * Modèle de données Patient (Étudiant 1 - F1 Authentification & F2 Inscription / F8 Profil).
 * Représente un compte utilisateur patient dans MediRDV.
 */
public class Patient implements Serializable {

    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String passwordHash;
    private String telephone;
    private String adresse;
    private String dateNaissance;
    private String groupeSanguin;
    private String cin;

    // Constructeur vide
    public Patient() {
    }

    // Constructeur complet
    public Patient(int id, String nom, String prenom, String email, String passwordHash,
                   String telephone, String adresse, String dateNaissance, String groupeSanguin, String cin) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.passwordHash = passwordHash;
        this.telephone = telephone;
        this.adresse = adresse;
        this.dateNaissance = dateNaissance;
        this.groupeSanguin = groupeSanguin;
        this.cin = cin;
    }

    // Constructeur pour l'inscription (sans profil détaillé initial)
    public Patient(String nom, String prenom, String email, String passwordHash, String telephone) {
        this(0, nom, prenom, email, passwordHash, telephone, "", "", "", "");
    }

    // Constructeur avec ID (sans profil détaillé)
    public Patient(int id, String nom, String prenom, String email, String passwordHash, String telephone) {
        this(id, nom, prenom, email, passwordHash, telephone, "", "", "", "");
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(String dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getGroupeSanguin() {
        return groupeSanguin;
    }

    public void setGroupeSanguin(String groupeSanguin) {
        this.groupeSanguin = groupeSanguin;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    @Override
    public String toString() {
        return "Patient{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", telephone='" + telephone + '\'' +
                '}';
    }
}
