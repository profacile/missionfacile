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
| `POST /api/offres` | PFD-80 | Amandine | PR ouverte, ajustements en cours |
| `POST /api/offres/{id}/soumission` | PFD-80 | Amandine | PR ouverte, ajustements en cours |
| `GET /api/offres` | PFD-80 | Amandine | PR ouverte, ajustements en cours |
| `GET /api/offres/{id}` | PFD-80 | Amandine | PR ouverte, ajustements en cours |
| `GET /api/competences` | PFD-80 | Amandine | PR ouverte, ajustements en cours |
| `GET /api/utilisateurs/me` (chemin non confirmé) | à compléter | à compléter | TODO |

## 2. Méthode de recette

La recette se fait d'abord par des tests HTTP automatisés : base H2, JWT signés en mémoire, sur le modèle de `Pfd79ApiTest`. La collection HTTP manuelle viendra quand PFD-94 sera livré.

`RecetteSprint3ApiTest` couvre déjà les étapes 3 et 5 à 8 du scénario, avec les refus 401, 403 et 409. L'intégration avec la branche PFD-80 a été vérifiée en local : 49 tests HTTP verts.

## 3. Scénario de bout en bout

Les requêtes des étapes 1 à 3 et 5 à 8 portent le jeton de leur acteur : `Authorization: Bearer <jeton>`. L'étape 4 (catalogue) est publique, elle est faite par PFD-80. Aucun jeton n'est enregistré dans le dépôt.

| Étape | Acteur | Requête | Code attendu | État actuel |
| --- | --- | --- | --- | --- |
| 0. Préparer les comptes et les compétences | Équipe | Aucune requête : données à insérer en base | Sans objet | Pas d'endpoint, méthode à définir (PFD-94) |
| 1. Créer une offre | Entreprise | `POST /api/offres` | 201, offre `BROUILLON` (code à confirmer) | PR PFD-80 |
| 2. Soumettre l'offre | Entreprise | `POST /api/offres/{offreId}/soumission` | 200, offre `EN_VALIDATION` (code à confirmer) | PR PFD-80 |
| 3. Valider l'offre | Gestionnaire | `POST /api/offres/{offreId}/validation` | 200, offre `PUBLIEE` | Dans `develop` |
| 4. Consulter les offres publiées (facultatif) | Consultant | `GET /api/offres` | 200 (code à confirmer) | PR PFD-80 |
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

Ces comptes sont prévus mais pas encore créés. L'email du compte doit être placé dans le champ `sub` du jeton.

| Compte | Email | Données fictives |
| --- | --- | --- |
| Consultant | `alex.dupont@example.invalid` | Alex Dupont, TJM 500, disponible le 4 janvier 2027 |
| Entreprise | `entreprise@example.invalid` | Entreprise Démo, TVA `TVA-RECETTE-1`, secteur IT |
| Deuxième entreprise | `autre@example.invalid` | Autre Démo, TVA `TVA-RECETTE-2`, secteur IT |
| Gestionnaire | `gestion@example.invalid` | Aucune donnée propre |

Aucun mot de passe réel. La colonne `mot_de_passe` est obligatoire : y mettre la valeur `HASH_FICTIF_NON_UTILISABLE`.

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
- [ ] Tests HTTP : à écrire
- [ ] Exemple `.http` : à écrire
- [ ] Explication préparée pour la démo

## 7. Points ouverts à trancher avec le responsable

| Point | Problème | Question |
| --- | --- | --- |
| Jetons (PFD-94) | Aucun login ni serveur d'émission de jetons. PFD-94 est pris en charge par le responsable, avec Bernard en binôme de validation | Le login, les comptes fictifs et le profil de démonstration restent à fournir : à quelle date ? |
| Tables (PFD-94) | Aucune migration ; l'application vérifie seulement le schéma (`ddl-auto=validate`). PFD-94 est pris en charge par le responsable, avec Bernard en binôme de validation | Les tables, les comptes fictifs et le profil de démonstration restent à fournir : à quelle date ? |
| Endpoint Utilisateur (`GET /api/utilisateurs/me`) | Seule la méthode de service est définie. La résolution du compte connecté (`UtilisateurService`) est à coordonner avec PFD-94 | Quel chemin et quel responsable ? |
| Catalogue | Confirmé public par le responsable. Le catalogue public (`GET /api/offres` et `GET /api/offres/{id}`) est fait par PFD-80. `GET /api/competences` est aussi ouvert sans jeton. Toutes les autres actions restent protégées | Le responsable confirme-t-il que `GET /api/competences` reste ouvert sans jeton ? |
| Erreurs 401 | Elles viennent de Spring Security et ne suivent pas le format `application/problem+json` des erreurs métier | Faut-il les aligner ? |
| Erreurs 500 | `Offre` lève `IllegalStateException` sur une transition interdite, et `ApiExceptionHandler` ne la traite pas | Les services vérifient-ils l'état avant (réponse 409), ou le gestionnaire d'erreurs traite-t-il cette exception ? |
