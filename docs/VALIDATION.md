# Validation de MediRDV

Le parcours a été exécuté sur un émulateur Medium Phone Android API 37 avec SQLite, dans le paquet isolé com.medirvd.validation. Les données utilisées sont fictives.

## Résultats

- Six tests JVM réussis. Trois contrôlent les mots de passe et le modèle Patient, deux vérifient les téléphones et un est le test arithmétique fourni par le modèle Android.
- Deux tests Android réussis. ExampleInstrumentedTest vérifie le paquet. ParcoursTest pilote les vues Android, les dialogues et les menus. Le dernier passage a duré 54,315 secondes.
- Aucun plantage de cette application relevé dans le journal des erreurs fatales pendant la vérification finale.

| Étape | Vérification |
|---|---|
| Démarrage et inscription | Connexion sans session, refus du numéro 123, inscription valide, session ouverte |
| Accueil | Menu À propos, déconnexion confirmée, reconnexion avec le compte créé |
| Annuaire | État vide, effacement, recherche Benali combinée au filtre cardiologie, ouverture de la fiche |
| Réservation | Dimanche fermé, sélection du lundi à 10 h, motif, confirmation et relecture SQLite |
| Conflits | Rejet des doublons patient et médecin, date passée et horaire hors grille |
| Modification | Menu Modifier, mode edit, préremplissage, passage au mardi à 10 h 30, même identifiant et même date de création, une seule ligne |
| Historique | Retour direct à la liste actualisée, action Voir, annulation confirmée et impossibilité de modifier après annulation |
| Profil | Refus du téléphone vide, sauvegarde au format +212 et relecture du patient en base |
| Isolation | Déconnexion puis vérification que l’autre patient ne peut ni lire ni annuler la réservation |

Ce contrôle porte sur le parcours patient et sur un modèle d’émulateur. Les espaces professionnels ne font pas partie de ce dernier scénario. Les tests ne couvrent pas toutes les tailles d’écran et versions Android.

## Captures du parcours

| Connexion | Accueil | Annuaire filtré |
|---|---|---|
| ![Connexion](captures/01-connexion.png) | ![Accueil](captures/02-accueil.png) | ![Recherche](captures/03-recherche.png) |

| Fiche médecin | Réservation | Confirmation |
|---|---|---|
| ![Médecin](captures/04-medecin.png) | ![Réservation](captures/05-reservation.png) | ![Confirmation](captures/06-confirmation.png) |

| Modification | Liste actualisée | Profil |
|---|---|---|
| ![Modification](captures/07-modification.png) | ![Liste](captures/08-mes-rdv.png) | ![Profil](captures/09-profil.png) |
