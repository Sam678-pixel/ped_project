# Audit de la base de données `db_ped`

> **Date** : 11 décembre 2026
> **Périmètre** : base MySQL/MariaDB `db_ped`, `src/main/resources/schema.sql`, couche JDBC et modèles du domaine.
> **Nature** : rapport de lecture seule. **Aucune modification n'a été appliquée** à la base, au schéma ou au code.
> **Base auditée** : `db_ped` (celle référencée par `application.properties`). La base `pd_ped` citée dans la demande n'existe pas sur le serveur ; il s'agit très probablement d'une coquille pour `db_ped`.
>
> **Mise à jour post-audit (11 décembre 2026)** : la table `agentfonea` a été enrichie à la demande du porteur de projet avec `email`, `sexe`, `telephone` et `adresse` ; les deux agents existants ont été complétés. La FK manquante `decrochage_ibfk_2` a été ajoutée et la table `compte` créée. Le reste du rapport décrit l'état antérieur à ces modifications.

---

## 1. Synthèse exécutive

| Indicateur | Valeur constatée |
|---|---|
| Tables dans `db_ped` | **54** |
| Tables déclarées dans `schema.sql` | **54** |
| Tables manquantes ou en trop | **0** |
| Clés étrangères en base | **68** |
| Index uniques hors clé primaire | **1** (`uq_utilisateur_email`) |
| Tables vides | **18** sur 54 |
| Écarts schéma ↔ base | **1** : FK `decrochage.idMotifDecrochage` absente en base *(corrigée le 11/12/2026)* |
| Lignes orphelines détectées | **0** sur les 16 relations contrôlées |

**Verdict** : le schéma réel et `schema.sql` sont quasiment alignés. Le problème n'est pas l'absence de tables, mais **la dette de modélisation** : doublons de relations, absence de contraintes métier, identifiants générés fragiles, chemins de fichiers non portables et un bug fonctionnel sur `notification.dateEnvoi`. Les données présentes sont cohérentes (aucun orphelin, aucun e-mail dupliqué), mais elles sont peu nombreuses et partiellement obsolètes (chemins de documents invalides, offres publiées sans date de clôture).

**Décision préalable indispensable** : `db_ped` est presque vide (3 candidatures, 1 diplômé) alors qu'une base `ped_convention` du même serveur contient les données réelles (1004 candidatures, 805 diplômés) avec un **schéma différent**. Il faut confirmer quelle base est la cible avant toute correction.

---

## 2. Méthode et limites

### 2.1 Environnement

- MariaDB **10.4.32** (XAMPP), service `mysql` actif, client `C:\xampp\mysql\bin\mysql.exe`, `root` sans mot de passe.
- `lower_case_table_names = 1`, `character_set_server = utf8mb4`, `collation_server = utf8mb4_general_ci`.
- `sql_mode = NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION` : **mode non strict**, donc les troncatures et insertions invalides peuvent passer silencieusement.
- `explicit_defaults_for_timestamp = OFF` : un `TIMESTAMP` sans clause explicite reçoit automatiquement `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP`.

### 2.2 Contrôles réalisés

1. **Statique** : lecture de `schema.sql`, des dépôts JDBC, des modèles et des contrôleurs.
2. **Dynamique** : `schema.sql` chargé dans une base temporaire `db_ped_audit_tmp`, puis comparaison avec `db_ped` via `information_schema` (colonnes, types, nullabilité, défauts, index, clés étrangères).
3. **Données** : contrôles d'intégrité, de doublons, d'orphelins, de volumétrie et de cohérence métier.
4. **Code** : recherche des tables écrites/lues, des dépôts morts, des identifiants générés.

La base temporaire `db_ped_audit_tmp` a été **supprimée** après les contrôles.

### 2.3 Limites

- Audit statique + lecture dynamique, sans test de charge ni EXPLAIN.
- La base `db_ped` contient peu de données : les conclusions de volume ne préjugent pas du comportement en production.
- Les bases `ped_convention` et `stage_app` n'ont pas été auditées en détail ; elles sont seulement signalées.

---

## 3. Parité `schema.sql` ↔ base réelle

### 3.1 Résultat global

- **54 tables** de chaque côté, mêmes noms (insensibles à la casse).
- **Aucune colonne** en trop ou manquante.
- **Aucun type, défaut ou nullabilité** différent.
- **Aucun index** en trop ou manquant.
- **Une seule FK** déclarée dans `schema.sql` mais absente en base.

### 3.2 Écart unique : FK du décrochage

| Élément | Détail |
|---|---|
| Table | `decrochage` |
| Colonne | `idMotifDecrochage` |
| FK attendue | `decrochage_ibfk_2` → `motifdecrochage(idMotifDecrochage)` |
| Présente en base | **Oui** (ajoutée le 11/12/2026) |
| Déclarée dans `schema.sql` | Oui (`schema.sql:279-288`) |
| Cause | `CREATE TABLE IF NOT EXISTS Decrochage` a été ignoré car la table existait déjà. La migration `schema.sql:578` ajoute bien la **colonne**, mais jamais la **contrainte**. |

Conséquence : la base accepte un `idMotifDecrochage` qui ne pointe vers aucun motif. La table est vide aujourd'hui, donc aucun orphelin réel, mais l'intégrité n'est pas garantie pour les prochaines écritures.

### 3.3 Remarques de forme

