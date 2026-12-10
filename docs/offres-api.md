# Offres et compétences — contrat HTTP (S3-MIS-02)

Parcours UC1 côté entreprise : créer une offre en brouillon, la soumettre au gestionnaire, et catalogue public. La publication reste réservée au gestionnaire (`POST /api/offres/{id}/validation`, exemple PFD-79).

## Endpoints

| Requête | Succès | Autorisation |
| --- | --- | --- |
| `GET /api/competences?libelle=` | 200, référentiel trié, ou correspondance exacte (casse ignorée) | Public |
| `POST /api/offres` | 201 + `Location`, offre `BROUILLON` | Compte Entreprise (vérifié en base) |
| `GET /api/offres` | 200, offres `PUBLIEE` uniquement | Public |
| `GET /api/offres/{id}` | 200 si `PUBLIEE`, sinon 404 | Public |
| `POST /api/offres/{id}/soumission` | 200, `BROUILLON` → `EN_VALIDATION` | Entreprise propriétaire |

## Règles

- L'identité vient du `sub` du JWT (email). Le type de compte est vérifié en base ; aucun id, rôle, propriétaire, statut ou gestionnaire n'est lu dans le JSON. Une propriété inconnue (`statut`, `entrepriseId`, `gestionnaireId`…) est refusée en 400.
- Création : titre, description et lieu obligatoires ; `dureeJours` > 0 ; `tjmMax` ≥ 0 ; au moins une compétence ; une compétence inexistante renvoie 404 (même choix que PFD-81). Contrôlé par Bean Validation (`CreationOffreRequest`) puis à nouveau par `OffreServiceImpl`.
- Le gestionnaire n'est jamais fourni par le client : il reste vide à la création et à la soumission, puis il est enregistré côté serveur par la validation.
- Une offre non publiée demandée sur le détail public renvoie 404, comme une offre absente, pour ne pas révéler son existence.

## Codes de réponse

| Code | Cas |
| --- | --- |
| 400 | Champ manquant ou blanc, durée ≤ 0, TJM < 0, aucune compétence, propriété inconnue, JSON ou identifiant mal formé |
| 401 | JWT absent, invalide, expiré ou signé par une autre clé |
| 403 | Compte non Entreprise (création, soumission) ; soumission de l'offre d'une autre entreprise |
| 404 | Offre inexistante, ou non publiée sur le détail public ; compétence demandée inexistante |
| 409 | Soumission d'une offre qui n'est pas `BROUILLON` |

## Tests

| Suite | Module | Vérifie |
| --- | --- | --- |
| `OffreServiceExerciceTest`, `CompetenceServiceExerciceTest` | domain | Scénarios fournis (`-Pexercices-services`) |
| `OffreServiceTest` | domain | Refus complémentaires : rôle, durée/TJM, compétence inexistante (404), propriété, brouillon non public |
| `OffreMapperTest` | rest | Réponse sans données de compte, tri des compétences |
| `OffreApiTest` | bootstrap | Chaîne HTTP + JWT + H2 : 200/201/400/401/403/404/409 et état en base |

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd -Pexercices-services -pl domain test "-Dtest=OffreServiceExerciceTest,CompetenceServiceExerciceTest"
```

Exemples reproductibles : [offres-api.http](offres-api.http). Données et comptes fictifs uniquement.