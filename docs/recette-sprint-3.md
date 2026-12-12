# Recette du sprint 3 - MissionFacile (PFD-95)

Document de suivi de la recette du sprint 3. Mis à jour au fil des livraisons.

## 1. Endpoints du sprint 3

« Chemin non confirmé » signifie que le chemin est une proposition : il doit être validé avant d'être codé.

| Endpoint | Ticket | Responsable | État |
| --- | --- | --- | --- |
| `GET /api/entreprises/{id}` | PFD-79 | Responsable (exemple PFD-79) | Dans `develop` |
| `PATCH /api/entreprises/{id}` | PFD-79 | Responsable (exemple PFD-79) | Dans `develop` |
| `POST /api/offres/{id}/validation` | PFD-79 | Responsable (exemple PFD-79) | Dans `develop` |
| `GET /api/consultants/me` | PFD-81 | Bernard | Dans `develop` |
| `PATCH /api/consultants/me` | PFD-81 | Bernard | Dans `develop` |
| `POST /api/offres/{id}/candidatures` | PFD-81 | Bernard | Dans `develop` |
| `GET /api/candidatures` | PFD-81 | Bernard | Dans `develop` |
| `PATCH /api/candidatures/{id}/statut` | PFD-81 | Bernard | Dans `develop` |
| `POST /api/offres` | PFD-80 | Amandine | Livré dans cette branche corrigée (PR #9) |
| `POST /api/offres/{id}/soumission` | PFD-80 | Amandine | Livré dans cette branche corrigée (PR #9) |
| `GET /api/offres` | PFD-80 | Amandine | Livré dans cette branche corrigée (PR #9) |
| `GET /api/offres/{id}` | PFD-80 | Amandine | Livré dans cette branche corrigée (PR #9) |
| `GET /api/competences` | PFD-80 | Amandine | Livré dans cette branche corrigée (PR #9) |
| `POST /api/auth/login` ; `GET /api/auth/me` | PFD-94 | Encadrant, validation avec Bernard | Livré dans cette branche |

## 2. Méthode de recette

La recette se fait d'abord par des tests HTTP automatisés : base H2, JWT signés en mémoire, sur le modèle de `Pfd79ApiTest`. La collection HTTP manuelle est utilisable avec le [profil local et les connexions PFD-94](socle-PFD-94.md).

`RecetteSprint3ApiTest` couvre désormais la création et la soumission par HTTP, puis la validation et la candidature avec les refus métier. `Pfd94SocleApiTest` ajoute le même parcours avec de vraies connexions du profil local (sans décodeur JWT de test) et la soumission concurrente.

## 3. Scénario de bout en bout

Les requêtes des étapes 1 à 3 et 5 à 8 portent le jeton de leur acteur : `Authorization: Bearer <jeton>`. L'étape 4 (catalogue) est publique, elle est faite par PFD-80. Aucun jeton n'est enregistré dans le dépôt.

| Étape | Acteur | Requête | Code attendu | État actuel |
| --- | --- | --- | --- | --- |
| 0. Préparer les comptes et se connecter | Équipe | Profil local, puis POST /api/auth/login par rôle | 200 + JWT | PFD-94 de cette branche |
| 1. Créer une offre | Entreprise | `POST /api/offres` | 201, offre `BROUILLON` | PFD-80 dans cette branche |
| 2. Soumettre l'offre | Entreprise | `POST /api/offres/{offreId}/soumission` | 200, offre `EN_VALIDATION` | PFD-80 dans cette branche |
| 3. Valider l'offre | Gestionnaire | `POST /api/offres/{offreId}/validation` | 200, offre `PUBLIEE` | Dans `develop` |
| 4. Consulter les offres publiées (facultatif) | Consultant | `GET /api/offres` | 200 | PFD-80 dans cette branche |
| 5. Postuler | Consultant | `POST /api/offres/{offreId}/candidatures` | 201, candidature `RECUE` | Dans `develop` |
| 6. Voir les candidatures reçues | Entreprise | `GET /api/candidatures` | 200 | Dans `develop` |
| 7. Présélectionner | Entreprise | `PATCH /api/candidatures/{candidatureId}/statut` | 200, `PRESELECTIONNEE` | Dans `develop` |
| 8. Retenir | Entreprise | `PATCH /api/candidatures/{candidatureId}/statut` | 200, `RETENUE` | Dans `develop` |

Corps des requêtes (données fictives) :

Étape 1, avec des identifiants de compétences présents en base :

```json
{
  "titre": "Mission Java fictive",
  "description": "Mission de recette",
  "lieu": "Bruxelles",
  "dureeJours": 20,
  "tjmMax": 600.00,
  "competenceIds": [1]
}
```

Étape 5 :

```json
{"message": "Disponible en janvier, expérience Spring Boot."}
```

Étape 7, puis étape 8 :

```json
{"statut": "PRESELECTIONNEE"}
```

```json
{"statut": "RETENUE"}
```

Solution de repli si les étapes 1 et 2 ne sont pas prêtes : insérer en base une offre `EN_VALIDATION` et commencer à l'étape 3.

Les refus à couvrir sont au minimum : non connecté (401), mauvais propriétaire (403), transition d'état interdite (409). Exemples à montrer :

| Cas | Code attendu |
| --- | --- |
| Requête sans jeton | 401 |
| La deuxième entreprise lit le profil de la première | 403 |
| La deuxième entreprise change le statut d'une candidature de la première | 403 |
| Une entreprise tente de valider une offre | 403 |
| Le consultant postule deux fois à la même offre | 409 |
| Passage direct de `RECUE` à `RETENUE` | 409 |

## 4. Comptes fictifs

Ces comptes sont créés par le profil local. Le login place lui-même l’email du compte dans le champ `sub` du jeton ; ne pas fabriquer les jetons à la main.

| Compte | Email | Données fictives |
| --- | --- | --- |
| Consultant | `alex.dupont@example.invalid` | Alex Dupont, TJM 500, disponible le 4 janvier 2027 |
| Entreprise | `entreprise@example.invalid` | Entreprise Démo, TVA `TVA-RECETTE-1`, secteur IT |
| Deuxième entreprise | `autre@example.invalid` | Autre Démo, TVA `TVA-RECETTE-2`, secteur IT |
| Gestionnaire | `gestion@example.invalid` | Aucune donnée propre |

Le mot de passe fictif est saisi via MISSIONFACILE_DEMO_PASSWORD et haché par BCrypt lors de l’initialisation. Ne pas insérer HASH_FICTIF_NON_UTILISABLE pour la recette manuelle : cette valeur ne permet pas une connexion.

## 5. Calendrier

| Date | Jalon |
| --- | --- |
| Vendredi 11 décembre | Point d'étape |
| Mardi 15 au jeudi 17 décembre | Recette |
| Vendredi 18 décembre | Démo, chaque membre explique sa partie |

Livrables attendus le 18 décembre : collection de requêtes HTTP commune, scénario de bout en bout, `mvnw verify` vert, README avec le démarrage et les comptes fictifs, erreurs cohérentes, démo.

## 6. Liste de vérification par membre

### Carine - explication de l'exemple PFD-79

- [ ] Endpoints : `GET` et `PATCH /api/entreprises/{id}`, `POST /api/offres/{id}/validation`
- [ ] Tests HTTP : `Pfd79ApiTest` passe
- [ ] Exemple : [exemple-PFD-79.http](exemple-PFD-79.http) rejoué
- [ ] Explication préparée pour la démo

### Bernard - PFD-81 et PFD-95

- [x] PR #5 relue et fusionnée dans `develop`
- [x] Endpoints : `GET` et `PATCH /api/consultants/me`, `POST /api/offres/{id}/candidatures`, `GET /api/candidatures`, `PATCH /api/candidatures/{id}/statut`
- [x] Tests HTTP : `Pfd81ApiTest` passe
- [ ] Exemple : `docs/exemple-PFD-81.http` rejoué
- [ ] Coordination : collection HTTP commune, scénario, README
- [ ] Explication préparée pour la démo

### Amandine - compétences et cycle de création des offres

- [ ] Endpoints : `GET /api/competences`, `POST /api/offres`, `GET /api/offres`, `GET /api/offres/{id}`, `POST /api/offres/{id}/soumission`
- [x] Tests HTTP : OffreApiTest et parcours complet avec PFD-94
- [x] Exemple `.http` : offres-api.http et collection commune
- [ ] Explication préparée pour la démo

## 7. Décisions vérifiées avec PFD-94

| Point | Décision |
|---|---|
| Login et comptes | Livrés dans cette branche : POST /api/auth/login, quatre comptes fictifs avec mots de passe hachés ; Bernard garde la validation en binôme |
| Tables | Flyway V1 sur base vide, Hibernate validate ; profil H2 local éphémère, sans SQL manuel |
| Identité connectée | GET /api/auth/me ; le chemin /api/utilisateurs/me n’est plus à implémenter |
| Compétences et catalogue | GET /api/competences, /api/offres et /api/offres/{id} restent publics. Contrôleurs PFD-80 à Amandine, livrés dans cette branche, à fusionner avec la PR #9 |
| Erreurs 401/403 | Format application/problem+json ; aucune ouverture globale des routes privées |
| Route inexistante | Avec jeton valide : 404. Sans jeton sur une route non publique : 401 avant le routage MVC ; ce comportement est testé |
| Transitions interdites | Les services vérifient l’état et renvoient ConflitMetierException (409). Pas de conversion générale d’IllegalStateException qui masquerait d’autres bugs |
| Swagger | Activé dans le profil local, bouton Authorize avec un JWT de login ; seules les routes réellement présentes sont affichées |

La recette de Bernard conserve ses sept scénarios. Les étapes création et soumission par HTTP sont maintenant testées au début du scénario ; rejouer [la collection commune](recette-sprint-3.http). Les connexions par rôle sont dans [socle-PFD-94.http](socle-PFD-94.http). La mise à jour des contrôleurs PFD-80 reste à Amandine.
