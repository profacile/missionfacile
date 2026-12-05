# PFD-81 — Scénarios : profil consultant et candidatures

Document de contrat (pas d'implémentation de contrôleur à ce stade). Les codes HTTP ci-dessous correspondent au comportement prévu une fois le socle HTTP/JWT disponible. Les données d'exemple sont fictives.

## Règles générales

- Une candidature n'est possible que sur une offre au statut `PUBLIEE`. Sinon → 409 (`ConflitMetierException`).
- Une candidature en doublon pour le couple (offre, consultant) → 409 (`ConflitMetierException`), appuyé par la contrainte unique SQL sur `(offre_id, consultant_id)`.
- Le statut initial d'une candidature créée est toujours `RECUE`. Ce champ n'est jamais lu depuis la requête.
- Un consultant ne voit que ses propres candidatures (`GET /api/candidatures`). Une entreprise ne voit que les candidatures reçues sur ses propres offres.
- Aucun refus automatique des autres candidats lors d'une sélection : cette règle n'est pas validée (docs/sprint-2.md indique qu'elle « reste à confirmer »).

### Tableau des transitions (`StatutCandidature.peutPasserA`)

| De \ Vers | RECUE | PRESELECTIONNEE | RETENUE | REFUSEE |
| --- | --- | --- | --- | --- |
| RECUE | — | Oui | Non | Oui |
| PRESELECTIONNEE | Non | — | Oui | Oui |
| RETENUE | Non | Non | — | Non |
| REFUSEE | Non | Non | Non | — |

RETENUE et REFUSEE sont des états finaux. Toute transition hors tableau → 409 (`ConflitMetierException`).

---

## GET /api/consultants/me

- **Rôle requis** : CONSULTANT.
- **Contrôle de propriété** : aucun paramètre d'identifiant dans l'URL ; le consultant est déduit du token. Il ne peut lire que son propre profil.
- **200 Succès** : `ConsultantResponse` du consultant authentifié.
- **400 Entrée invalide** : non applicable (pas de corps de requête).
- **401 Non authentifié** : token absent, expiré ou invalide.
- **403 Mauvais rôle** : le token identifie une Entreprise ou un Gestionnaire, ou le compte n'a pas de profil consultant (`AccesInterditException`).
- **404 Ressource absente** : non applicable.
- **409 Conflit** : non applicable.

### Exemple de réponse (200)

```json
{
  "id": 42,
  "email": "alex.dupont@example.invalid",
  "nom": "Dupont",
  "prenom": "Alex",
  "tjm": 500.00,
  "disponibleLe": "2027-01-04",
  "competences": ["Java", "Spring Boot"]
}
```

---

## PATCH /api/consultants/me

- **Rôle requis** : CONSULTANT.
- **DTO d'entrée** : `ModificationConsultantRequest` (nom, prenom, tjm, disponibleLe, competenceIds).
- **Contrôle de propriété** : modifie uniquement le consultant du token ; aucun identifiant externe accepté.
- **200 Succès** : `ConsultantResponse` mis à jour. Les champs absents de la requête conservent leur valeur actuelle (sémantique PATCH).
- **400 Entrée invalide** : un champ fourni est syntaxiquement ou sémantiquement invalide (ex. `tjm` négatif) → `IllegalArgumentException`.
- **401 Non authentifié** : token absent, expiré ou invalide.
- **403 Mauvais rôle** : appelant non CONSULTANT, ou le compte n'a pas de profil consultant (`AccesInterditException`).
- **404 Ressource absente** : compétence référencée introuvable (`RessourceIntrouvableException`).
- **409 Conflit** : non applicable pour ce sprint.

### Exemple de requête

```json
{
  "tjm": 550.00,
  "disponibleLe": "2027-02-01"
}
```

`nom` et `prenom` sont omis ici et restent inchangés.

---

## POST /api/offres/{id}/candidatures

- **Rôle requis** : CONSULTANT.
- **Contrôle de propriété** : aucun, le consultant postule en son nom propre. L'offre `{id}` doit exister et être `PUBLIEE`.
- **201 Créé** : `CandidatureResponse`, `statut` = `RECUE`.
- **400 Entrée invalide** : `message` absent ou vide (`IllegalArgumentException`).
- **401 Non authentifié** : token absent, expiré ou invalide.
- **403 Mauvais rôle** : appelant non CONSULTANT (`AccesInterditException`).
- **404 Ressource absente** : offre `{id}` introuvable (`RessourceIntrouvableException`).
- **409 Conflit** : offre non `PUBLIEE` ou candidature déjà existante pour ce couple offre/consultant (`ConflitMetierException`).

### Exemple de requête

```json
{
  "message": "Disponible dès le 1er février, expérience Spring Boot confirmée."
}
```

### Exemple de réponse (201)

```json
{
  "id": 17,
  "message": "Disponible dès le 1er février, expérience Spring Boot confirmée.",
  "dateCandidature": "2026-12-02T10:15:00",
  "statut": "RECUE",
  "offreId": 5,
  "offreTitre": "Mission Java fictive",
  "consultantId": 42,
  "consultantNom": "Dupont"
}
```

---

## GET /api/candidatures

- **Rôle requis** : CONSULTANT ou ENTREPRISE.
- **Contrôle de propriété** :
  - CONSULTANT : liste filtrée sur ses propres candidatures.
  - ENTREPRISE : liste filtrée sur les candidatures reçues par ses propres offres.
- **200 Succès** : liste de `CandidatureResponse` (liste vide si aucune candidature, pas de 404).
- **400 Entrée invalide** : paramètre de filtre/pagination invalide, si introduit ultérieurement.
- **401 Non authentifié** : token absent, expiré ou invalide.
- **403 Mauvais rôle** : appelant GESTIONNAIRE ou tout rôle non prévu pour cet endpoint (`AccesInterditException`).
- **404 Ressource absente** : non applicable.
- **409 Conflit** : non applicable.

---

## PATCH /api/candidatures/{id}/statut

- **Rôle requis** : ENTREPRISE.
- **Contrôle de propriété** : la candidature `{id}` doit appartenir à une offre dont l'entreprise propriétaire est celle du token.
- **200 Succès** : `CandidatureResponse` avec le nouveau statut.
- **400 Entrée invalide** : `statut` absent ou hors énumération (`IllegalArgumentException`).
- **401 Non authentifié** : token absent, expiré ou invalide.
- **403 Mauvais rôle ou pas propriétaire** : appelant non ENTREPRISE, ou entreprise différente de celle de l'offre liée (`AccesInterditException`).
- **404 Ressource absente** : candidature `{id}` introuvable (`RessourceIntrouvableException`).
- **409 Conflit** : transition interdite par `StatutCandidature.peutPasserA` (`ConflitMetierException`), ex. `RETENUE` → `REFUSEE` ; ou offre liée qui n'est plus `PUBLIEE` (`ConflitMetierException`).

### Exemple de requête

```json
{
  "statut": "PRESELECTIONNEE"
}
```

### Exemple de réponse (200)

```json
{
  "id": 17,
  "message": "Disponible dès le 1er février, expérience Spring Boot confirmée.",
  "dateCandidature": "2026-12-02T10:15:00",
  "statut": "PRESELECTIONNEE",
  "offreId": 5,
  "offreTitre": "Mission Java fictive",
  "consultantId": 42,
  "consultantNom": "Dupont"
}
```

---

## Dépendances

PFD-58 (`Utilisateur`, `id`/`email`) et le ticket socle HTTP/JWT sont maintenant intégrés dans develop ; ce ne sont plus des blocages.

`ConsultantService` et `CandidatureService` sont implémentés et couverts par leurs tests d'exercice (`ConsultantServiceExerciceTest`, `CandidatureServiceExerciceTest`). Restent à faire : les contrôleurs REST, les mappers de réponse (`ConsultantResponse`, `CandidatureResponse`) et les tests HTTP de chaque endpoint.
