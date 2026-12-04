# MissionFacile — Services guidés, sprint 3

Carine : entreprise et validation ; Amandine : compétences et offres ; Bernard : consultant et candidatures.

## Structure à suivre

`rest/controller → domain/service/XxxService → domain/service/impl/XxxServiceImpl → repositories`.
Le contrôleur injecte **l’interface**. Spring fournit l’unique implémentation annotée `@Service`.
Les interfaces définissent le contrat ; les classes `Impl` contiennent les TODO numérotés dans l’ordre du scénario.
Les commandes de `service.command` sont des données métier, pas des DTO HTTP : le mapper REST transforme le DTO validé en commande.
Ne pas accepter une entité JPA complète dans le JSON. Ne pas sérialiser l’entité renvoyée par un service directement.

## Contrats préparés

| Interface (`domain.service`) | Classe (`domain.service.impl`) | Méthodes |
|---|---|---|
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

La PR de démonstration PFD-79 reste séparée de develop. Son implémentation fonctionnelle doit être conservée lors de son intégration : utiliser `EntrepriseServiceImpl` et le contrat de validation, sans remplacer le code abouti par les TODO. Les commandes et interfaces ci-dessus préparent le contrat commun ; ne pas copier deux beans pour la même opération.