- Le schéma mélange `Diplomé`/`diplomé`, `OffresStage`/`offresstage`, `TypeDocument`/`typedocument`. Avec `lower_case_table_names=1`, cela fonctionne sur ce serveur, mais c'est **non portable** (Linux sensible à la casse).
- Le fichier se présente comme « compatible PostgreSQL / H2 », alors qu'il utilise `PREPARE`, `INFORMATION_SCHEMA` et des syntaxes MySQL. Les tests n'exécutent pas ce script (aucun `@SpringBootTest`), donc le problème est latent.

---

## 4. Doublons structurels et modélisations redondantes

### 4.1 Lots de présélection : trois représentations du même lien

| Support | Rôle constaté | Alimenté ? |
|---|---|---|
| `lot_preselection` | entête du lot (offre, agent, quota, statut) | **Non** (0 ligne) |
| `ligne_lot` | association lot ↔ candidature | **Non** (0 ligne) |
| `preselection.idLot` | lot porté directement par la présélection | **Oui** par `JdbcPreselectionRepository` (colonne `idLot`, `schema.sql:245`) |

- `JdbcPreselectionRepository` écrit `Preselection.idLot` (`JdbcPreselectionRepository.java:21-24`, `:90`).
- `JdbcLotPreselectionRepository` écrit `ligne_lot` (`JdbcLotPreselectionRepository.java:26-62`, `:89-100`).
- En base, `preselection.idLot` vaut `NULL` pour les 3 lignes, et les deux tables de lots sont vides : la fonctionnalité n'a pas encore été utilisée, mais le **double modèle est bien présent dans le code**.

**Risque** : deux sources de vérité pour « à quel lot appartient cette candidature ». Une divergence silencieuse est possible si un seul des deux chemins est mis à jour.

**Recommandation** : choisir un seul modèle. Le plus propre est `lot_preselection` + `ligne_lot` (association N:N), puis **supprimer `preselection.idLot`** ou le déclarer comme simple cache dérivé. À valider avec le métier.

### 4.2 Motif de décrochage : lien direct et table de liaison inutilisée

| Support | Rôle | Alimenté ? |
|---|---|---|
| `decrochage.idMotifDecrochage` | lien direct 1:N | **Oui**, par `JdbcDecrochageRepository.java:15-22` |
| `est_justifie_par` | table de liaison N:N | **Non** : aucun cas d'usage ne l'appelle ; seule `JdbcDecrochageMotifRepository` l'écrit, et ce dépôt n'est utilisé par aucun use case |

- Le use case `DeclarerDecrochageUseCase` renseigne directement `Decrochage.idMotifDecrochage` (`DeclarerDecrochageUseCase.java:77`).
- `est_justifie_par` est vide et son dépôt est câblé mais jamais sollicité.

**Recommandation** : conserver le lien direct (un décrochage a un motif), **supprimer `est_justifie_par`** et le dépôt associé, ou au contraire assumer le N:N et retirer la colonne. Ne pas garder les deux.

### 4.3 Date d'expiration : `publication.dateExpiration` et `offresstage.dateCloture`

- `Publication` porte `dateExpiration` (`schema.sql:205`).
- `OffresStage` porte `dateCloture` (`schema.sql:187`).
- Le modèle `Publication.java:9-11` documente explicitement que `dateExpiration` n'est conservée que pour compatibilité et doit rester synchronisée avec `dateCloture`.
- En base, les 3 publications ont une `dateExpiration` non nulle et égale à la date de clôture... sauf que `offresstage.dateCloture` est **NULL pour les 4 offres** (voir §6).

**Risque** : deux dates métier pour la même échéance, avec une synchronisation applicative non garantie par la base.

**Recommandation** : à moyen terme, supprimer `publication.dateExpiration` et faire de `offresstage.dateCloture` l'unique source. À court terme, ajouter un contrôle applicatif et/ou un trigger de cohérence. Décision métier nécessaire.

### 4.4 Exigences d'une offre : trois modèles concurrents

| Modèle | Tables | Écrit par | Données |
|---|---|---|---|
| A. Liens directs à l'offre | `offre_competence`, `offre_prerequis`, `vise` | `CreerOffreUseCase` (via `JdbcOffreCompetenceRepository`, `JdbcOffrePrerequisRepository`, `JdbcOffreQualificationRepository`) | 5, 4 et 4 lignes |
| B. Offre → critère → exigence | `est_soumise_a`, `exige`, `requiert_prerequis`, `requiert_technique` | `JdbcOffreCritereRepository` pour `est_soumise_a` ; les autres dépôts existent mais ne sont pas appelés à la création d'offre | `est_soumise_a` : 4 lignes ; `exige`, `requiert_*` : **0** |
| C. Offre → poste → compétence | `poste`, `necessite`, `developpe` | référentiels (`JdbcCompetencePosteRepository`, `JdbcQualificationCompetenceRepository`) | `necessite` et `developpe` : **0** |

Les trois modèles ne sont pas équivalents :
- A décrit directement ce que l'offre demande ;
- B décrit des critères d'évaluation et leurs exigences ;
- C décrit les compétences génériques d'un poste.

**Risque** : une même compétence peut être exigée par l'offre (A) et par un critère de l'offre (B) sans lien, et le modèle C reste théorique. Les contrôles D6/D7 ont montré **0 doublon effectif** aujourd'hui, mais rien ne l'empêche.

