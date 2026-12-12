# MissionFacile — Services corrigés et contrôleurs du sprint 3

## Parcours retenu

`JSON → @Valid Request DTO → Mapper REST → interface Service → ServiceImpl → Repository → base`

Retour : `entité chargée/sauvegardée → Mapper REST → Response DTO → JSON`.

Les entités, repositories et services appartiennent à **domain**. Les DTO, mappers, contrôleurs et erreurs HTTP appartiennent à **rest**. Le câblage Spring Boot, la sécurité JWT et les adaptateurs techniques sont dans **bootstrap**. Aucun DTO/command HTTP dans le domaine. Aucun EntityManager dans les services. Chaque implémentation reçoit ses repositories privés/final par constructeur.

Le mapper copie uniquement les champs de saisie autorisés. Les identifiants de relations sont passés séparément au service, qui charge les vraies références, contrôle l’acteur et fixe états/dates serveur. Il ne fait jamais un `save` aveugle de l’objet du JSON. Le contrôleur injecte une **interface** de service et le mapper, jamais un repository. Pour les actions simples (statut, note, code postal), il transmet des scalaires validés au service.

## Travail livré et travail à faire

Tous les contrats actuels de services sont implémentés. Les contrôleurs déjà présents sont conservés. Les dépendances HTTP/validation, la traduction des exceptions en 400/403/404/409 et le resource server JWT sont câblés. Le travail de développement restant du sprint consiste à brancher les **contrôleurs métier manquants**, puis écrire leurs tests HTTP avec succès, validation, absence de jeton, mauvais acteur et transitions interdites. Aucun contrôleur factice ne renvoie un succès artificiel.

Les routes ci-dessous sont le contrat proposé pour les contrôleurs **à écrire** ; elles ne sont pas toutes disponibles dès maintenant.

| Route | Service appelé | Acteur / réponse |
|---|---|---|
| GET /api/offres ; GET /api/offres/{id} | OffreService.rechercherPubliees / consulterPubliee | Public, publiées seulement |
| POST /api/offres ; POST /api/offres/{id}/soumission | OffreService.creer / soumettre | Entreprise propriétaire |
| GET /api/competences | CompetenceService.rechercher | Public |
| GET /api/mon-compte | UtilisateurService.consulterCompteConnecte | Compte connecté |
| Profils entreprise, validation d'offre, profil consultant, candidatures | Contrôleurs déjà présents et conservés | Leur recette HTTP reste active |

## Règles et limites du parcours

Les contributions de Carine et Bernard sont conservées : profils entreprise/consultant, validation des offres, dépôt/suivi/décision de candidature. Les offres sont créées BROUILLON, soumises par leur entreprise puis publiées par un gestionnaire. Les compétences sont de vraies références chargées par le service. Le catalogue ne révèle jamais les brouillons. Le verrou d’offre sérialise les dépôts pour empêcher les doublons consultant/offre ; les décisions sur les candidatures sont également verrouillées. Voir aussi [l’exemple PFD-79](exemple-PFD-79.md).

## Entrées et mappers

| DTO d’entrée | Mapper de ressource |
|---|---|
| `ModificationConsultantRequest` | `ConsultantMapper` |
| `EntreprisePatchRequest` | `EntrepriseMapper` |
| `CreationOffreRequest` | `OffreMapper` |

Les Response DTO sont dans `rest.dto.response`, avec des champs scalaires et des identifiants de relations. Aucune entité JPA ni hash ne doit être sérialisé par un contrôleur. Les mappers ne chargent pas eux-mêmes les relations ; les requêtes des services chargent les collections nécessaires. Ne pas réactiver Open Session in View pour contourner un chargement manquant.

Pour PATCH, null signifie **inchangé**. Formation et Adresse ont des primitives JPA : utiliser `toModifications(request)` puis passer les wrappers facultatifs séparément à la signature du service (`dureeHeures`, ou `surfaceM2`, `nbPieces`, `animaux`). Leurs valeurs absentes ne doivent pas devenir 0/false. Les identifiants, rôles, mots de passe et propriétaires ne font pas partie des modifications publiques.

## Écrire un contrôleur

