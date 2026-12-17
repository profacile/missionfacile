# PFD-79 — Exemple complet : profil entreprise et validation d’une offre

Cet exemple sert de référence au sprint 3. Lire une requête de bout en bout, puis adapter la démarche à son propre ticket. Carine reste responsable de comprendre, expliquer et faire relire sa livraison. Le ticket n’est pas automatiquement terminé parce qu’un corrigé existe.

## 1. Contrat HTTP

| Requête | Résultat | Autorisation |
| --- | --- | --- |
| `GET /api/entreprises/{id}` | 200, profil de l’entreprise | Entreprise propriétaire uniquement |
| `PATCH /api/entreprises/{id}` | 200, profil modifié | Entreprise propriétaire uniquement |
| `POST /api/offres/{id}/validation` | 200, offre publiée et identifiant du gestionnaire | Gestionnaire enregistré en base |

Pour le PATCH, seuls `nom`, `numeroTva` et `secteur` sont modifiables. Un champ absent ou `null` conserve sa valeur ; une chaîne blanche ou de plus de 255 caractères est refusée. `{}` est une opération sans changement. Les propriétés inconnues (`id`, `email`, `role`, etc.) sont refusées. Ce contrat est un PATCH JSON partiel spécifique, pas JSON Merge Patch.

L’identité provient du `sub` du JWT signé, qui contient ici l’email du compte. Aucun identifiant d’utilisateur ou rôle fourni dans le JSON n’est utilisé pour autoriser l’action. Le service vérifie le type de compte dans la base. Dans un futur contrat d’identité, un sujet immuable serait préférable ; le remplacer en coordination avec le ticket socle.

La validation accepte uniquement `EN_VALIDATION`, passe à `PUBLIEE` et enregistre le gestionnaire connecté. Deux validations concurrentes sont sérialisées par un verrou JPA dans la transaction ; la seconde constate l’état déjà publié. Le refus d’une offre et son motif restent à spécifier avec l’encadrant : aucun nouveau parcours de refus n’est inventé ici.

| Code | Exemple |
| --- | --- |
| 400 | Nom blanc, JSON invalide, champ inconnu, identifiant mal formé |
| 401 | JWT absent, invalide, expiré ou émis par un autre émetteur |
| 403 | Autre entreprise, compte absent ou compte du mauvais type |
| 404 | Offre inexistante demandée par un gestionnaire autorisé |
| 409 | TVA déjà utilisée ou offre hors de l’état `EN_VALIDATION` |

La consultation d’un profil tiers renvoie 403 sans révéler si l’identifiant existe. Les erreurs métier utilisent `application/problem+json`. Les réponses d’authentification 401 proviennent du filtre Spring Security.

## 2. Suivre une modification de profil

1. `EntrepriseController` reçoit le JSON et le `Principal` authentifié. `@Valid` vérifie les contraintes du DTO.
2. `EntrepriseMapper.toEntity` transforme `EntreprisePatchRequest` en modifications de profil ; le service contrôle le propriétaire puis applique les valeurs présentes.
3. `EntrepriseService.modifier` vérifie le propriétaire, l’unicité de la TVA et applique seulement les valeurs présentes.
4. Le repository sauvegarde et déclenche les contraintes SQL. `@Transactional` assure l’annulation de la modification si la sauvegarde échoue.
5. Le mapper construit `EntrepriseResponse`. Le mot de passe, l’email et les relations JPA n’y figurent pas.
6. Le contrôleur retourne la réponse JSON. `ApiExceptionHandler` traduit les exceptions métier en codes HTTP.

Le mapper ne consulte aucun repository. Le contrôleur ne contient aucune requête SQL et aucune règle de publication. Le DTO d’entrée est dans `rest.dto.request` ; les DTO de réponse restent dans `rest`. `domain` ne dépend jamais de `rest`.

## 3. Où lire le code

| Couche | Fichiers principaux |
| --- | --- |
| Domaine | `domain/service/EntrepriseService`, `domain/model/Entreprise`, `OffreValidationService` |
| Exceptions métier | `domain/exception/AccesInterditException`, `RessourceIntrouvableException`, `ConflitMetierException` |
| Entrée et sortie HTTP | `rest/dto/request/EntreprisePatchRequest`, `rest/dto/response/EntrepriseResponse`, `OffreValidationResponse` |
| Mapping | `rest/mapper/EntrepriseMapper`, `OffreValidationMapper` |
| Contrôleurs | `rest/controller/EntrepriseController`, `OffreValidationController` |
| Erreurs | `rest/error/ApiExceptionHandler` |
| Assemblage et sécurité | `bootstrap/config/ApiSecurityConfiguration` |

