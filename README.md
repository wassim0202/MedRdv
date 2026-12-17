# MediRDV · Groupe 6

Application Android native du TP1 de développement mobile. Le projet utilise Java, des vues XML et SQLite. Les comptes et les réservations restent sur l’appareil qui les a créés. Utiliser des données fictives pour la démonstration.

## Démarrer

Ouvrir le dossier qui contient `settings.gradle.kts` dans Android Studio. Utiliser le SDK de compilation 34, un appareil Android API 24 ou plus et la variante debug. Lancer le module app ou installer le fichier MediRDV.apk fourni. La version de démonstration propose un sélecteur de compte sur l’écran de connexion. La variante release prévoit la configuration du personnel au premier démarrage.

| Espace de test | E-mail | Mot de passe |
|---|---|---|
| Patient | karim.tazi@email.com | password123 |
| Médecin | medecin@example.com | MedDemo01 |
| Secrétaire | secretariat@example.com | SecretDemo02 |

Ces identifiants concernent une base de démonstration neuve. Les identifiants personnalisés déjà présents restent inchangés lors des migrations. Pour observer une nouvelle inscription, ouvrir le compte secrétaire puis **Consulter SQLite → utilisateurs**. Dans Android Studio, utiliser **App Inspection → Database Inspector** sur le processus `com.medirvd`.

## Parcours et répartition du TP

| Lot prévu | Trois interfaces | Responsabilité |
|---|---|---|
| Étudiant 1 | Démarrage, connexion, inscription | Session et validation des comptes patients |
| Étudiant 2 | Accueil, annuaire, recherche et filtres | Catalogue, filtrage et navigation |
| Étudiant 3 | Détail médecin, prise de rendez-vous, confirmation | Disponibilités, insertion et récapitulatif |
| Étudiant 4 | Mes rendez-vous, profil, modification | Historique, édition, annulation et coordonnées |

Les 12 interfaces du parcours patient correspondent à 10 activités, à la recherche intégrée à la liste et au mode édition du formulaire. Les espaces professionnels sont des extensions du TP.

## Architecture et règles

- Les activités et adaptateurs pilotent les vues XML. Les menus contextuels sont définis dans `menu_accueil.xml` et `menu_popup_rdv.xml`.
- Les contrats `PatientDao`, `MedecinDao` et `RendezVousDao` définissent les accès aux données. DatabaseHelper implémente PatientDao. Les dépôts MedecinRepository et RendezVousRepository implémentent les deux autres contrats et utilisent le même DatabaseHelper.
- SQLite conserve les tables patients, medecins, personnel et rendez_vous dans `medirvd.db` version 5. La vue utilisateurs regroupe les comptes. Les clés étrangères lient chaque rendez-vous à un patient et à un médecin. Les dates sont des millisecondes depuis l’époque Unix. Pour les rendez-vous antérieurs à la version 5, la date de création inconnue reste nulle.
- SessionManager utilise SharedPreferences. Le compte patient historique utilise SHA-256 et le personnel PBKDF2-HMAC-SHA1 avec sel. Le hachage simple des mots de passe patients et les identifiants publics de démonstration limitent cette version à un usage pédagogique.
- L’application transmet `patientId`, `medecinId`, `rendezVousId` et `mode` (`create` ou `edit`). La création ouvre la confirmation relue en base. Une modification conserve le numéro, le patient et la date de création. Elle revient directement à la liste ou au planning appelant.
- Le formulaire propose des créneaux de 30 minutes. La transaction contrôle les horaires et les conflits avant écriture. Deux index uniques empêchent les réservations simultanées du médecin ou du patient. Un rendez-vous annulé reste consultable. Seuls les rendez-vous confirmés à venir sont modifiables.
- Pour le TP, les téléphones acceptés commencent par 05, 06 ou 07 et comportent dix chiffres. La forme internationale remplace le zéro par +212. Les espaces, points et tirets sont normalisés.

## Vérification sous Windows

Depuis la racine du projet, lancer les tests unitaires et la compilation avec `.\gradlew.bat testDebugUnitTest assembleDebug`. Avec un émulateur démarré, exécuter `.\gradlew.bat -PtestIsole connectedDebugAndroidTest`. La propriété testIsole sélectionne le paquet séparé `com.medirvd.validation` pour préserver les données de l’installation principale. Le parcours automatisé utilise WindowInspector et nécessite une API 29 ou supérieure. Sans cette propriété, le test de parcours est ignoré volontairement.

[Consulter les résultats et les captures](docs/VALIDATION.md)
