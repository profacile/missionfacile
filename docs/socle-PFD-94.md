# PFD-94 — Démarrage, connexion JWT et Swagger

## Décisions pour la recette de Bernard

- `GET /api/competences`, `GET /api/offres` et `GET /api/offres/{id}` sont publics. Les contrôleurs restent à Amandine (PFD-80, PR #9). Une autorisation publique ne crée pas une route absente : avant fusion de PFD-80, ces routes peuvent répondre 404.
- `POST /api/auth/login` et `GET /api/auth/me` sont livrés par le socle PFD-94. Ce dernier remplace le chemin Utilisateur qui n’était encore qu’une proposition ; aucun deuxième contrôleur de profil n’est nécessaire.
- Les règles de rôle/propriété sont vérifiées dans les services à partir du compte en base. Les rôles ne sont pas choisis dans le JSON du login.
- La PR de recette #10 de Bernard couvre les contrôleurs déjà présents ; les étapes création/soumission doivent être ajoutées à sa recette après intégration du travail d’Amandine.

## Démarrer la démonstration locale

Prérequis : JDK 25, JAVA_HOME, Maven Wrapper et Git. Depuis la racine du dépôt :

```powershell
.\mvnw.cmd clean install
$env:MISSIONFACILE_DEMO_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Mot de passe fictif de demo (12 a 72 octets)' -AsSecureString)).Password
.\mvnw.cmd -pl bootstrap spring-boot:run '-Dspring-boot.run.profiles=local'
```

Aucune variable DATABASE ou JWT n’est nécessaire avec ce profil. Le serveur écoute sur `127.0.0.1:8080`. H2 est éphémère, Flyway crée le schéma versionné et Hibernate le valide (`validate`, jamais `create-drop`). Les quatre comptes fictifs sont créés par un service transactionnel, avec le mot de passe fourni, haché par BCrypt. L’initialisation est idempotente et ne réinitialise pas un compte existant.

| Rôle | Email |
|---|---|
| Entreprise | entreprise@example.invalid |
| Autre entreprise | autre@example.invalid |
| Consultant | alex.dupont@example.invalid |
| Gestionnaire | gestion@example.invalid |

Une compétence Java et une offre fictive EN_VALIDATION sont disponibles pour commencer la recette par la validation du gestionnaire. Aucun compte réel, compte administrateur auto-inscrit, clé ou mot de passe exploitable n’est committé.

La clé de signature locale est générée en mémoire à chaque démarrage : les anciens jetons cessent alors d’être valides. Les jetons durent 15 minutes ; il suffit de se reconnecter. Ce sont de **vrais JWT signés** : même en local, signature, expiration, issuer et audience sont contrôlés. L’issuer `http://localhost:8080` est un identifiant du serveur émetteur ; aucun faux fournisseur OAuth à contacter n’est nécessaire.

Dans IntelliJ, sélectionner le profil Spring `local` et définir `MISSIONFACILE_DEMO_PASSWORD` dans la configuration d’exécution personnelle. Ne pas partager le mot de passe dans Teams ou Git.

## Se connecter et tester

Dans une autre fenêtre PowerShell, redemander le même mot de passe puis :

```powershell
$motDePasse = [System.Net.NetworkCredential]::new('', (Read-Host 'Mot de passe fictif de demo' -AsSecureString)).Password
$body = @{ email = 'entreprise@example.invalid'; motDePasse = $motDePasse } | ConvertTo-Json
$connexion = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/auth/login' -ContentType 'application/json' -Body $body
$headers = @{ Authorization = "Bearer $($connexion.accessToken)" }
Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/me' -Headers $headers
```

`/login` répond 200 avec `accessToken`, `tokenType=Bearer` et `expiresIn=900`. `/me` répond avec id, email et rôle, sans hash. Les réponses d’authentification portent `Cache-Control: no-store`. Les mots de passe absents/invalides et les comptes inconnus ont la même erreur générique 401 ; les entrées mal formées sont des 400.

Le fichier [socle-PFD-94.http](socle-PFD-94.http) fournit les connexions par rôle. Renseigner `motDePasseDemo` dans un environnement HTTP **privé**, par exemple `http-client.private.env.json` d’IntelliJ (ignoré par Git), jamais dans le fichier partagé. Les scripts de réponse stockent les jetons seulement dans le client HTTP.

## Swagger UI pour la démo

Avec le profil local : ouvrir http://localhost:8080/swagger-ui/index.html. Le JSON OpenAPI est sur `/v3/api-docs`. Exécuter `/api/auth/login`, copier uniquement la valeur `accessToken`, cliquer **Authorize**, puis coller le jeton sans le préfixe Bearer. Les actions privées gardent leur authentification ; Swagger n’ouvre pas l’API métier. L’autorisation n’est pas persistée dans le navigateur.

Swagger montre uniquement les contrôleurs présents dans la branche exécutée. Les routes d’Amandine apparaîtront après intégration de PFD-80 ; aucun faux contrôleur n’est ajouté pour les afficher. Les routes publiques sont décrites sans exigence Bearer. Swagger et OpenAPI sont désactivés hors du profil local par défaut.

Dépendance : springdoc-openapi 3.2.1, compatible avec Spring Boot 4.1 selon la [matrice officielle](https://springdoc.org/#what-is-the-compatibility-matrix-of-springdoc-openapi-with-spring-boot).

## Comprendre 401, 403 et 404

| Situation | Réponse |
|---|---|
| Route privée sans jeton ou jeton invalide | 401, application/problem+json, WWW-Authenticate: Bearer |
| Compte authentifié sans le droit métier / mauvais propriétaire | 403, application/problem+json |
| Ressource métier absente pour un acteur autorisé | 404 |
| Route inconnue avec un jeton valide | 404 |
| Route inconnue non publique sans jeton | 401 : le filtre d’authentification intervient avant MVC |
| Route publique non encore implémentée | 404, sans demander un jeton |
| Transition interdite ou doublon | 409 |

Le `denyAll()` final transformait également certaines routes inconnues authentifiées en 403. Il est remplacé par une exigence d’authentification ; le dispatch d’erreur est autorisé pour conserver le code initial. Cela permet à MVC de produire 404 après authentification sans `permitAll()` global. Un 401 anonyme sur une route non publique n’est donc pas un défaut à contourner. Les services contrôlent les états avant d’appeler les transitions du modèle : il n’y a pas de conversion générale d’IllegalStateException en 409 qui masquerait des bugs internes.

## Hors démonstration

Sans profil local : fournir `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_ISSUER_URI` (identifiant d’issuer de cette application), `JWT_AUDIENCE` si différent de `missionfacile-api`, et `JWT_SECRET` (au moins 32 octets aléatoires, injectés hors Git). Le backend émet et vérifie ses jetons HS256 ; ce mode ne réutilise pas arbitrairement la clé d’un fournisseur OAuth externe. Un raccordement à un IdP externe nécessiterait un contrat d’authentification distinct.

Flyway migre une base vide, puis Hibernate valide le schéma. Les données de démonstration et la clé aléatoire locale ne sont jamais activées dans ce mode. Une base existante non suivie par Flyway doit être examinée et reprise explicitement : pas de suppression, baseline automatique ou réinitialisation de comptes. La migration a été testée sur H2 ; une recette sur PostgreSQL reste requise avant déploiement.

## Vérification

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd -pl bootstrap -am test '-Dtest=Pfd94SocleApiTest,ContratRoutesPubliquesTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

Les tests PFD-94 utilisent un mot de passe et une clé éphémères, une vraie connexion et le vrai décodeur JWT, le schéma Flyway, les comptes de démonstration, les refus signature/issuer/audience/expiration/claims manquants, les droits et Swagger. La sonde de visibilité publique est un contrôleur de test uniquement ; elle ne remplace pas le travail PFD-80. Les tests JWT RS256 historiques gardent leur configuration de test dédiée, sans affaiblir le décodeur réel.