1. Déclarer `@RestController` et `@RequestMapping`, injecter le service par son interface et son mapper par constructeur.
2. Pour une entrée JSON : `@Valid @RequestBody XxxRequest request`. Valider aussi les listes imbriquées (`@Valid`) et paramètres (`@Positive`, bornes de pagination).
3. Prendre l’email depuis le principal JWT (`Authentication.getName()`, subject configuré comme email), jamais depuis un champ JSON d’acteur. Les services relisent le type du compte en base.
4. Appeler `mapper.toEntity(request)` ou `toModifications(request)`, puis le service avec les identifiants séparés. Exemple conceptuel : `service.creer(mapper.toEntity(request), request.relationId(), authentication.getName())` ; adapter à la signature exacte ci-dessous.
5. Mapper le résultat en Response DTO. Répondre 201 + Location pour une création, 200 pour une lecture/modification/action. Les exceptions métier sont traduites par `ApiExceptionHandler` ; ne pas les avaler dans chaque contrôleur.
6. Ajouter les tests HTTP : entrée invalide → 400, anonyme privé → 401, acteur interdit → 403, absent → 404, conflit → 409, résultat sans entités/secret. Tester aussi le contenu réellement persisté.

## Vérification

Prérequis : Git, JDK 25, `JAVA_HOME` défini, réseau disponible pour la première résolution Maven. Le wrapper fournit Maven.

```powershell
git switch develop
git pull --ff-only origin develop
# Après fusion de cette PR uniquement ; avant, inspecter la branche profacile-correction.
.\mvnw.cmd clean install
.\mvnw.cmd -pl domain test
.\mvnw.cmd -pl rest -am test '-Dtest=*Mapper*Test,ContratsDtoTest,ArchitectureRestTest' '-Dsurefire.failIfNoSpecifiedTests=false'
.\mvnw.cmd -pl bootstrap -am test '-Dtest=ServicesParcoursTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

Sous Linux/macOS, remplacer `.\mvnw.cmd` par `sh mvnw`. Les options `-D` avec points sont citées pour PowerShell. Les tests de services portent encore certains noms `*ExerciceTest` pour garder la continuité avec les contrats étudiants ; **ils s’exécutent désormais tous par défaut**. Aucun profil n’est nécessaire pour les activer ; `-Pexercices-services` reste compatible.

Les tests utilisent H2 et des données fictives ; cela ne remplace pas une recette sur la base de déploiement. Les tests d’architecture empêchent les accès à la DB depuis les mappers/contrôleurs, les dépendances REST du domaine et les services sans interface. Les nouveaux parcours testent la persistance, les droits et les refus, pas seulement la compilation.

## Lancer l’application hors des tests

Consulter [le socle PFD-94](socle-PFD-94.md) pour le profil local ou la configuration explicite de la base, de JWT_ISSUER_URI et de JWT_SECRET (signature, issuer, audience et expiration vérifiés). Le subject du jeton correspond à l’email du compte existant en base. POST /api/auth/login et GET /api/auth/me sont livrés par PFD-94 ; aucune clé de production n’est embarquée. Les tests ont leur propre configuration, sans connexion à un émetteur réel.

MissionFacile conserve sa configuration de base externe : définir `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, disposer du schéma attendu (`ddl-auto=validate`) et de l’émetteur JWT. Les migrations et le login sont fournis par PFD-94 ; une recette sur la base de déploiement reste nécessaire.

## Signatures métier à appeler

### CandidatureService

```java
Candidature postuler(Long offreId, String message, String emailAuthentifie);
List<Candidature> rechercherAccessibles(String emailAuthentifie);
Candidature changerStatut(Long id, StatutCandidature cible, String emailAuthentifie);
```

### CompetenceService

```java
List<Competence> rechercher(String libelle);
```

### ConsultantService

```java
Consultant consulterMonProfil(String emailAuthentifie);
Consultant modifierMonProfil(Consultant donnees, Set<Long> competenceIds, String emailAuthentifie);
```

### EntrepriseService

```java
Entreprise consulter(Long id, String emailAuthentifie);
Entreprise modifier(Long id, String emailAuthentifie, Entreprise donnees);
```

### GestionnaireService

```java
Offre validerOffre(Long offreId, String emailAuthentifie);
```

### OffreService

```java
Offre creer(Offre donnees, Set<Long> competenceIds, String emailAuthentifie);
Offre consulterPubliee(Long id);
Offre soumettre(Long id, String emailAuthentifie);
```

### OffreValidationService

```java
Offre valider(Long id, String emailAuthentifie);
```

### UtilisateurService

```java
Utilisateur consulterCompteConnecte(String emailAuthentifie);
```

## Actualisation PFD-94

Le login, le profil local H2/Flyway, les comptes fictifs et Swagger sont désormais fournis par [le socle PFD-94](socle-PFD-94.md). Ses instructions remplacent les anciennes indications signalant l’absence d’émission de jetons. Les contrôleurs d’Amandine restent dans PFD-80.
