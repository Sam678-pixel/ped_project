# Architecture du projet PED

## Vue d'ensemble

PED est une application Java 21 basée sur Spring Boot. Le code principal est organisé selon une architecture en couches inspirée de l'architecture hexagonale :

```text
src/main/java/fonea/ped
├── PedApplication.java
├── entity/             Modèle métier et exceptions
├── usecase/            Cas d'usage et ports (interfaces de dépôts)
├── interfaceAdapter/   Adaptateurs HTTP, JDBC et présentation
└── infrastructure/     Configuration, persistance, sécurité, services et stockage
```

Les dépendances doivent aller des adaptateurs et de l'infrastructure vers les cas d'usage et le modèle métier. Le domaine ne dépend pas de Spring ni de JDBC. Les dépôts déclarés dans `usecase` sont des ports ; leurs implémentations JDBC se trouvent dans `infrastructure.persistence.repositories`.

## Point d'entrée et configuration

- `fonea.ped.PedApplication` démarre Spring Boot et active les tâches planifiées (`@EnableScheduling`).
- `infrastructure.config` contient la configuration applicative et web.
- `infrastructure.persistence.config` configure la connexion et l'accès SQL.
- `src/main/resources/application.properties` porte la configuration d'exécution (notamment la base et le stockage).
- `src/main/resources/schema.sql` décrit le schéma SQL initialisé par l'application.
- `pom.xml` cible Java 21 et utilise Spring MVC, Jackson, validation, JDBC, Spring Security et le pilote MySQL. La persistance est JDBC ; le projet ne configure pas JPA/Hibernate.

## Modèle métier : `entity`

Les objets métier et leurs règles sont dans `fonea.ped.entity` :

| Package | Responsabilité |
| --- | --- |
| `entity.convention.model` | Conventions, programmes, motifs, résiliations et états associés |
| `entity.diplome` | Diplômes et compétences associées |
| `entity.entreprise` | Entreprises et secteurs |
| `entity.insertion` | Contrats, insertions et types/états de contrat |
| `entity.MiseEnStage` | Mises en stage, renouvellements, décrochages et états |
| `entity.Offres` | Offres, publications, postes, compétences, critères et images |
| `entity.recrutement` | Candidatures, documents, entretiens, présélections et sélections |
| `entity.securite` | Utilisateurs, comptes, rôles, permissions, agents et notifications |
| `entity.exceptions` | Exceptions métier levées lors des violations de règles |

Les noms `MiseEnStage` et `Offres` conservent actuellement une majuscule dans le nom de package. Les déclarations `package` et les imports doivent donc respecter cette casse, en particulier sur les systèmes de fichiers sensibles à la casse.

## Cas d'usage et ports : `usecase`

Les classes de `fonea.ped.usecase` orchestrent les règles métier. Les objets `Request` et `Response` portent les données d'entrée et de sortie. Les contrats de persistance et de services externes sont des interfaces, regroupées près des cas d'usage qui les utilisent.

| Package | Responsabilité principale |
| --- | --- |
| `usecase.candidature` | Postulation, rejet et retrait de candidature ; port candidature |
| `usecase.compte` | Gestion des comptes |
| `usecase.contrat` | Acceptation et refus de contrat |
| `usecase.convention` | Création, validation, résiliation et suppression de convention |
| `usecase.diplome` | Gestion des diplômes |
| `usecase.entreprise` | Gestion des entreprises |
| `usecase.entretien` | Planification, annulation et report des entretiens |
| `usecase.insertion` | Insertion professionnelle |
| `usecase.miseEnStage` | Mise en stage, cycle de vie, renouvellement et décrochage |
| `usecase.notification` | Ports et orchestration des notifications |
| `usecase.offres` | Création, modification, publication, clôture et suppression d'offres |
| `usecase.parametres` | Référentiels (poste, domaine, secteur, types, rôles, etc.) |
| `usecase.permission` | Permissions et associations rôle-permission |
| `usecase.preselection` | Répartition, présélection et gestion des lots |
| `usecase.selection` | Sélection et validation de sélection |
| `usecase.utilisateur` | Utilisateurs, agents et sous-package `role` |
| `usecase` (racine) | Services et ports transversaux comme le stockage et les statistiques |

Les dépôts attendus dans les cas d'usage sont des ports métier ; ils ne doivent pas dépendre directement des classes `Jdbc...Repository`.

Le sous-package `usecase.utilisateur.role` comprend les DTO, le mapper, le cas d'usage et le port d'historique. À ce jour, l'arborescence ne contient pas d'implémentation JDBC de `RoleHistoryRepository` ; ce port ne peut donc pas être branché à la persistance avant l'ajout de l'adaptateur et de son schéma associé.

## Adaptateurs d'interface : `interfaceAdapter`

