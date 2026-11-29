package com.medirvd;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilitaire de sécurisation et hachage des mots de passe (Étudiant 1).
 * Utilise l'algorithme SHA-256 standard pour éviter le stockage de mots de passe en clair.
 */
public class PasswordUtils {

    /**
     * Hache un mot de passe en clair en SHA-256 (hexadécimal).
     */
    public static String hashPassword(String password) {
        if (password == null) {
            return "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            // Fallback en cas d'erreur exceptionnelle
            return String.valueOf(password.hashCode());
        }
    }

    /**
     * Vérifie si un mot de passe en clair correspond à l'empreinte hachée stockée.
     */
    public static boolean verifyPassword(String rawPassword, String hashedPassword) {
        if (rawPassword == null || hashedPassword == null) {
            return false;
        }
        return hashPassword(rawPassword).equals(hashedPassword);
    }
}
