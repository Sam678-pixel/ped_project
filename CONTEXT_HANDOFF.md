# CONTEXT_HANDOFF.md

> Document de passation pour un agent IA de code.
> Dernière mise à jour : 14 décembre 2026.
> Dépôt : `D:\projet_Soutenance\ped` — Windows, PowerShell.

---

## 1. Objectif & Périmètre actuel

### Projet

**PED – Programme Emploi-Diplômé** : backend REST pour le FONEA (Burundi). Il gère les conventions, les offres de stage, les candidatures, la présélection, la sélection, les entretiens, la mise en stage, l'insertion professionnelle, les notifications, les statistiques et l'authentification/RBAC.

**Aucun frontend n'est présent dans le dépôt** : les clients web/mobile sont externes.

### Résultat attendu à court terme

1. Committer les changements non commités.
2. Décider du repository/JDBC/mapper `Compte` et du branchement éventuel des modules A/B sur `compte`.
3. Ajouter ou non une réactivation de permission via l'API (`POST /api/permissions/{id}/activer`).
4. Trancher sur les correctifs d'audit restants (`AUDIT_BASE_DB.md`, section 5.1).
5. Trancher sur RG-68 (téléchargement authentifié des pièces) et le code mort `StockageDocument`.

### Hors périmètre immédiat

- Développement du frontend ou de l'application mobile.
- Migration des anciens documents de `storage/candidatures` vers `storage/offres`.

---

## 2. Architecture & Stack technique

### Stack

| Élément | Choix |
|---------|-------|
| Langage | Java 21 |
| Framework | Spring Boot 4.1.1 (`spring-boot-starter-webmvc`) |
| Build | Maven Wrapper (`mvnw.cmd`), hors-ligne avec `-o` |
| Persistance | Spring JDBC pur, pas de JPA/Hibernate |
| Base | MySQL / MariaDB `db_ped` en prod ; H2 2.2.224 pour les tests |
| Sécurité | Spring Security sans état, JWT HMAC, BCrypt, autorités `ROLE_*` et `PERM_*` |
| JSON | Jackson |
| Validation | `spring-boot-starter-validation` |
| Tests | JUnit 5, Mockito, AssertJ (`spring-boot-starter-test`) |

### Architecture en couches

```
Frontend / mobile
   │ HTTP JSON ou multipart + Authorization: Bearer <JWT>
   ▼
interfaceAdapter/controller/*Controller   ← contrat HTTP, DTO, @PreAuthorize
   ▼
usecase/*UseCase                          ← règles métier, @Transactional
   ▼
usecase/*Repository|*Stockage             ← interfaces (ports)
   ▼
infrastructure/persistence/repositories/Jdbc*   ← SQL
infrastructure/stockage/*                 ← fichiers
   ▼
MySQL / système de fichiers
```

### Arborescence des fichiers clés

```
src/main/java/fonea/ped/
├── PedApplication.java
├── entity/                        # modèle métier : entités, enums, exceptions
│   ├── convention/model/
│   ├── diplome/
│   ├── entreprise/
│   ├── exceptions/
│   ├── insertion/
│   ├── MiseEnStage/
│   ├── Offres/
│   ├── recrutement/
│   └── securite/
├── usecase/                       # cas d'usage, ports et services par objet métier
│   ├── compte/
│   ├── candidature/
│   ├── contrat/
│   ├── convention/
│   ├── diplome/
│   ├── entreprise/
│   ├── entretien/
│   ├── insertion/
│   ├── miseEnStage/
│   ├── notification/
│   ├── offres/
│   ├── parametres/
│   ├── permission/
│   ├── preselection/
│   ├── selection/
│   └── utilisateur/
├── interfaceAdapter/
│   ├── controller/                # contrôleurs REST + ApiDtos
│   ├── presenter/                 # presenters + view models
│   └── gateways/
└── infrastructure/
    ├── config/
    ├── persistence/
    ├── scheduling/
    ├── securite/
    ├── service/
    └── stockage/
```

### Configuration

- `server.port` non défini → **8080**. Base URL : `http://localhost:8080/api`.
- Base de données : `DB_URL`, `DB_USER`, `DB_PASSWORD` (défaut `jdbc:mysql://localhost:3306/db_ped`).
- Schéma : `spring.sql.init.mode=always`, `schema-locations=classpath:schema.sql` ; `schema.sql` est idempotent.
- JWT : `PED_SECRET`, `PED_EXPIRATION` (120 minutes par défaut).
- Stockage :
  - `ped.stockage.offres-dir` / `PED_STOCKAGE_OFFRES_DIR` — défaut `storage/offres`.
  - `ped.offre.image-dir` / `PED_OFFRE_IMAGE_DIR` — défaut `storage/offres`.
  - `ped.convention.pdf-dir` / `PED_CONVENTION_PDF_DIR`.
  - `ped.candidature.document-dir` / `PED_CANDIDATURE_DOCUMENT_DIR` — plus utilisé par le flux actif.