**Recommandation** : clarifier le modèle cible dans `ped1.md` / le MLD. Si A est la référence, documenter B et C comme des référentiels transverses, ou les retirer. Ne pas laisser trois voies d'écriture sans règle.

### 4.5 Code mort : `JdbcLiaisonsTransversesRepository` + `LiaisonRepositories`

- `JdbcLiaisonsTransversesRepository.java` (classe finale, 10 classes internes) duplique 10 dépôts de liaison.
- `LiaisonRepositories.java` (10 interfaces) est le pendant de ces classes internes.
- **Aucun autre fichier n'importe `JdbcLiaisonsTransversesRepository`**. `LiaisonGateways` câble les dépôts **standalone** (`JdbcOffreCompetenceRepository`, `JdbcResiliationMotifRepository`, etc.), pas les classes internes.
- `LiaisonRepositories.java` n'est importé que par `JdbcLiaisonsTransversesRepository`.

**Recommandation** : supprimer les deux fichiers après vérification des tests. C'est du code mort, sans impact fonctionnel, mais il brouille l'architecture.

### 4.6 Autres doublons de code

| Doublon | Détail | Recommandation |
|---|---|---|
| `DecrochageMotifRepository` | Deux interfaces : `useCase/LiaisonRepositories.java:102` et `useCase/useCaseMiseEnStage/ports/DecrochageMotifRepository.java` | Garder celle du module, supprimer l'autre |
| `SQL_FIND_BY_OFFRE` / `SQL_FIND_BY_PUBLICATION` | `JdbcCandidatureRepository.java:48-61` : les deux constantes sont **identiques** (`WHERE idPublication = ?`) | Fusionner |
| `trouverParOffre(String idPublication)` | `JdbcCandidatureRepository.java:168` : nom trompeur, paramètre = `idPublication` | Renommer en `trouverParPublication` ou supprimer au profit de la méthode existante `trouverParPublication` (`:234`) |

---

## 5. Incohérences de modèle et de relations

### 5.1 `Document` n'a pas de lien vers l'offre

- `Document` contient `idDocument`, `cheminFichier`, `idDiplome`, `idTypeDocument` (`Document.java:5-20`).
- `TeleverserDocumentUseCase` reçoit `idOffre`, l'utilise pour **construire le chemin**, mais ne le stocke pas (`TeleverserDocumentUseCase.java:65-72`).
- Le lien document ↔ candidature passe par `piece_a_joindre` (`JdbcCandidatureDocumentRepository.java:21`), ce qui est correct pour l'après-dépôt.
- Mais **avant le dépôt**, un document n'est rattaché qu'à un diplômé et à un type ; son offre n'existe que dans le texte du chemin.
- `StockageOffresLocal` renvoie un chemin **absolu** (`toAbsolutePath`, `StockageOffresLocal.java:39`), donc le chemin encode l'offre, le candidat et le document.

**Risques** :
- renommage du dossier d'offre → dépendance à `remplacerPrefixeChemin` pour tous les documents ;
- déplacement de la racine de stockage → chemins invalides ;
- impossible de requêter « les documents d'une offre » sans `LIKE` sur le chemin ;
- `cheminFichier` est `VARCHAR(255)` et le mode SQL est non strict → troncature silencieuse possible sur un chemin Windows long.

**Recommandation** : ajouter `document.idOffre` (FK nullable au début, puis obligatoire), et à terme stocker un **chemin relatif** à la racine. Garder `piece_a_joindre` pour le lien candidature.

### 5.2 `Programme` est une table isolée

- `Programme` existe (`schema.sql:452-456`) et contient 3 lignes (BTS, Licence, Master).
- `JdbcProgrammeRepository` et `InitialisationDonnees` l'utilisent (`InitialisationDonnees.java:490-492`).
- **Aucune FK entrante ni sortante** : la table ne relie ni `Diplomé`, ni `Offre`, ni `Convention`.

**Recommandation** : soit la relier au métier (par exemple `Diplome.idProgramme` ou `TypeConvention.idProgramme`), soit la retirer. En l'état, c'est un référentiel décoratif.

### 5.3 `TypeConvention` : classe domaine sans table

- La classe `TypeConvention` existe (`TypeConvention.java:5`) et porte `idTypeConvention`, `idProgramme`, `idEntreprise`.
- **Aucune table `TypeConvention`** dans `db_ped`.
- `Convention.TypeConvention` est un `VARCHAR(50)` libre (`schema.sql:159`).
- Les données montrent l'incohérence : `TYPE_STAGE` (3 lignes) et `TYP_STAGE` (1 ligne) pour la même notion.

**Recommandation** : créer une table `TypeConvention(idTypeConvention, libelle, idProgramme, idEntreprise)` et remplacer le `VARCHAR` par une FK. Au minimum, normaliser les valeurs existantes et ajouter une liste fermée applicative.

### 5.4 Nommage `Diplomé` et colonnes accentuées

- Table `Diplomé`, colonne `idDiplomé`, colonne `annéeOptention` (faute de frappe pour `anneeObtention`).
- Le code utilise massivement `idDiplomé` (avec accent) dans les requêtes SQL (ex. `JdbcCandidatureRepository.java:21`).
- Avec `lower_case_table_names=1` et un client UTF-8, cela fonctionne, mais c'est fragile : un script mal encodé, un client non UTF-8 ou une migration vers Linux/PostgreSQL casse.

