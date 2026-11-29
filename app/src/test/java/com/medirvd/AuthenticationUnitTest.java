package com.medirvd;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests unitaires pour les fonctionnalités de l'Étudiant 1 (F1 Connexion & F2 Inscription).
 */
public class AuthenticationUnitTest {

    @Test
    public void testPasswordHashing() {
        String rawPassword = "MonMotDePasse123";
        String hash = PasswordUtils.hashPassword(rawPassword);

        assertNotNull(hash);
        assertNotEquals(rawPassword, hash);
        assertEquals(64, hash.length()); // SHA-256 hex string fait 64 caractères

        // Vérification de concordance
        assertTrue(PasswordUtils.verifyPassword(rawPassword, hash));
        assertFalse(PasswordUtils.verifyPassword("MauvaisMotDePasse", hash));
    }

    @Test
    public void testPatientModel() {
        Patient patient = new Patient(1, "El Fassi", "Mehdi", "mehdi.elfassi@email.com",
                PasswordUtils.hashPassword("secret123"), "0612345678");

        assertEquals(1, patient.getId());
        assertEquals("El Fassi", patient.getNom());
        assertEquals("Mehdi", patient.getPrenom());
        assertEquals("Mehdi El Fassi", patient.getNomComplet());
        assertEquals("mehdi.elfassi@email.com", patient.getEmail());
        assertEquals("0612345678", patient.getTelephone());
        assertTrue(PasswordUtils.verifyPassword("secret123", patient.getPasswordHash()));
    }

    @Test
    public void testPasswordMismatchDetection() {
        String pass1 = "password123";
        String pass2 = "password456";

        assertNotEquals(pass1, pass2);
        assertFalse(PasswordUtils.verifyPassword(pass1, PasswordUtils.hashPassword(pass2)));
    }
}