- `storage/` est dans `.gitignore`.
- **CORS** : aucun `CorsConfigurationSource` explicite ; `SecurityConfig` contient seulement `.cors(Customizer.withDefaults())`.

### Commandes

```powershell
# Compilation
.\mvnw.cmd -o -q -DskipTests compile

# Tests complets (référence actuelle : 461 tests, 0 échec)
.\mvnw.cmd -o clean test

# Démarrage
.\mvnw.cmd spring-boot:run
```

### Authentification

- Seule `POST /api/auth/login` est publique ; toutes les autres routes exigent un jeton.
- Header : `Authorization: Bearer <jeton>`.
- `GET /api/auth/moi` renvoie `idUtilisateur`, `email`, `role`, `autorites` (`ROLE_*` et `PERM_*`).
- Les autorités sont rechargées depuis la base à chaque requête par `JwtAuthenticationFilter` + `UtilisateurDetailsService`.

### Documentation existante

- `ped1.md` (**non suivi par Git**) : règles fonctionnelles ; section 2.9 = RG-59 à RG-71.
- `matrice-fonea.md` (**non suivi par Git**) : profils, permissions et annexe A « routes des 42 cas d'usage ».
- Pas de Swagger/OpenAPI dans `pom.xml`.

---

## 3. État d'avancement — Actions déjà réalisées

| Problème | Action | Résultat |
|----------|--------|----------|
| Gestion des fichiers par offre et candidature (RG-59 à RG-71) non implémentée | Implémentation de `StockageOffres` (port), `StockageOffresLocal` (implémentation), `InitialisationRepertoiresOffres` (backfill idempotent), branchement sur `CreerOffreUseCase`, `ModifierOffreUseCase`, `SupprimerOffreUseCase`, `TeleverserDocumentUseCase`, `PostulerUseCase`, `DocumentRepository.remplacerPrefixeChemin` | Fonctionnel et testé : 11 tests `StockageOffresLocalTest`, 4 tests de cas d'usage mis à jour |
| Routes de consultation manquantes | Ajout de `GET /api/offres?statut=EN_ATTENTE` et `GET /api/insertions/{idInsertion}` | 2 routes exposées, fonctionnelles |
| Modules A (utilisateurs), B (rôles), C (permissions) absents en REST | Implémentation de 15 méthodes statiques dans `AgentFonea` (A/B), 8 méthodes (C), contrôleurs `/api/utilisateurs`, `/api/roles`, `/api/permissions`, DTO dans `ApiDtos`, `Permission.actif`, `JdbcPermissionRepository` | Modules A/B/C implémentés et testés. Login utilisateur inactif refusé (401). Rôles/permissions inactifs ignorés par `UtilisateurDetailsService` |
| Table `compte` sans repository | Création de la classe domaine `Compte` (`idCompte`, `idAgent`, `login`, `password`, `profil`), tests `CompteTest` (7 cas) | Classe domaine prête, pas encore de repository/JDBC/mapper |
| Enrichissement `agentfonea` et base `db_ped` | Ajout `email`, `sexe`, `telephone`, `adresse` sur `agentfonea` ; création table `compte` ; FK manquante `decrochage.idMotifDecrochage → motifdecrochage` ; migration `schema.sql` appliquée sur `db_ped` | Base alignée, `schema.sql` idempotent, build vert |
| Package en vrac (domain, useCase, interfaceAdapters) | Restructuration : `domain` → `entity`, `useCase` → `usecase` (sous-packages par objet métier), `interfaceAdapters` → `interfaceAdapter` | 86 fichiers déplacés, `package` et imports mis à jour, compilation principale verte |
| Tests dispersés | Regroupement des 83 fichiers de test dans le package unique `fonea.ped.test` | Package de test unifié, build vert |
| Sécurité : pas de gestion d'activation | Ajout de `actif` sur `Utilisateur`, `Role`, `Permission` ; `UtilisateurDetailsService` ignore les inactifs | Login inactif refusé, autorités dynamiques depuis la base |

**Build de référence** : **461 tests, 0 échec** (`.\\mvnw.cmd -o clean test`).

---

## 4. État d'avancement — Parties partiellement faites / en cours