**Recommandation** : renommer en `Diplome`, `idDiplome`, `anneeObtention` et propager dans le code. C'est un chantier transversal (P2), à planifier avec des tests.

### 5.5 Absence de contraintes d'unicité métier

Seule contrainte unique hors PK : `utilisateur.email`. Rien n'empêche :

| Doublon potentiel | Vérifié en base |
|---|---|
| `candidature(idDiplomé, idPublication)` | 0 doublon actuellement |
| `preselection(idCandidature)` | 0 doublon |
| `role.codeRole` | 0 doublon |
| `permission.codePermission` | 0 doublon |
| `typedocument.libelle` | 0 doublon |
| `publication(idOffre)` | 0 doublon |
| libellés des référentiels (`secteur`, `domaine`, `metier`, `poste`, `competence`, `qualification`, `motif*`) | non contrôlés / à valider |

Le code fait des vérifications applicatives (`SQL_EXISTS_DIP_PUB`, etc.), mais elles ne protègent pas contre deux transactions concurrentes.

**Recommandation** : ajouter les contraintes uniques après validation métier. Les colonnes concernées sont toutes non nulles dans les données actuelles, donc l'ajout est techniquement possible.

### 5.6 Toutes les FK sont en `RESTRICT/RESTRICT`

- Les 68 FK utilisent `ON DELETE RESTRICT` et `ON UPDATE RESTRICT`.
- Aucune suppression en cascade, aucun `SET NULL`.

**Conséquence** : toute suppression d'un parent doit être précédée d'un nettoyage manuel. C'est cohérent avec une logique de suppression « douce » ou de conservation d'historique, mais ce n'est pas explicite.

**Recommandation** : décider d'une politique par famille :
- tables de liaison pures (`piece_a_joindre`, `ligne_lot`, `offre_competence`, `offre_prerequis`, `est_*`, `vise`, `possede`, `appartient_a`, `accorder`, `evaluer`, `requiert_*`, `exige`, `necessite`, `developpe`, `offre_image`) → `ON DELETE CASCADE` ;
- entités métier (candidature, convention, offre, mise en stage) → conserver `RESTRICT` et gérer l'annulation applicative.

### 5.7 Clés primaires `VARCHAR(50)` générées par UUID tronqué

- 41 dépôts génèrent des identifiants via `UUID.randomUUID().toString().substring(0, 8)`.
- Exemple : `CND-` + 8 caractères hexadécimaux (`JdbcCandidatureRepository.java:306-308`).
- 8 caractères hexadécimaux = 32 bits. La probabilité de collision atteint ~50 % vers **77 000 identifiants** (paradoxe des anniversaires) ; elle devient non négligeable bien avant.
- La PK `VARCHAR(50)` est plus large que nécessaire et les index secondaires InnoDB embarquent cette PK, ce qui gonfle les index.

**Recommandation** : passer à `UUID` complet (36 caractères) ou à `BIGINT AUTO_INCREMENT` pour les entités à forte volumétrie, ou au minimum augmenter l'entropie (12-16 caractères). C'est un changement transversal (P2), mais à anticiper avant la montée en charge.

### 5.8 PK composite vs identifiant synthétique non persisté

- Les tables de liaison ont une PK composite (ex. `offre_competence(idOffre, idCompetence)`).
- Les objets domaine portent en plus un identifiant synthétique (`idOffreCompetence`) **non stocké**.
- `equals/hashCode` reposent sur cet identifiant (`OffreCompetence.java:37-48`).
- Le mapper reconstruit les objets avec le constructeur à 2 arguments (`OffreRowMappers.java:73-77`), donc `idOffreCompetence` est **`null`** pour tous les objets issus de la base.
- Conséquence : `Objects.equals(null, null)` renvoie `true` → **deux liaisons différentes peuvent être considérées égales**.

**Risque** : utilisation dans un `Set`/`Map` ou un `remove` → perte ou fusion silencieuse. Aujourd'hui peu utilisé, mais le bug est latent.

**Recommandation** : baser `equals/hashCode` sur la clé métier `(idOffre, idCompetence)` et supprimer l'identifiant synthétique, ou le persister réellement.

### 5.9 `notification.dateEnvoi` est modifiée à chaque lecture

- `schema.sql:122` déclare `dateEnvoi TIMESTAMP`.
- Avec `explicit_defaults_for_timestamp=OFF`, la base crée `dateEnvoi TIMESTAMP NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()` (vérifié par `SHOW CREATE TABLE`).
- `JdbcNotificationRepository.marquerToutesLues` exécute `UPDATE Notification SET lue = 1 WHERE idUtilisateur = ?` (`JdbcNotificationRepository.java:49-49`).
- **Conséquence** : marquer une notification comme lue **écrase sa date d'envoi** par l'heure courante. L'historique est perdu.

**Recommandation** : remplacer par `DATETIME NULL DEFAULT NULL` (sans `ON UPDATE`) dans `schema.sql` et en base. La table est vide aujourd'hui, donc la migration est sans risque de données.

### 5.10 Chemins de fichiers en base

- 6 documents, dont **4 chemins absolus** `C:\tmp\...` et **6/6 hors de `storage/`**.
- Les fichiers correspondants **n'existent pas** : ni `storage/`, ni `C:\tmp` sur cette machine.
- `cheminFichier` est `VARCHAR(255)`, `StockageOffresLocal` renvoie des chemins absolus.
- Le mode SQL non strict peut tronquer un chemin trop long sans erreur.

