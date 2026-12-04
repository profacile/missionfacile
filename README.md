# MissionFacile

Base pédagogique PROFACILE SRL pour Carine, Amandine et Bernard. Java 25, Spring Boot 4.1.2 et Maven Wrapper 3.9.16.

## Exemple corrigé du sprint 3 — PFD-79

Lire [le guide de l’exemple complet](docs/exemple-PFD-79.md) : profil entreprise, validation d’une offre, services transactionnels, DTO, mappers, contrôleurs REST et tests avec JWT signés et base H2. Les requêtes reproductibles sont dans [ce fichier HTTP](docs/exemple-PFD-79.http).

Sur cette branche, les prérequis JPA de Carine sont complétés. `bootstrap` démarre une API HTTP sécurisée ; les tests disposent de leur configuration autonome. Pour démarrer hors des tests, suivre les variables de base de données et d’émetteur JWT décrites dans le guide. Le serveur d’émission des jetons et les migrations restent à intégrer avec le ticket socle PFD-94.

## Structure

```text
domain/
  model/           entités et énumérations JPA
  repository/      interfaces Spring Data
  service/         services métier, dont l’exemple PFD-79
  src/test/java/   RepositoryTest et infrastructure de test fournie
rest/
  dto/request/     DTO d'entrée validés
  dto/response/    DTO de sortie sans secrets
  mapper/          conversion explicite entre HTTP et domaine
  controller/      endpoints REST
bootstrap/         démarrage HTTP, JPA et validation JWT
docs/sprint-2.md    consignes par étudiant et contrat des champs
```

Les packages Java sont sous be.profacile.missionfacile. L'organisation suit la base JPA validée pour PharmaShare. Le module bootstrap dépend de rest, qui dépend de domain.

## Travail en équipe

main conserve la base fournie. develop démarre sur le même commit. Chaque étudiant crée feature/<prenom>-jpa depuis develop puis ouvre sa pull request vers develop. Le dirigeant relit les contributions avant fusion.

- Carine complète Utilisateur, Entreprise, Gestionnaire et leurs repositories.
- Amandine complète Offre, Competence, StatutOffre et les repositories associés.
- Bernard complète Consultant, Candidature, StatutCandidature et les repositories associés.

Consulter [les consignes détaillées](docs/sprint-2.md) avant de coder. Les tests JPA inspectent les champs et annotations à l'exécution, puis utilisent Hibernate, Spring Data JPA et H2 pour vérifier la sauvegarde, la relecture et les recherches. L’exemple du sprint 3 ajoute les tests de services, de mapping et d’API sécurisée.

## Démarrer

Installer un JDK 25, définir JAVA_HOME et importer le pom.xml racine dans IntelliJ.

```powershell
.\mvnw.cmd --version
.\mvnw.cmd clean test-compile
.\mvnw.cmd -pl domain test -Dtest=EntrepriseRepositoryTest
.\mvnw.cmd verify
```

Sous Linux et macOS, utiliser sh mvnw. Le bouton Play sur les RepositoryTest est également utilisable.

La compilation doit réussir. Les tests pédagogiques sont initialement rouges, puisque les champs et repositories sont à remplir. La CI distingue « Squelette technique », qui doit passer, des « Exercices métier », qui deviennent verts au fur et à mesure des livraisons. Les rapports JUnit sont conservés sept jours.

Les tests techniques seuls se lancent avec

```powershell
.\mvnw.cmd -pl bootstrap -am test -Dtest=MissionFacileApplicationTest "-Dsurefire.failIfNoSpecifiedTests=false"
```

Le bootstrap démarre désormais l’exemple HTTP sécurisé décrit plus haut. L’ancien backend consulting-service reste dans son dossier historique. Ce dépôt contient la base pédagogique issue des diagrammes transmis le 20 novembre 2026.

Les fichiers de tests et de configuration désignent profacile dans CODEOWNERS. Une protection bloquante des branches est à configurer dans les paramètres GitHub.

## Périmètre

Le sprint 2 portait sur les entités JPA, l’héritage JOINED, les associations, les énumérations et les repositories. Le sprint 3 ajoute les contrats de services et l’exemple PFD-79 ; les autres parcours restent à compléter suivant leurs TODO. Les données et identifiants de test sont fictifs.

## Services du sprint 3

Voir le [guide des interfaces et TODO liés à l’UML](docs/services-sprint-3.md). Les méthodes métier restent à compléter dans `domain.service.impl` ; les contrats sont dans `domain.service`.

Les DTO et mappers sont dans `rest`. Lire [le guide services et tests](docs/services-sprint-3.md) : le build standard valide la référence ; `-Pexercices-services` active les contrats métier à faire passer avant de terminer son ticket.