| Domaine | État | Commentaire |
|---------|------|-------------|
| Commit Git | Non fait | 18 fichiers suivis modifiés, 4 nouveaux fichiers Java/test, `ped1.md` et `matrice-fonea.md` non suivis. Aucun commit depuis `4fe6e98` |
| Module C (permissions) | Terminé côté domaine/REST/schéma/base | Pas d'endpoint de réactivation (uniquement SQL `UPDATE Permission SET actif = 1`) |
| `Compte` | Classe domaine créée | Pas encore de repository/JDBC/mapper ; modules A/B restent sur `Utilisateur`/`Role` |
| Routes de consultation | Implémentées | Pas encore ajoutées à `matrice-fonea.md` |
| Tests de contrôleur | Absents | Aucun test pour les 2 nouvelles routes ni pour les contrôleurs A/B/C |
| RG-68 (téléchargement documents) | Non implémenté | Aucun `GET` de document ; `ApiDtos.Document` expose un chemin absolu serveur |
| `StockageDocument` / `StockageDocumentLocal` | Code mort | Plus aucune référence active ; propriété `ped.candidature.document-dir` inutilisée |
| `ped1.md` / `matrice-fonea.md` | Untracked (`??`) | Non suivis par Git, à committer |

---

## 5. Problèmes ouverts & bugs

| # | Problème | Impact | Niveau |
|---|----------|--------|--------|
| 1 | **RG-68 non implémenté** — pas d'endpoint de téléchargement des pièces | Fuite d'information (chemin absolu exposé), client ne peut pas télécharger proprement | 🔴 Haute |
| 2 | **Code mort** : `StockageDocument` / `StockageDocumentLocal` | Dette de code, propriété inutile | 🟡 Moyenne |
| 3 | **Atomicité fichiers / base** | Divergence disque/base en cas d'échec SQL après opération fichier | 🟠 Moyenne |
| 4 | **Chemins absolus en base** | Déplacement de la racine rend les anciens chemins invalides | 🟠 Moyenne |
| 5 | **CORS absent** | Frontend sur autre domaine bloqué par le navigateur | 🟡 Moyenne |
| 6 | **Note obsolète `matrice-fonea.md`** (note n°10 lots) | Incohérence documentation/réalité | 🟡 Faible |
| 7 | **Migration email unique dans `schema.sql`** | Risque d'échec sur base réelle si doublons | 🟠 Moyenne |
| 8 | **État Git non commité** | Perte d'historique en cas de régression | 🔴 Haute |

---

## 6. Tâches à faire

| Tâche à faire | Recommandation | Valeur ajoutée |
|---------------|----------------|----------------|
| Committer les changements par lots logiques | 1 lot stockage + tests + config ; 1 lot routes de consultation ; 1 lot correction `schema.sql` ; 1 lot documentation (`ped1.md`, `matrice-fonea.md`) | Historique Git propre, traçabilité des modifications, possibilité de rollback |
| Décider du repository/JDBC/mapper `Compte` | Créer `CompteRepository` dans `usecase/compte/`, implémentation JDBC, mapper, puis brancher modules A/B sur `compte` si validé | Cohérence modèle sécurité, préparation à l'authentification par compte |
| Ajouter réactivation de permission via l'API | Créer `POST /api/permissions/{id}/activer` dans `PermissionController` | Éviter l'intervention SQL manuelle, meilleure expérience administrateur |
| Trancher sur les correctifs d'audit restants | Analyser `AUDIT_BASE_DB.md` §5.1 : `notification.dateEnvoi`, `Document.idOffre`, contraintes d'unicité, lots, `TypeConvention`, `Programme`, renommage `Diplomé`, PK UUID, `ON DELETE` | Robustesse de la base, cohérence des données, évolutivité |
| Implémenter RG-68 | Ajouter `GET /api/candidatures/{idCandidature}/documents/{idDocument}` avec permission, remplacer `cheminFichier` par URL relative dans `ApiDtos.Document` | Sécurité (plus de chemin absolu exposé), fonctionnalité téléchargement pour le client |
| Ajouter les tests de contrôleur manquants | Tests pour `GET /api/offres?statut=`, `GET /api/insertions/{id}`, contrôleurs A/B/C, RG-68 | Couverture de tests, non-régression |
| Mettre à jour la documentation | Annexe routes de consultation dans `matrice-fonea.md`, corriger note n°10, mettre à jour `ped1.md` | Documentation à jour pour l'équipe et le frontend |
| Nettoyer le code mort | Supprimer `StockageDocument`, `StockageDocumentLocal`, propriété `ped.candidature.document-dir` après vérification `grep` | Réduction de la dette technique, code plus lisible |
| Configurer CORS | Ajouter un `CorsConfigurationSource` ou proposer un proxy de développement | Frontend externe fonctionnel |
| Trancher sur la base cible | Décider entre `db_ped` (presque vide) et `ped_convention` (données réelles, schéma différent) | Orientation des futus développements et tests |