- `interfaceAdapter.controller` contient les contrôleurs REST et les DTO HTTP.
- `interfaceAdapter.gateways` contient des adaptateurs de passerelle entre des contrats d'application et des composants externes.
- `interfaceAdapter.presenter` contient les présentateurs de réponses.

Les contrôleurs traduisent les requêtes/réponses HTTP et délèguent le traitement aux cas d'usage ou aux services métier existants. Ils ne doivent pas héberger la logique métier.

`ParametreSystemeController` expose la configuration et la supervision sous `/api/systeme` (paramètres, sécurité, état, services, logs, erreurs, statistiques et base de données). Ces routes exigent `PERM_REFERENTIEL_GERER`. Elles suivent le flux contrôleur → cas d'usage `ParametreSysteme` → port `ParametreSystemeRepository` → adaptateur `infrastructure.service.ParametreSystemeGateway`.

Le nom de package courant est `interfaceAdapter` au singulier. Des tests historiques utilisent encore `interfaceAdapters` au pluriel ; il faut les aligner sur les adaptateurs présents dans `src/main/java` ou les réécrire en fonction du comportement courant.

## Infrastructure

| Package | Responsabilité |
| --- | --- |
| `infrastructure.persistence` | Accès SQL et conversion entre lignes SQL et objets métier |
| `infrastructure.persistence.repositories` | Implémentations JDBC des ports (`Jdbc...Repository`) |
| `infrastructure.persistence.mappers` | Conversion des résultats SQL vers le modèle métier |
| `infrastructure.persistence.config` | Connexion et configuration JDBC |
| `infrastructure.securite` | Intégration avec Spring Security et utilisateur courant |
| `infrastructure.scheduling` | Tâches périodiques, dont la clôture des offres échues |
| `infrastructure.stockage` | Stockage local des documents, PDF et images |
| `infrastructure.service` | Services techniques transversaux |

`ParametreSystemeGateway` vérifie la connexion SQL, expose des métriques de la JVM, lit les dernières lignes du fichier configuré par `logging.file.name` et applique les paramètres explicitement modifiables. Les clés d'accès et secrets ne sont jamais renvoyés par l'API.

Le flux typique d'une requête persistée est :

```text
HTTP controller → use case → port de dépôt → adaptateur Jdbc...Repository → base SQL
                         ↘ modèle entity ↗
```

Le stockage de fichiers est exprimé par des ports dans `usecase` et implémenté par les classes techniques de `infrastructure.stockage`.

## Ressources et scripts

- `src/main/resources/schema.sql` : schéma SQL.
- `src/main/resources/application.properties` : paramètres Spring et connexion.
- `src/test/resources` : données et miroirs utilisés par les tests.
- `scripts/mirror-test-structure.py` : outil de préparation/miroir de structures de tests.
- `storage` : données/fichiers locaux générés ou utilisés par l'application selon sa configuration ; ne constitue pas du code Java.

## Tests et état d'alignement

Les tests Maven sont dans `src/test/java` et les ressources de tests dans `src/test/resources`. Le dépôt contient encore plusieurs générations d'arborescences de tests. Les packages historiques `fonea.ped.domain.*` ont été déplacés vers `fonea.ped.entity.*`, et les packages `fonea.ped.useCase.*` historiques vers `fonea.ped.usecase.*`. Les imports qui correspondaient sans ambiguïté à une classe existante ont été réalignés.

Certains tests référencent toutefois des ports qui n'existent plus dans le code courant (par exemple d'anciens dépôts `OffreImageRepository`, `OffreCompetenceRepository`, `DocumentRepository` ou `LotPreselectionRepository`) ou des variantes historiques de cas d'usage. Ces tests nécessitent une adaptation de leurs doubles/mocks et de leurs contrats au code courant ; ils ne doivent pas être réparés en réintroduisant des API supprimées sans vérifier leur responsabilité actuelle.

La commande de vérification est `./mvnw test` (ou `mvnw.cmd test` sous Windows). À la date de rédaction, la compilation de production réussit, mais `test-compile` reste bloqué par ces références historiques ; les tests ne peuvent donc pas encore être exécutés en totalité.

## Règles pour les prochains déplacements

1. Déplacer ensemble le fichier Java, sa déclaration `package`, ses imports et les tests qui le référencent.
2. Garder les ports dans `usecase` et les implémentations JDBC dans `infrastructure.persistence.repositories`.
3. Éviter les noms de packages avec majuscules pour les nouveaux modules ; lors d'un renommage existant, mettre à jour toutes les déclarations et imports, y compris les tests.
4. Après un déplacement, exécuter d'abord `mvnw.cmd -DskipTests compile`, puis `mvnw.cmd test`.
5. Mettre à jour ce document lorsque les packages ou les responsabilités décrits ici changent.
