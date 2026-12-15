# MissionFacile — PROFACILE SRL

Backend pédagogique Java 25, Spring Boot et Maven Wrapper. Entités JPA, repositories, interfaces de services et implémentations transactionnelles sont corrigés. Les DTO et mappers HTTP sont dans `rest`, les services dans `domain`.

Lire [le guide services, routes et tests du sprint 3](docs/services-sprint-3.md) pour les règles métier, les contrôleurs restants, les prérequis et les limites. [Analyse JPA et UML du sprint 2](docs/sprint-2.md).

```text
domain/model             entités et énumérations JPA
domain/repository        interactions DB Spring Data
domain/service           interfaces métier
domain/service/impl      services transactionnels complets
rest/dto/request         entrées HTTP validées
rest/dto/response        sorties explicites sans entités JPA
rest/mapper              conversions DTO / entité
rest/controller          contrôleurs métier PFD-79/80/81 et authentification
bootstrap                démarrage HTTP, JWT et adaptateurs techniques
```

## Vérifier

Installer JDK 25 et définir `JAVA_HOME`, puis :

```powershell
.\mvnw.cmd clean install
```

Tous les tests du socle et des services sont exécutés par défaut. Les anciens `*ExerciceTest` restent des contrats de régression actifs. Sous Linux/macOS : `sh mvnw clean install`.

## Continuer le sprint

Les contrôleurs du périmètre PFD-79/80/81 sont intégrés dans cette branche, avec leur recette HTTP. Ne pas injecter les repositories dans un contrôleur ou un mapper. Les règles et transitions sont déjà vérifiées dans les services. Le [guide](docs/services-sprint-3.md) donne les signatures et routes attendues.

## Démarrage local et connexion — PFD-94

Le [guide du socle PFD-94](docs/socle-PFD-94.md) fournit le démarrage H2/Flyway, les comptes fictifs, le login JWT et Swagger UI.

```powershell
$env:MISSIONFACILE_DEMO_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Mot de passe fictif de demo (12 a 72 octets)' -AsSecureString)).Password
.\mvnw.cmd -pl bootstrap spring-boot:run '-Dspring-boot.run.profiles=local'
```

Lancer d’abord `clean install`. Puis ouvrir http://localhost:8080/swagger-ui/index.html. Les routes privées demandent un jeton obtenu par `POST /api/auth/login` ; `GET /api/auth/me` donne l’identité. Le profil local génère une clé temporaire et des comptes fictifs avec mots de passe hachés. Aucun fournisseur JWT fictif distant n’est nécessaire.

Pour le déploiement hors profil local, les clés/secrets et la base sont configurés explicitement : voir le même guide. Les tests autonomes ne nécessitent aucune donnée ou clé réelle. Le 401 d’une route non publique sans jeton intervient avant le routage MVC ; une route inconnue authentifiée retourne 404.

Les contrôleurs d’Amandine (PFD-80, PR #9) sont raccordés au socle dans cette branche. Leurs accès GET sont publics ; la recette commune couvre maintenant création, soumission, validation et candidature.

Les contrôleurs de Carine et Bernard sont conservés et testés. Voir [l’exemple PFD-79](docs/exemple-PFD-79.md).

## Recette du sprint 3

- Scénario et checklist : [docs/recette-sprint-3.md](docs/recette-sprint-3.md)
- Collection HTTP commune : [docs/recette-sprint-3.http](docs/recette-sprint-3.http) (remplacer les jetons localement, ne jamais les committer)
- Test de bout en bout : `RecetteSprint3ApiTest`, lancé avec `.\mvnw.cmd clean verify`

Codes d'erreur communs :

| Code | Signification |
|---|---|
| 400 | Données invalides |
| 401 | Pas de jeton ou jeton invalide |
| 403 | Compte connecté, mais action interdite pour ce rôle ou ce propriétaire |
| 404 | Ressource introuvable |
| 409 | Conflit métier (doublon, transition de statut interdite) |

## Comptes de test

Les quatre comptes fictifs sont fournis par le profil local ; voir [le guide PFD-94](docs/socle-PFD-94.md). Le mot de passe est saisi localement, jamais committé.

## Préproduction et exploitation

Voir [la configuration de production](docs/production.md) : PostgreSQL/Flyway, identité, secrets, santé, CORS, image et recette. Le mode local reste réservé aux données fictives.
