# missionfacile — Services, REST et tests du sprint 3

## Organisation retenue

```text
rest/                         domain/
  controller/                   model/
  dto/request/                  repository/
  dto/response/                 service/ (interfaces)
  mapper/                       service/impl/ (TODO)
```

`JSON → Request DTO → Mapper REST → Service → Repository`.
Le mapper transforme les champs autorisés du DTO en données du modèle. Le service reçoit une entité de saisie et, si nécessaire, les identifiants de relation séparément. Il contrôle l’acteur, charge les vraies références, valide les règles, fixe état et date serveur puis sauvegarde. Le mapper transforme ensuite le résultat en DTO de réponse.

Tous les DTO et mappers sont dans **rest**, aucun dans **domain**. Aucune classe `command` n’est nécessaire ; `rest` dépend de `domain`, jamais l’inverse. Les mappers ne consultent pas les repositories et ne décident pas des droits.

| Request DTO (`rest.dto.request`) | Mapper (`rest.mapper`) | Données transmises au service |
|---|---|---|
| `CreationOffreRequest` | `CreationOffreMapper` | `Offre` |
| `ModificationConsultantRequest` | `ModificationConsultantMapper` | `Consultant` |
| `EntreprisePatchRequest` | `EntrepriseMapper` | `Entreprise` |

Les identifiants de relation présents dans les DTO sont des paramètres `Long`/`Set<Long>` du service : le contrôleur les extrait du DTO et le service les retrouve en base. Le compte connecté vient du principal JWT, pas du corps JSON. Un objet mappé ne doit pas servir de référence JPA à une entité existante.

## PATCH : conserver les champs absents

Pour les chaînes et autres objets, null signifie inchangé. Pour les primitives JPA d’Adresse et Formation, utiliser `mapper.toModifications(request)` puis transmettre séparément les wrappers nullable au service : `surfaceM2`, `nbPieces`, `animaux`, ou `dureeHeures`. Sinon un champ absent deviendrait artificiellement 0 ou false.

Le service charge l’entité existante et copie uniquement les champs autorisés après tous les contrôles. Il ne fait pas un `save` aveugle de l’objet reconstruit par le mapper. Les tests de PATCH vérifient la conservation des valeurs absentes.

## Lire l’analyse et les TODO

Scénario nominal → méthode ; activité → ordre des décisions ; séquence → appels aux repositories ; diagramme d’états → état source et transition ; classes/MCD → relations à charger. Les conventions supplémentaires doivent être confrontées à l’analyse fournie ; ne pas inventer une règle de paiement, durée de trajet ou prescription réelle.

Chaque classe de service renvoie à sa classe `ServiceExerciceTest`. Les contrôles d’accès utilisent `AccesInterditException`, une référence absente `RessourceIntrouvableException`, un état/doublon métier interdit `ConflitMetierException`, et une saisie invalide `IllegalArgumentException`. Écrire avant validation ou modifier une entité avant un refus est incorrect.

## Deux validations clairement séparées

**Build de référence**, pour ouvrir le projet et vérifier la base :

```powershell
.\mvnw.cmd clean install
```

Il compile aussi les tests d’exercice, puis exécute les tests JPA, de mappers et les exemples fonctionnels/sécurité existants. Les tests d’exercice sont sélectionnés par le tag `exercice-services` et exclus de cette commande uniquement parce que les méthodes étudiants sont encore des TODO. Aucun `@Disabled`, faux résultat ou assertion acceptant `UnsupportedOperationException` n’est utilisé.

**Contrats des services à compléter** :

```powershell
.\mvnw.cmd -Pexercices-services verify
.\mvnw.cmd -Pexercices-services -pl domain test "-Dtest=NomServiceExerciceTest"
```

Le premier lance également les exercices de tous les services : il est rouge tant que certains TODO restent. Le second permet à chaque étudiant de cibler son service. Dans IntelliJ, Play sur la classe exécute directement ses exercices, même sans profil Maven. Les rapports du profil sont dans `domain/target/surefire-exercices`, distincts du build de référence.

Le ticket service n’est terminé que lorsque **ses exercices passent**, que ses DTO/mapper/contrôleur sont terminés et que les tests HTTP de son endpoint ont été ajoutés. Un build standard vert ne suffit pas. Pour une PR, joindre le résultat de la classe ciblée ; le workflow manuel « Exercices services » permet aussi de la lancer sur GitHub.

Les fixtures contiennent uniquement des données fictives. Les tests unitaires des services simulent les repositories ; les tests JPA existants vérifient la vraie persistance H2. Les tests HTTP des exemples fonctionnels restent exécutés. Ce jeu ne remplace pas les futures recettes de chaque endpoint, ni les essais de concurrence réelle/PostgreSQL.

## Couverture des exercices

5 classes, **16 scénarios métier**. Tous les cas d’utilisation des interfaces d’exercice sont appelés par au moins un scénario ; cela ne signifie pas que toutes les combinaisons possibles sont couvertes.

| Classe | Scénarios | Comportements à satisfaire |
|---|---:|---|
| `CandidatureServiceExerciceTest` | 4 | `candidatureSurBrouillonRefusee`, `candidatureRecueEtDateServeur`, `decisionTerminaleNeChangePlus`, `lectureCandidaturesCompteInconnuRefusee` |
| `CompetenceServiceExerciceTest` | 2 | `aucuneCorrespondanceDonneListeVide`, `rechercheSansFiltreRetourneReferentiel` |
| `ConsultantServiceExerciceTest` | 3 | `profilPersonnelDepuisSession`, `profilAbsentRefuse`, `tjmNegatifRefuseSansMutation` |
| `OffreServiceExerciceTest` | 5 | `catalogueLimiteAuxOffresPubliees`, `entrepriseSoumetSonBrouillon`, `soumissionOffreDejaPublieeRefusee`, `detailAbsentSignaleIntrouvable`, `entrepriseCreeSonBrouillonAvecReferencesChargees` |
| `UtilisateurServiceExerciceTest` | 2 | `compteAbsentRefuse`, `identiteChargeeDepuisEmailAuthentifie` |