Ces chemins sont relatifs au package Java `be.profacile.missionfacile` de chaque module.

## 4. Prérequis repris pour rendre l’exemple exécutable

La branche de départ `develop` n’avait pas encore les entités et repositories du ticket PFD-58 de Carine. L’exemple complète `Utilisateur`, `Entreprise`, `Gestionnaire` et leurs repositories conformément au contrat du sprint 2. Il corrige également les noms et nullabilités SQL de `Offre` et `Competence`, et ajoute les accesseurs attendus par les fixtures existantes. Les tests du sprint 2 sont conservés sans modification.

Ce sont des prérequis explicitement inclus au corrigé, à comparer avec les éventuelles contributions ultérieures de Carine avant fusion. Les autres fonctionnalités des étudiants restent à réaliser.

## 5. Exécuter les tests

Installer un JDK 25. Maven est fourni par le wrapper ; le premier lancement télécharge les dépendances.

```powershell
$env:JAVA_HOME = 'C:\chemin\vers\jdk-25'
.\mvnw.cmd verify
```

Les tests HTTP créent une base H2 éphémère, leurs comptes fictifs, des clés RSA en mémoire et leurs JWT. Aucun serveur d’identité, compte réel ni secret partagé n’est nécessaire pour ces tests. Aucun jeton ni clé privée n’est commité.

| Suite | Ce qu’elle vérifie |
| --- | --- |
| Tests JPA du sprint 2 | Mapping, héritage, persistance, recherches, contraintes SQL |
| `EntrepriseServiceTest` | Propriété, modification partielle, normalisation, doublon TVA |
| `OffreValidationServiceTest` | Gestionnaire, publication, état incompatible, ressource absente |
| `EntrepriseMapperTest` | Champs de réponse, absence de secrets et réponse de validation |
| `Pfd79ApiTest` | Chaîne HTTP + JWT + services + vraie base H2 ; 200/400/401/403/404/409 et persistance |

Un test utile doit prouver un comportement observable. Exemple : après une tentative d’intrusion, vérifier que le nom de l’entreprise n’a pas changé en base, en plus de vérifier le code 403.

## 6. Démarrage hors des tests

L’exemple fournit la vérification des JWT par Spring Security Resource Server. Le login et l’émission de jetons sont désormais fournis par [le socle PFD-94](socle-PFD-94.md). Ne pas remplacer le filtre par `permitAll` pour réussir une démonstration.

Configurer les variables suivantes avec les valeurs fournies pour l’environnement du groupe :

```powershell
$env:DATABASE_URL = 'jdbc:postgresql://localhost:5432/missionfacile'
$env:DATABASE_USERNAME = 'votre_utilisateur'
$env:DATABASE_PASSWORD = 'votre_mot_de_passe_local'
$env:JWT_ISSUER_URI = 'https://votre-emetteur-jwt'
.\mvnw.cmd install -DskipTests
.\mvnw.cmd -pl bootstrap spring-boot:run
```

Le pilote PostgreSQL est fourni au runtime. Le schéma doit déjà être préparé et les comptes/offres présents : `ddl-auto=validate` ne crée pas ni ne réinitialise les tables. Les migrations Flyway, l’émission de jetons et le contrat d’identité sont décrits dans [le socle PFD-94](socle-PFD-94.md). Le profil de test configure H2 avec `create-drop` uniquement pour les tests.

Utiliser ensuite [les requêtes HTTP](exemple-PFD-79.http), en remplaçant les identifiants par ceux de la base et en fournissant des JWT du bon émetteur. Le fichier ne contient aucun secret.

## 7. Travail attendu des autres étudiants

Pour son propre ticket : décrire les endpoints et autorisations, créer les DTO, écrire le service, ajouter le mapper et le contrôleur, puis démontrer au moins un succès, une entrée invalide et un refus métier ou d’accès. Adapter les règles au scénario de son projet, sans copier aveuglément les noms de cet exemple.

Dans la pull request vers `develop`, indiquer les dépendances, le DTO de test, son résultat et un exemple de requête. Ne pas fusionner directement dans `main` ou `develop`.

Questions à savoir expliquer : pourquoi séparer DTO et entité ? Pourquoi un contrôle de rôle ne suffit-il pas pour le profil ? Pourquoi la contrainte unique SQL reste-t-elle nécessaire après le contrôle du service ? Pourquoi la publication utilise-t-elle une transaction et un verrou ?

## Actualisation PFD-94

Le login, le profil local H2/Flyway, les comptes fictifs et Swagger sont désormais fournis par [le socle PFD-94](socle-PFD-94.md). Ses instructions remplacent les anciennes indications signalant l’absence d’émission de jetons. Les contrôleurs d’Amandine restent dans PFD-80.