---

## 7. Prochaines étapes exactes

### Étape 1 — Vérifier l'état avant toute modification

```powershell
git status --short
git --no-pager diff --stat
.\mvnw.cmd -o clean test
```

Attendu : build vert, 461 tests, 0 échec.

### Étape 2 — Committer par lots logiques

Ne pas tout mettre dans un seul commit.

```powershell
# 1) Feature stockage + tests + config (RG-59 a RG-71)
git add <fichiers stockage>
git commit -m "Gestion des repertoires d'offres et dossiers de candidature (RG-59 a RG-71)"

# 2) Routes de consultation
git add src/main/java/fonea/ped/interfaceAdapter/controller/OffreController.java
         src/main/java/fonea/ped/interfaceAdapter/controller/InsertionController.java
git commit -m "Ajout du filtre des offres en attente et du detail d'une insertion"

# 3) Correction schema.sql (password, email unique)
git add src/main/resources/schema.sql
git commit -m "Corrige la colonne password et rend l'email utilisateur unique"

# 4) Documentation
git add ped1.md matrice-fonea.md
git commit -m "Documente les regles RG-59 a RG-71 et la matrice FONEA"
```

Vérifier avant chaque commit que `storage/` n'est pas ajouté.

### Étape 3 — Implémenter RG-68 (priorité fonctionnelle)

Cible : un endpoint authentifié qui renvoie le fichier binaire sans exposer de chemin serveur.

1. Ajouter `GET /api/candidatures/{idCandidature}/documents/{idDocument}` dans `RecrutementController` ou un nouveau `DocumentController`.
2. Permission : `PERM_CANDIDATURE_CONSULTER_DOSSIER` (vérifier la portée : diplômé propriétaire, entreprise destinataire, agent du lot, responsable, admin).
3. Vérifier le lien avec `CandidatureDocumentRepository.existe(idCandidature, idDocument)`.
4. Charger `Document` via `DocumentRepository.trouverParId(idDocument)`, puis `StockageOffres.lire(document.getCheminFichier())`.
5. Renvoyer `ResponseEntity<byte[]>` avec `Content-Type` déduit de l'extension et `Content-Disposition: inline`.
6. Modifier `ApiDtos.Document` : remplacer `cheminFichier` par une URL relative.
7. Mettre à jour les mappers et les tests concernés.
8. Mettre à jour `ped1.md` RG-68 (statut et description).

### Étape 4 — Ajouter les tests manquants

- Test de `GET /api/offres?statut=EN_ATTENTE` : statut valide, statut inconnu → 400, visibilité `EN_ATTENTE`.
- Test de `GET /api/insertions/{idInsertion}` : admin, entreprise propriétaire, diplômé propriétaire, 403, 404.
- Test RG-68 : document lié à la candidature, bon propriétaire, mauvais propriétaire → 403, document absent → 404.
- Vérifier la non-régression : `.\mvnw.cmd -o clean test`.

### Étape 5 — Mettre à jour la documentation

- Ajouter dans `matrice-fonea.md` une annexe « Routes de consultation ».
- Corriger la note n° 10 sur les lots.
- Mettre à jour la date en tête de `ped1.md` et `matrice-fonea.md`.

### Étape 6 — Nettoyage optionnel (après validation)

- Supprimer `StockageDocument`, `StockageDocumentLocal` et la propriété `ped.candidature.document-dir` s'ils sont réellement inutilisés.
- Vérifier avec `grep -R "StockageDocument" src` avant suppression.

### Étape 7 — Passation frontend

- Fournir un `API.md` avec : base URL, login, header JWT, exemples `fetch`, upload `FormData`, format d'erreur, dates ISO, SSE.
- Rappeler que le CORS n'est pas configuré côté backend ; proposer un proxy de développement ou une configuration CORS à valider.
- Ne pas exposer `cheminFichier` au frontend : attendre RG-68.

---

## 8. Notes importantes

- Les chemins cités dans les sections historiques datent d'avant la restructuration du 13/12/2026 (`domain` → `entity`, `useCase` → `usecase`, `interfaceAdapters/controllers` → `interfaceAdapter/controller`, etc.).
- `gh` n'est pas installé ; identité Git : `HABIMANA` / `bienaimehabimana032@gmail.com`.
- Maven en mode hors-ligne (`-o`) : ne pas ajouter de dépendance sans vérifier le dépôt local.
- `schema.sql` contient des instructions MySQL spécifiques (`ALTER ... MODIFY`, `PREPARE`/`EXECUTE`) ; les tests unitaires n'exécutent pas ce script.
