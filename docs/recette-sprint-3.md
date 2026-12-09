# Recette du sprint 3 - MissionFacile (PFD-95)

Document de suivi de la recette du sprint 3. Mis à jour au fil des livraisons.

## 1. Endpoints du sprint 3

« Chemin non confirmé » signifie que le chemin est une proposition : il doit être validé avant d'être codé.

| Endpoint | Ticket | Responsable | État |
| --- | --- | --- | --- |
| `GET /api/entreprises/{id}` | PFD-79 | Responsable (exemple PFD-79) | Dans `develop` |
| `PATCH /api/entreprises/{id}` | PFD-79 | Responsable (exemple PFD-79) | Dans `develop` |
| `POST /api/offres/{id}/validation` | PFD-79 | Responsable (exemple PFD-79) | Dans `develop` |
| `GET /api/consultants/me` | PFD-81 | Bernard | PR #5, en attente de relecture |
| `PATCH /api/consultants/me` | PFD-81 | Bernard | PR #5, en attente de relecture |
| `POST /api/offres/{id}/candidatures` | PFD-81 | Bernard | PR #5, en attente de relecture |
| `GET /api/candidatures` | PFD-81 | Bernard | PR #5, en attente de relecture |
| `PATCH /api/candidatures/{id}/statut` | PFD-81 | Bernard | PR #5, en attente de relecture |
| `POST /api/offres` | à compléter | Amandine | TODO |
| `POST /api/offres/{id}/soumission` | à compléter | Amandine | TODO |
| `GET /api/offres` | à compléter | Amandine | TODO |
| `GET /api/offres/{id}` | à compléter | Amandine | TODO |
| `GET /api/competences` | à compléter | Amandine | TODO |
| `GET /api/utilisateurs/me` (chemin non confirmé) | à compléter | à compléter | TODO |

## 2. Scénario de bout en bout

Les requêtes des étapes 1 à 3 et 5 à 8 portent le jeton de leur acteur : `Authorization: Bearer <jeton>`. L'étape 4 (catalogue) sera publique une fois la sécurité adaptée. Aucun jeton n'est enregistré dans le dépôt.

| Étape | Acteur | Requête | Code attendu | État actuel |
| --- | --- | --- | --- | --- |
| 0. Préparer les comptes et les compétences | Équipe | Aucune requête : données à insérer en base | Sans objet | Pas d'endpoint, méthode à définir (PFD-94) |
| 1. Créer une offre | Entreprise | `POST /api/offres` | 201, offre `BROUILLON` (code à confirmer) | TODO |
| 2. Soumettre l'offre | Entreprise | `POST /api/offres/{offreId}/soumission` | 200, offre `EN_VALIDATION` (code à confirmer) | TODO |
| 3. Valider l'offre | Gestionnaire | `POST /api/offres/{offreId}/validation` | 200, offre `PUBLIEE` | Dans `develop` |
| 4. Consulter les offres publiées (facultatif) | Consultant | `GET /api/offres` | 200 (code à confirmer) | TODO |
| 5. Postuler | Consultant | `POST /api/offres/{offreId}/candidatures` | 201, candidature `RECUE` | PR #5 |
| 6. Voir les candidatures reçues | Entreprise | `GET /api/candidatures` | 200 | PR #5 |
| 7. Présélectionner | Entreprise | `PATCH /api/candidatures/{candidatureId}/statut` | 200, `PRESELECTIONNEE` | PR #5 |
| 8. Retenir | Entreprise | `PATCH /api/candidatures/{candidatureId}/statut` | 200, `RETENUE` | PR #5 |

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

Refus à montrer aussi :

| Cas | Code attendu |
| --- | --- |
| Requête sans jeton | 401 |
| La deuxième entreprise lit le profil de la première | 403 |
| La deuxième entreprise change le statut d'une candidature de la première | 403 |
| Une entreprise tente de valider une offre | 403 |
| Le consultant postule deux fois à la même offre | 409 |
| Passage direct de `RECUE` à `RETENUE` | 409 |