**Recommandation** : nettoyer les 6 documents de démonstration (ou les re-générer), stocker des chemins **relatifs** à la racine, et élargir la colonne (ex. `VARCHAR(1024)`). Voir §8.

### 5.11 `piece_a_joindre` : bonne modélisation, mais pas de contrainte d'unicité

- La table fait le lien N:N candidature ↔ document, ce qui est correct pour les documents pré-téléversés.
- Aucune contrainte unique sur `(idCandidature, idDocument)` : le code utilise `INSERT IGNORE`, donc les doublons sont évités en pratique, mais pas par le schéma.

**Recommandation** : ajouter `UNIQUE (idCandidature, idDocument)`.

### 5.12 Configuration de stockage : collision `storage/offres`

- `ped.offre.image-dir` et `ped.stockage.offres-dir` valent tous deux `storage/offres` par défaut (`application.properties:35` et `:37`).
- Les images d'offres et les dossiers d'offres/candidatures se retrouvent dans le même répertoire racine.
- Risque de collision de noms et de suppression récursive accidentelle lors du nettoyage d'un dossier d'offre.

**Recommandation** : séparer les racines, par exemple `storage/offres/images` et `storage/offres/dossiers`, ou `storage/images` et `storage/offres`.

### 5.13 Tests : `src/test/resources/application.properties` pointe vers la base réelle

- Le fichier de test configure `jdbc:mysql://localhost:3306/db_ped` et `spring.jpa.hibernate.ddl-auto=update`.
- Aucun test n'utilise `@SpringBootTest` ou un contexte Spring : les tests sont des tests unitaires Mockito. Le fichier est donc **inutilisé**.
- Mais si un test d'intégration est ajouté demain, il touchera la base réelle.

