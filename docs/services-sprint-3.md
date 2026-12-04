# MissionFacile — Services guidés, sprint 3

Carine : entreprise et validation ; Amandine : compétences et offres ; Bernard : consultant et candidatures.

## Structure à suivre

`rest/controller → domain/service/XxxService → domain/service/impl/XxxServiceImpl → repositories`.
Le contrôleur injecte **l’interface**. Spring fournit l’unique implémentation annotée `@Service`.
Les interfaces définissent le contrat ; les classes `Impl` contiennent les TODO numérotés dans l’ordre du scénario.
Ne pas accepter une entité JPA complète dans le JSON. Ne pas sérialiser l’entité renvoyée par un service directement.

## Contrats préparés

| Interface (`domain.service`) | Classe (`domain.service.impl`) | Méthodes |
|---|---|---|
| `OffreValidationService` | `OffreValidationServiceImpl` | `valider` (exemple complet) |
| `EntrepriseService` | `EntrepriseServiceImpl` | `consulter`, `modifier` |
| `GestionnaireService` | `GestionnaireServiceImpl` | `validerOffre` |
| `CompetenceService` | `CompetenceServiceImpl` | `rechercher` |
| `OffreService` | `OffreServiceImpl` | `creer`, `rechercherPubliees`, `consulterPubliee`, `soumettre` |
| `ConsultantService` | `ConsultantServiceImpl` | `consulterMonProfil`, `modifierMonProfil` |
| `CandidatureService` | `CandidatureServiceImpl` | `postuler`, `rechercherAccessibles`, `changerStatut` |
| `UtilisateurService` | `UtilisateurServiceImpl` | `consulterCompteConnecte` |

## Comment lire l’UML dans les TODO

| Analyse | Traduction dans le code |
|---|---|
| Cas d’utilisation et scénario nominal | Une méthode réalise une action de l’acteur. |
| Scénarios alternatifs | Référence absente, accès interdit, saisie invalide, conflit : tests et exceptions. |
| Activité | Ordre des contrôles, décisions puis sauvegarde. |
| Séquence | Contrôleur → service → repositories → entités ; identité issue du principal. |
| États | Vérifier l’état source et la garde avant de changer le statut. |
| Classes et MCD | Charger les vraies références, respecter relations, types et contraintes. |

Ces consignes sont une traduction du contrat [sprint-2.md](sprint-2.md) et du périmètre API du sprint 3.
Les libellés de scénarios servent de repères pédagogiques, pas de citations ou numéros de figures.
Comparer les TODO aux diagrammes fournis ; signaler les incohérences à l’encadrant avant d’inventer une règle.
Les conventions supplémentaires et extensions non encore réalisables sont indiquées explicitement dans les méthodes.

## Démarche pour chaque méthode

1. Lire sa signature et les TODO dans `XxxServiceImpl`.
2. Écrire un test du scénario nominal avec repositories simulés, puis les refus pertinents.
3. Charger l’acteur à partir de `emailAuthentifie`, fourni exclusivement par le principal du socle sécurité. Ne jamais le lire dans un corps JSON ou paramètre de requête libre.
4. Vérifier rôle/propriété, existence, valeurs et état avant toute mutation.
5. Ajouter les recherches repository manquantes avec tests de persistance ; ne pas charger toutes les données d’autrui pour les exposer.
6. Implémenter les étapes dans la transaction ; garder les écritures atomiques et les protections de concurrence indiquées.
7. Supprimer l’exception `UnsupportedOperationException` lorsque la méthode fonctionne ; ne pas retourner artificiellement null ou une liste vide.
8. Compléter DTO, mapper, contrôleur et tests HTTP de son ticket ; le socle JWT reste une tâche séparée.

`@Transactional(readOnly = true)` est posé sur chaque implémentation ; les écritures portent `@Transactional`.
Prévoir des exceptions métier cohérentes (introuvable, interdit, conflit, entrée invalide) et leur traduction centralisée dans `rest`.
Une liste sans correspondance est vide ; une ressource précise absente produit une erreur.
Les secrets, notes privées et prescriptions ne doivent apparaître ni dans les réponses générales ni dans les journaux.
Les autorisations présentes dans les TODO ne sont pas encore implémentées : ne pas ouvrir de routes sans les contrôles.

## Validation et livraison

```powershell
git switch develop
git pull --ff-only origin develop
git switch -c feature/PFD-XX-prenom-api
.\mvnw.cmd clean verify
```

Conserver les tests du sprint 2. Les erreurs JPA déjà présentes dans develop restent à résoudre avec les contributions concernées ; ne pas désactiver les tests.
La compilation des interfaces et TODO ne prouve pas que le parcours fonctionne : les méthodes métier sont volontairement incomplètes.
Livrer une PR vers `develop`, avec succès, refus d’accès, données invalides et transition interdite selon sa méthode.
Pour les opérations concurrentes, tester la base et la stratégie de verrouillage ; un simple mock ne suffit pas.

## Exemple Carine

Cette proposition inclut l’exemple PFD-79 déjà préparé (PR #3), adapté aux interfaces sans supprimer sa logique. `EntrepriseServiceImpl` et `OffreValidationServiceImpl` sont fonctionnels et testés ; `GestionnaireServiceImpl` délègue à cette validation. Ne pas les remplacer par des TODO. Le DTO partagé `domain.dto.request.EntreprisePatchRequest` reste compatible avec le mapper REST. Les autres services sont les exercices à compléter. La validation JWT de l’exemple est conservée ; le serveur d’émission des jetons et les migrations restent à intégrer avec PFD-94.

## Vérification de cette préparation

`mvnw.cmd clean verify` : **38 tests réussis**, incluant l’exemple PFD-79, les contrôles d’accès HTTP et la persistance H2. Les autres méthodes de services restent volontairement à implémenter.

## Parcours simplifié : les DTO directement dans les services

`JSON → Request DTO → Mapper → Service → Repository`

Les DTO d’entrée se trouvent dans `domain.dto.request`. Ils sont partagés : le contrôleur reçoit ce même type avec `@RequestBody @Valid`, puis le transmet directement à la méthode du service. Il n’y a aucun objet d’entrée supplémentaire à construire.

Le mapper convertit les DTO en entités et les entités en DTO de réponse lorsque nécessaire. Il ne valide pas les droits et n’appelle pas les repositories. Dans une écriture, le service contrôle les droits, charge les références et utilise le mapper pour les champs autorisés avant de sauvegarder. La position du mapper dépend donc du sens de conversion ; le schéma ci-dessus présente les responsabilités, pas un appel supplémentaire obligatoire avant chaque service.

Le module `rest` dépend de `domain`. Les services utilisent `domain.dto.request`, jamais `rest.dto.request` : aucun cycle Maven ni nouveau module. Les DTO de réponse et les mappers REST existants restent dans `rest`. Les champs d’identité, rôles, états initiaux et horodatages serveur ne doivent pas être acceptés librement dans le DTO.

Pour compléter un service : recevoir le DTO, contrôler les règles décrites dans les TODO, mapper les champs autorisés vers l’entité, associer les références chargées, puis appeler le repository. Le mapper de sortie produit la réponse sans exposer le graphe JPA ni les secrets.