## 3. Comptes fictifs

Ces comptes sont prévus mais pas encore créés. L'email du compte doit être placé dans le champ `sub` du jeton.

| Compte | Email | Données fictives |
| --- | --- | --- |
| Consultant | `alex.dupont@example.invalid` | Alex Dupont, TJM 500, disponible le 4 janvier 2027 |
| Entreprise | `entreprise@example.invalid` | Entreprise Démo, TVA `TVA-RECETTE-1`, secteur IT |
| Deuxième entreprise | `autre@example.invalid` | Autre Démo, TVA `TVA-RECETTE-2`, secteur IT |
| Gestionnaire | `gestion@example.invalid` | Aucune donnée propre |

Aucun mot de passe réel. La colonne `mot_de_passe` est obligatoire : y mettre la valeur `HASH_FICTIF_NON_UTILISABLE`.

## 4. Calendrier

| Date | Jalon |
| --- | --- |
| Vendredi 11 décembre | Point d'étape |
| Mardi 15 au jeudi 17 décembre | Recette |
| Vendredi 18 décembre | Démo, chaque membre explique sa partie |

Livrables attendus le 18 décembre : collection de requêtes HTTP commune, scénario de bout en bout, `mvnw verify` vert, README avec le démarrage et les comptes fictifs, erreurs cohérentes, démo.

## 5. Liste de vérification par membre

### Carine - explication de l'exemple PFD-79

- [ ] Endpoints : `GET` et `PATCH /api/entreprises/{id}`, `POST /api/offres/{id}/validation`
- [ ] Tests HTTP : `Pfd79ApiTest` passe
- [ ] Exemple : [exemple-PFD-79.http](exemple-PFD-79.http) rejoué
- [ ] Explication préparée pour la démo

### Bernard - PFD-81 et PFD-95

- [ ] PR #5 relue et fusionnée dans `develop`
- [ ] Endpoints : `GET` et `PATCH /api/consultants/me`, `POST /api/offres/{id}/candidatures`, `GET /api/candidatures`, `PATCH /api/candidatures/{id}/statut`
- [ ] Tests HTTP : `Pfd81ApiTest` (dans la PR #5) passe
- [ ] Exemple : `docs/exemple-PFD-81.http` (dans la PR #5) rejoué
- [ ] Coordination : collection HTTP commune, scénario, README
- [ ] Explication préparée pour la démo

### Amandine - compétences et cycle de création des offres

- [ ] Endpoints : `GET /api/competences`, `POST /api/offres`, `GET /api/offres`, `GET /api/offres/{id}`, `POST /api/offres/{id}/soumission`
- [ ] Tests HTTP : à écrire
- [ ] Exemple `.http` : à écrire
- [ ] Explication préparée pour la démo

## 6. Points ouverts à trancher avec le responsable

| Point | Problème | Question |
| --- | --- | --- |
| Jetons (PFD-94) | Aucun login ni serveur d'émission de jetons | Comment obtenir un jeton pour la recette et la démo ? |
| Tables (PFD-94) | Aucune migration ; l'application vérifie seulement le schéma (`ddl-auto=validate`) | Qui crée les tables et les données de départ, et comment ? |
| Endpoint Utilisateur (`GET /api/utilisateurs/me`) | Seule la méthode de service est définie | Quel chemin et quel responsable ? |
| Catalogue | Confirmé public (ticket d'Amandine), mais tout `/api/**` exige un jeton | Qui adapte `ApiSecurityConfiguration` pour autoriser `GET /api/offres` et `GET /api/offres/{id}` sans jeton ? |
| Erreurs 401 | Elles viennent de Spring Security et ne suivent pas le format `application/problem+json` des erreurs métier | Faut-il les aligner ? |
| Erreurs 500 | `Offre` lève `IllegalStateException` sur une transition interdite, et `ApiExceptionHandler` ne la traite pas | Les services vérifient-ils l'état avant (réponse 409), ou le gestionnaire d'erreurs traite-t-il cette exception ? |