**Recommandation** : remplacer par une configuration H2 mémoire (ou supprimer le fichier s'il reste inutile). Le `pom.xml` contient déjà H2 en scope test (`pom.xml:73-76`).

---

## 6. Anomalies de données constatées

### 6.1 Volumétrie exacte

| Table | Lignes | Table | Lignes |
|---|---:|---|---:|
| `accorder` | 162 | `offresstage` | 4 |
| `permission` | 52 | `offre_competence` | 5 |
| `role` | 10 | `offre_prerequis` | 4 |
| `utilisateur` | 4 | `est_soumise_a` | 4 |
| `document` | 6 | `vise` | 4 |
| `piece_a_joindre` | 6 | `programme` | 3 |
| `convention` | 4 | `preselection` | 3 |
| `candidature` | 3 | `selection` | 3 |
| `publication` | 3 | `miseenstage` | 3 |
| `insertion` | 2 | `contrat` | 2 |
| `diplome` | 1 | autres | 0 |

**18 tables vides** : `decrochage`, `developpe`, `entretien`, `est_justifiee_par`, `est_justifie_par`, `evaluer`, `exige`, `ligne_lot`, `lot_preselection`, `necessite`, `notification`, `offre_image`, `possede`, `renouvellement`, `requiert_prerequis`, `requiert_technique`, `resiliation`, `techniquelinguistique`.

Toutes les tables vides ne sont pas des bugs : certaines fonctionnalités (entretiens, notifications, images, renouvellement) n'ont simplement pas encore de données. En revanche, `exige`, `requiert_*`, `necessite`, `developpe`, `est_justifie_par`, `ligne_lot` et `lot_preselection` signalent des **modèles non exploités** (voir §4).

### 6.2 Offres et publications

| Constat | Nombre | Détail |
|---|---:|---|
| Offres `PUBLIEE` sans `dateCloture` | **3** | `OFF-1d7284e4`, `OFF-b88f2bb3`, `OFF-c3b22eda` |
| Offres sans publication | **1** | `OFF-78d636e6` (BROUILLON), normal |
| Publications avec `dateExpiration` | 3 | toutes non nulles |
| Publications sans `dateExpiration` | 0 | — |
| Candidatures sur publication expirée | **2** | `CND-a7bac6a1`, `CND-83fe3f50` (expiration 2026-11-30) |

- `offresstage.dateCloture` est `NULL` pour **les 4 offres**, alors que 3 sont publiées. Le constructeur « strict » du domaine refuse `dateCloture == null` (`OffresStages.java:155-159`), mais le constructeur historique l'autorise (`:46-54`) : les lignes ont probablement été créées avant la règle.
- Les 2 candidatures expirées sont antérieures à la date du jour (11/12/2026) et à la date d'expiration (30/11/2026). Elles ne devraient plus être actives.

**Recommandation** : renseigner `dateCloture` sur les offres publiées, puis passer la colonne en `NOT NULL` pour les offres publiées (contrainte applicative ou trigger, MySQL ne gérant pas les contraintes conditionnelles). Archiver ou rejeter les candidatures expirées selon la règle métier.

### 6.3 Documents

| Constat | Nombre |
|---|---:|
| Documents | 6 |
| Chemins absolus (`C:\...`) | 4 |
| Chemins hors `storage/` | 6 |
| Fichiers réellement présents | **0** |
| Documents non rattachés à une candidature | 0 |
| Documents sans diplômé | 0 |

Exemples : `C:\tmp\cv.pdf`, `C:\tmp\identite.pdf`, `cv/demo.pdf`, `identite/demo.pdf`. Aucun dossier `storage/` ni `C:\tmp` n'existe sur la machine.

**Recommandation** : supprimer ou régénérer ces 6 documents de démonstration ; ne pas les considérer comme des données de production.

### 6.4 Parcours métier

Les 3 candidatures forment une chaîne complète et cohérente :

```
3 candidatures → 3 présélections → 3 sélections → 3 mises en stage → 2 insertions
```

- 2 mises en stage `TERMINEE` ont une insertion ; 1 mise en stage `EN_COURS` n'en a pas, ce qui est normal.
- Aucun orphelin sur les 16 relations contrôlées (candidature, document, présélection, sélection, mise en stage, insertion, contrat, convention, publication, offre).
- Aucun e-mail dupliqué ; tous les utilisateurs ont un rôle ; tous les rôles ont au moins une permission ; les 52 permissions sont accordées.

### 6.5 Autres incohérences de données

| Constat | Détail |
|---|---|
| `TypeConvention` | `TYPE_STAGE` (3) et `TYP_STAGE` (1) : deux graphies pour la même valeur |
| `contrat.statutContrat` | `NULL` pour les 2 contrats, alors que la colonne a été ajoutée pour le statut d'acceptation |
| `preselection.idLot` | `NULL` pour les 3 présélections, alors que le champ existe |
| `offresstage.intitule` | 1 doublon : deux offres « Stage test correctifs » (pas une contrainte, mais à vérifier métier) |

---

## 7. Priorisation des corrections

| Priorité | Correction | Impact | Effort | Risque |
|---|---|---|---|---|
| **P0** | Ajouter la FK manquante `decrochage_ibfk_2` | Intégrité référentielle | Faible | Faible (table vide) |
| **P0** | Corriger `notification.dateEnvoi` (`ON UPDATE`) | Perte de l'historique des notifications | Faible | Faible (table vide) |
| **P0** | Trancher la base cible (`db_ped` vs `ped_convention`) | Éviter de corriger la mauvaise base | Faible | Élevé si ignoré |
| **P1** | Ajouter les contraintes uniques métier | Doublons concurrents | Moyen | Moyen (valider les données) |
| **P1** | Ajouter `document.idOffre` + chemins relatifs | Traçabilité et portabilité des fichiers | Moyen | Moyen (migration de données) |
| **P1** | Unifier le modèle des lots (`ligne_lot` vs `preselection.idLot`) | Double source de vérité | Moyen | Moyen (choix métier) |
| **P1** | Corriger `equals/hashCode` des liaisons | Bug logique latent | Faible | Faible |
| **P2** | Supprimer `est_justifie_par` ou `decrochage.idMotifDecrochage` | Doublon de modèle | Faible | Moyen (choix métier) |
| **P2** | Supprimer `JdbcLiaisonsTransversesRepository` + `LiaisonRepositories` | Dette de code | Faible | Faible |
| **P2** | Créer `TypeConvention` et normaliser les valeurs | Référentiel cohérent | Moyen | Moyen |
| **P2** | Relier ou supprimer `Programme` | Table isolée | Faible | Moyen |
| **P2** | Renommer `Diplomé` → `Diplome` et corriger `anneeOptention` | Portabilité | Élevé | Élevé |
| **P2** | Remplacer les PK UUID 8 caractères | Collisions à l'échelle | Élevé | Élevé |
| **P2** | Politique `ON DELETE` par famille | Cohérence des suppressions | Moyen | Moyen |
| **P2** | Séparer les racines de stockage | Collisions de fichiers | Faible | Faible |
| **P3** | Corriger `src/test/resources/application.properties` | Sécurité des futurs tests | Faible | Faible |

---

## 8. Corrections SQL proposées (non exécutées)

> **Aucune de ces instructions n'a été exécutée.** Elles sont fournies à titre de proposition et doivent être validées, sauvegardées (`mysqldump`) et testées sur une copie avant application.

### 8.1 FK manquante du décrochage *(appliquée le 11/12/2026)*

```sql
-- Vérifier d'abord qu'aucune valeur orpheline n'existe (0 ligne attendue)
SELECT COUNT(*) FROM decrochage d
LEFT JOIN motifdecrochage m ON m.idMotifDecrochage = d.idMotifDecrochage
WHERE d.idMotifDecrochage IS NOT NULL AND m.idMotifDecrochage IS NULL;

-- Ajouter la contrainte (guardée par information_schema dans schema.sql)
ALTER TABLE decrochage
  ADD CONSTRAINT decrochage_ibfk_2
  FOREIGN KEY (idMotifDecrochage) REFERENCES motifdecrochage(idMotifDecrochage);
```

### 8.2 `notification.dateEnvoi`

```sql
ALTER TABLE notification
  MODIFY COLUMN dateEnvoi DATETIME NULL DEFAULT NULL;
```

Et dans `schema.sql`, remplacer `dateEnvoi TIMESTAMP` par `dateEnvoi DATETIME`.

### 8.3 Contraintes d'unicité métier

```sql
ALTER TABLE candidature
  ADD CONSTRAINT uq_candidature_diplome_publication UNIQUE (`idDiplomé`, idPublication);

ALTER TABLE preselection
  ADD CONSTRAINT uq_preselection_candidature UNIQUE (idCandidature);

ALTER TABLE piece_a_joindre
  ADD CONSTRAINT uq_piece_a_joindre UNIQUE (idCandidature, idDocument);

ALTER TABLE role
  ADD CONSTRAINT uq_role_code UNIQUE (codeRole);

ALTER TABLE permission
  ADD CONSTRAINT uq_permission_code UNIQUE (codePermission);

ALTER TABLE typedocument
  ADD CONSTRAINT uq_typedocument_libelle UNIQUE (libelle);
```

Les contrôles ont montré **0 doublon** sur ces colonnes au 11/12/2026. Pour les référentiels (`secteur`, `domaine`, `metier`, `poste`, `competence`, `qualification`, `motifdecrochage`, `motifresiliation`, `typecontrat`, `prerequisformation`, `techniquelinguistique`), valider d'abord les libellés avant d'ajouter `UNIQUE(libelle)`.

### 8.4 `document` : lien à l'offre et chemin plus large

```sql
-- Étape 1 : colonne nullable, sans rupture
ALTER TABLE document
  ADD COLUMN idOffre VARCHAR(50) NULL;

-- Étape 2 : backfill (exemple : ne fonctionne que si le chemin contient l'idOffre)
-- UPDATE document SET idOffre = ... WHERE ...;

-- Étape 3 : élargir le chemin
ALTER TABLE document
  MODIFY COLUMN cheminFichier VARCHAR(1024);

-- Étape 4 : FK (après backfill complet)
ALTER TABLE document
  ADD CONSTRAINT fk_document_offre
  FOREIGN KEY (idOffre) REFERENCES offresstage(idOffre);
```

Le backfill n'est pas automatique : les 4 chemins absolus actuels ne contiennent pas forcément l'`idOffre` de façon exploitable. Une reprise manuelle ou la suppression des documents de démonstration est plus sûre.

### 8.5 `TypeConvention`

```sql
CREATE TABLE IF NOT EXISTS TypeConvention (
    idTypeConvention VARCHAR(50) PRIMARY KEY,
    libelle          VARCHAR(100) NOT NULL,
    idProgramme      VARCHAR(50),
    idEntreprise     VARCHAR(50),
    FOREIGN KEY (idProgramme) REFERENCES Programme(idProgramme),
    FOREIGN KEY (idEntreprise) REFERENCES Entreprise(idEntreprise)
);

-- Normaliser les valeurs existantes avant d'ajouter la FK
UPDATE convention SET TypeConvention = 'TYPE_STAGE' WHERE TypeConvention = 'TYP_STAGE';

-- Puis, après création des lignes de référence :
-- ALTER TABLE convention
--   ADD CONSTRAINT fk_convention_type
--   FOREIGN KEY (TypeConvention) REFERENCES TypeConvention(idTypeConvention);
```

### 8.6 `Programme`

Deux options, à trancher :

```sql
-- Option A : relier le programme au diplôme
ALTER TABLE `Diplomé` ADD COLUMN idProgramme VARCHAR(50);
ALTER TABLE `Diplomé`
  ADD CONSTRAINT fk_diplome_programme
  FOREIGN KEY (idProgramme) REFERENCES Programme(idProgramme);

-- Option B : supprimer la table si le programme n'est pas utilisé
-- DROP TABLE Programme;
```

### 8.7 `preselection.idLot` / `ligne_lot`

```sql
-- Option A (recommandée) : ligne_lot est la source unique
-- 1. Backfill de ligne_lot depuis preselection.idLot
INSERT IGNORE INTO ligne_lot (idLot, idCandidature)
SELECT idLot, idCandidature FROM preselection WHERE idLot IS NOT NULL;

-- 2. Supprimer la colonne redondante
ALTER TABLE preselection DROP COLUMN idLot;
```

Attention : `JdbcPreselectionRepository` écrit `idLot`, il faudra modifier le code et les tests avant de supprimer la colonne.

### 8.8 `est_justifie_par`

```sql
-- Si le lien direct decrochage.idMotifDecrochage est conservé :
DROP TABLE est_justifie_par;
```

Et supprimer `JdbcDecrochageMotifRepository`, `DecrochageMotifRepository` (doublon) et le câblage `GatewayConfiguration.java:276`.

### 8.9 Politique `ON DELETE` (exemple pour les tables de liaison)

```sql
-- À faire famille par famille, après validation.
-- Exemple : piece_a_joindre
ALTER TABLE piece_a_joindre
  DROP FOREIGN KEY piece_a_joindre_ibfk_1,
  ADD CONSTRAINT piece_a_joindre_ibfk_1
    FOREIGN KEY (idCandidature) REFERENCES candidature(idCandidature) ON DELETE CASCADE;
```

Ne pas appliquer en masse : certaines suppressions doivent rester bloquées pour préserver l'historique.

---

## 9. Points à ne pas corriger sans réflexion (faux positifs)

1. **`publication.dateExpiration`** : sa présence est documentée comme transition de compatibilité (`Publication.java:9-11`). La supprimer est un choix métier, pas une évidence.
2. **18 tables vides** : toutes ne sont pas des anomalies. `entretien`, `notification`, `offre_image`, `renouvellement` correspondent à des fonctionnalités non encore alimentées.
3. **Doublon d'`intitule` d'offre** : aucune contrainte unique n'est nécessaire sur un libellé d'offre ; deux offres peuvent légitimement porter le même intitulé.
4. **`ped_convention` et `stage_app`** : bases présentes sur le même serveur, **non référencées** par `application.properties`. Ne pas les modifier sans confirmation explicite.
5. **`Diplomé` avec accent** : fonctionne sur ce serveur Windows. Le renommage est une amélioration de portabilité, pas un bug bloquant.
6. **`StockageDocument` / `StockageDocumentLocal`** : code mort déjà identifié dans `CONTEXT_HANDOFF.md` (§5.2), à supprimer après validation.

---

## 10. Décisions à valider

1. **Quelle est la base cible ?**
   - (a) `db_ped` (celle configurée, presque vide) ;
   - (b) `ped_convention` (données réelles, schéma legacy différent) ;
   - (c) les deux, avec une migration de `ped_convention` vers `db_ped`.
2. **Quelles corrections appliquer en premier ?** Cocher parmi : FK décrochage, `notification.dateEnvoi`, contraintes d'unicité, `document.idOffre`, unification des lots, `TypeConvention`, `Programme`, renommage `Diplomé`, PK UUID, `ON DELETE`.
3. **Où appliquer les corrections ?**
   - (a) uniquement `schema.sql` (pour les futurs déploiements) ;
   - (b) uniquement la base réelle (correctif ponctuel) ;
   - (c) les deux, avec un script de migration idempotent.
4. **Faut-il un script de nettoyage des données ?** (documents `C:\tmp`, candidatures expirées, `dateCloture` des offres publiées, `statutContrat` NULL, `TYP_STAGE`).
5. **Faut-il supprimer le code mort maintenant ?** (`JdbcLiaisonsTransversesRepository`, `LiaisonRepositories.java`, `StockageDocument`, `SQL_FIND_BY_OFFRE`).
6. **Politique de sauvegarde** : un `mysqldump` complet avant toute DDL est-il accepté ?
7. **Si `ped_convention` est la cible** : faut-il concevoir un mapping de migration (19 tables snake_case → 54 tables `db_ped`) ou repartir de zéro ?

---

## 11. Annexes

### 11.1 Scripts de contrôle utilisés

Les scripts ont été exécutés en lecture seule sur `db_ped` :

- comparaison `schema.sql` (chargé dans `db_ped_audit_tmp`) vs base réelle : colonnes, types, nullabilité, défauts, index, FK ;
- contrôles d'orphelins sur 16 relations ;
- contrôles de doublons (candidature, présélection, rôle, permission, type de document, publication) ;
- contrôles de valeurs NULL sur les colonnes de jointure ;
- volumétrie exacte des 54 tables ;
- contrôles métier (offres publiées sans date, candidatures expirées, chemins de documents) ;
- inspection des données RBAC (10 rôles, 52 permissions, 162 accords).

### 11.2 Correspondance des 54 tables

Référentiels : `secteur`, `domaine`, `typecontrat`, `motifdecrochage`, `motifresiliation`, `typedocument`, `techniquelinguistique`, `prerequisformation`, `competence`, `metier`, `qualification`, `poste`, `critere`, `role`, `permission`, `utilisateur`, `agentfonea`, `notification`, `entreprise`, `diplomé`, `programme`.

Convention : `convention`, `resiliation`, `appartient_a`, `est_justifiee_par`.

Offres : `offresstage`, `publication`, `offre_competence`, `offre_prerequis`, `offre_image`, `est_soumise_a`, `vise`, `requiert_technique`, `requiert_prerequis`, `exige`, `necessite`, `developpe`.

Recrutement : `candidature`, `document`, `piece_a_joindre`, `preselection`, `selection`, `evaluer`, `lot_preselection`, `ligne_lot`, `entretien`.

Mise en stage / insertion : `miseenstage`, `decrochage`, `est_justifie_par`, `renouvellement`, `insertion`, `contrat`.

RBAC : `accorder`, `possede`.

### 11.3 Références de code utiles

| Sujet | Fichier / ligne |
|---|---|
| FK décrochage | `schema.sql:279-288`, `schema.sql:578` |
| Écriture `preselection.idLot` | `JdbcPreselectionRepository.java:21-24`, `:90` |
| Écriture `ligne_lot` | `JdbcLotPreselectionRepository.java:26-62`, `:89-100` |
| Écriture `decrochage.idMotifDecrochage` | `JdbcDecrochageRepository.java:15-22` |
| Table `est_justifie_par` | `JdbcDecrochageMotifRepository.java:15` (jamais appelé par un use case) |
| Doublon SQL candidature | `JdbcCandidatureRepository.java:48-61` |
| Méthode mal nommée | `JdbcCandidatureRepository.java:168` |
| Code mort liaisons | `JdbcLiaisonsTransversesRepository.java:33`, `LiaisonRepositories.java:16` |
| `Document` sans `idOffre` | `Document.java:5-20`, `TeleverserDocumentUseCase.java:65-72` |
| Chemins absolus | `StockageOffresLocal.java:39` |
| `notification.dateEnvoi` | `schema.sql:122`, `JdbcNotificationRepository.java:49` |
| Collision de racines | `application.properties:35`, `:37` |
| Tests vers base réelle | `src/test/resources/application.properties` |
| Table `Programme` isolée | `schema.sql:452-456`, `JdbcProgrammeRepository.java` |
| `TypeConvention` sans table | `TypeConvention.java:5`, `schema.sql:159` |
