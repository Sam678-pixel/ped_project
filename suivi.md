# Suivi du projet — FONEA / PED

> **Fichier de pilotage, mis à jour en temps réel.**
> **Référentiel d'exigences :** `C:\Users\HABIMANA Bienaimé\Desktop\Etude\ped.md`
> **Dernière mise à jour :** 2026-11-11 00:26
> **Branche Git :** `master`

---

## 1. Résumé exécutif

Le backend est **compilable, testé et exécutable** : `.\mvnw.cmd clean test` → **207 tests, 0 échec**, et le flux
`convention → offre → publication → candidature → présélection → sélection → mise en stage → insertion`
fonctionne de bout en bout en HTTP.

En revanche, comparé au cahier des charges `ped.md`, **plusieurs exigences structurantes ne sont pas couvertes** :

| Thème | Verdict |
|---|---|
| Conventions (création, validation, résiliation, blocage des offres) | 🟡 Partiel — pas de modification, suppression, suspension, document |
| Offres (création, publication, critères) | 🟡 Partiel — pas de clôture/prolongation/expiration, pas de recherche |
| Recrutement (candidature, présélection, sélection) | 🟠 Lacunaire — statuts incomplets, pas de retrait/rejet/caduque, sélection attribuée au mauvais rôle |
| Mises en stage | 🟢 Quasi complet — acteur à confirmer (FONEA vs entreprise) |
| Insertion | 🟡 Partiel — écriture OK, aucune consultation |
| Notifications + webhook ACPE | 🔴 Absent (modèle et repository existent, jamais utilisés) |
| Authentification JWT access + refresh, logout | 🔴 Access token seulement |
| Gestion utilisateurs / rôles / comptes | 🔴 Absent (RBAC en lecture seule, 4 rôles au lieu de 9) |
| Statistiques / tableaux de bord | 🔴 Absent |
| Fichiers (documents, conventions, contrats) | 🔴 Absent (seulement des chemins textuels) |
| Traçabilité / journal d'audit | 🔴 Absent |

**Écart le plus critique :** la matrice des rôles du cahier des charges n'est pas respectée. Aujourd'hui
`SELECTION_FAIRE` est accordée à l'agent FONEA et **pas** à l'entreprise (contraire à BF08/RG-04), et
`CONVENTION_RESILIER` est accordée à l'agent FONEA et **pas** à l'entreprise (contraire à BF02).

---

## 2. Mode d'emploi de ce fichier

- **Section 3 — Journal** : trace horodatée de chaque action réalisée (audit, décision, modification, test).
  L'entrée la plus récente est en haut.
- **Section 5 — Conformité** : chaque exigence de `ped.md` avec son état (✅ conforme, 🟡 partiel, ❌ absent).
- **Section 6 — Décisions à trancher** : ambiguïtés du cahier des charges qui bloquent l'implémentation.
- **Section 7 — Backlog** : travail restant, priorisé, avec cases à cocher.
- Toute modification du code est répercutée ici **avant** et **après** l'action.

Légende : ✅ conforme · 🟡 partiel / à préciser · ❌ absent · 🔴 bloquant

---

## 3. Journal d'exécution

### 2026-11-11 00:26 — Audit de conformité initial
- Lecture intégrale de `ped.md` (objectifs, acteurs, 7 modules, matrice rôles/permissions, BF01–BF12, RG-01–RG-13, besoins non fonctionnels).
- Inventaire du code : 318 fichiers Java, 10 contrôleurs, 16 cas d'usage, 4 couches.
- Vérification de l'état de référence : `clean test` → **207 tests, 0 échec, BUILD SUCCESS**.
- Vérification du dépôt Git : branche `master`, 2 fichiers modifiés localement (`ConventionRowMappers`, `OffreRowMappers` — simples commentaires d'imports, **non touchés**), dossier `ECC/` non suivi.
- Relevé des écarts (voir section 5) et des ambiguïtés (section 6).
- Création de ce fichier `suivi.md`.

### Prochaine action prévue
- Attendre l'arbitrage des décisions de la section 6 avant toute modification du code.

---

## 4. État actuel vérifié

### 4.1 Technique

| Élément | Valeur |
|---|---|
| Java | 21 |
| Spring Boot | 4.1.1 (Spring MVC 7, Spring Security 7, Jackson 3 `tools.jackson.*`) |
| Persistance | JDBC (`spring-boot-starter-jdbc`) + HikariCP, MySQL `db_ped` |
| Schéma | `src/main/resources/schema.sql`, idempotent, rejoué à chaque démarrage |
| Sécurité | JWT HMAC-SHA256 maison, BCrypt, `@PreAuthorize`, contexte TBAC |
| Tests | 207 (178 domaine JUnit/AssertJ + 29 cas d'usage Mockito) |
| Build | `.\mvnw.cmd clean test` → BUILD SUCCESS |

### 4.2 API exposée aujourd'hui

| Méthode | Route | Rôle attendu |
|---|---|---|
| POST | `/api/auth/login` | public |
| GET | `/api/auth/moi` | authentifié |
| POST / GET | `/api/conventions`, `/api/conventions/{id}` | `CONVENTION_CREER` / `CONVENTION_LIRE` |
| POST | `/api/conventions/{id}/valider` | `CONVENTION_VALIDER` |
| POST | `/api/conventions/{id}/resilier` | `CONVENTION_RESILIER` |
| POST / GET | `/api/offres`, `/api/offres/{id}` | `OFFRE_CREER` / `OFFRE_LIRE` |
| POST | `/api/offres/{id}/publier` | `OFFRE_PUBLIER` |
| POST / GET | `/api/candidatures`, `/api/candidatures/{id}` | `CANDIDATURE_DEPOSER` / `CANDIDATURE_LIRE` |
| POST | `/api/candidatures/{id}/preselectionner` | `PRESELECTION_FAIRE` |
| POST | `/api/preselections/{id}/selectionner` | `SELECTION_FAIRE` |
| GET | `/api/preselections`, `/api/preselections/{id}` | `PRESELECTION_FAIRE` |
| GET | `/api/selections`, `/api/selections/{id}` | `SELECTION_FAIRE` |
| POST / GET | `/api/mises-en-stage`, `/api/mises-en-stage/{id}` | `STAGE_GERER` / `STAGE_LIRE` |
| POST | `/api/mises-en-stage/{id}/demarrer` · `/terminer` · `/decrochage` · `/renouvellement` | `STAGE_GERER` |
| POST | `/api/insertions` | `INSERTION_FAIRE` |
| POST | `/api/diplomes`, `/api/entreprises` | `DIPLOME_CREER`, `ENTREPRISE_CREER` |
| GET | `/api/referentiel/{secteurs,domaines,types-contrat,types-document,motifs-decrochage,motifs-resiliation,programmes}` | `REFERENTIEL_LIRE` |

### 4.3 Rôles et permissions seedés

- **Rôles (4)** : `ROL_ADMIN`, `ROL_AGENT_FONEA`, `ROL_ENTREPRISE`, `ROL_DIPLOME`.
- **Permissions (19)** : `ADMIN_TOTAL`, `CONVENTION_{CREER,VALIDER,RESILIER,LIRE}`, `OFFRE_{CREER,PUBLIER,LIRE}`,
  `CANDIDATURE_{DEPOSER,LIRE}`, `PRESELECTION_FAIRE`, `SELECTION_FAIRE`, `STAGE_{GERER,LIRE}`,
  `INSERTION_FAIRE`, `REFERENTIEL_{LIRE,GERER}`, `DIPLOME_CREER`, `ENTREPRISE_CREER`.
- **Affectations actuelles** (à comparer à la matrice de `ped.md`) :
  - `ROL_ADMIN` : toutes les permissions (`ADMIN_TOTAL` + les 18 autres).
  - `ROL_AGENT_FONEA` : valider/résilier/lire convention, créer/publier/lire offre, lire candidature,
    présélectionner, **sélectionner**, lire stage, référentiel, créer diplôme/entreprise.
  - `ROL_ENTREPRISE` : créer/lire convention, créer/lire offre, lire candidature, gérer/lire stage,
    insertion, lire référentiel.
  - `ROL_DIPLOME` : déposer/lire candidature, lire offre, lire référentiel.

---

## 5. Conformité détaillée au cahier des charges

### 5.1 Module Conventions

| Exigence (`ped.md`) | État | Détail |
|---|---|---|
| Enregistrer une convention (taux FONEA / entreprise) | ✅ | `POST /api/conventions`, statut forcé `BROUILLON` |
| Consulter une convention | ✅ | `GET /api/conventions`, `GET /api/conventions/{id}` |
| Rechercher une convention | ❌ | Aucun filtre (entreprise, statut, date, mot-clé) |
| Suivre le statut | 🟡 | Statut renvoyé, mais aucun historique de transitions |
| Activer une convention | ✅ | via `POST /{id}/valider` |
| Suspendre / réactiver | 🟡 | Méthodes domaine `suspendre()`/`activer()` présentes, **aucun endpoint** |
| Résilier avec motif + initiateur | ✅ | `POST /{id}/resilier` — mais **mauvais rôle** (voir 5.8) |
| Clôturer automatiquement les offres liées | ✅ | `ResilierConventionUseCase` passe les offres en `ANNULEE` |
| Bloquer toute nouvelle offre après résiliation | ✅ | `CreerOffreUseCase` exige une convention `ACTIVE` |
| Pas de date d'expiration (RG-01) | 🟡 | Aucune date d'expiration, mais l'enum contient `EXPIREE` (contradiction) |
| Créer / supprimer / modifier (BF01) | 🟡 | Création OK ; **suppression et modification absentes** |
| Téléverser / télécharger la convention signée | ❌ | Aucun stockage de fichier |

### 5.2 Module Offres

| Exigence | État | Détail |
|---|---|---|
| Créer une offre (intitulé, description, ville, durée, places, domaine, poste) | ✅ | `POST /api/offres` |
| Critères + compétences + qualifications | ✅ | Tables de liaison persistées |
| Publier avec date de publication et d'expiration | ✅ | `POST /{id}/publier` |
| Prolonger une offre | ❌ | Absent |
| Expirer une offre | ❌ | Aucun traitement de la date d'expiration |
| Clôturer une offre | 🟡 | Méthode domaine `cloturer()`, **aucun endpoint** |
| Consulter les offres (diplômé) | ✅ | `GET /api/offres` (publiées uniquement pour un diplômé) |
| Rechercher les offres | ❌ | Aucun filtre / pagination |
| Modifier une offre | ❌ | Absent (BF04 : une offre publiée ne doit pas être modifiable — la règle est respectée *de facto*, mais la modification des brouillons manque) |
| Supprimer une offre | ❌ | Absent |
| « Le nombre de places n'est pas contrôlé par FONEA » | 🟡 | `nbrePlaces > 0` est aujourd'hui obligatoire |

### 5.3 Module Recrutement

| Exigence | État | Détail |
|---|---|---|
| Déposer une candidature avec documents | 🟡 | `POST /api/candidatures` ; seuls `CV` + `IDENTITE` sont exigés |
| Documents attendus : CV, CNI, diplôme, récépissé, lettre de motivation | ❌ | `RECEPISSE` absent du référentiel ; pas de téléversement |
| Suivre le statut de sa candidature | ✅ | `GET /api/candidatures`, `/{id}` |
| Retirer sa candidature | ❌ | Méthode `retirer()` commentée, aucun endpoint |
| Vérifier la recevabilité (FONEA) | ❌ | Absent |
| Présélectionner selon les critères de l'offre | 🟡 | Présélection manuelle OK ; **aucune évaluation des critères** |
| Rejeter une candidature | 🟡 | Méthode domaine `rejeter()`, aucun cas d'usage |
| Marquer comme caduque | ❌ | Statut absent |
| Sélectionner (entreprise, après entretien) | ❌ | **`SELECTION_FAIRE` n'est pas accordée à `ROL_ENTREPRISE`** (BF08/RG-04 violés) |
| Supprimer un processus (présélection → mise en stage) | ❌ | Absent |
| Statuts : En_attente, Preselectionne, Selectionne, Valide, Rejete, Retirer, Caduque | 🟡 | Enum actuel : `EN_COURS`, `PRESELECTIONNEE`, `REJETEE`, `RETIREE`, `SELECTIONNEE` — `VALIDE` et `CADUQUE` manquent, nommage différent |
| RG-06 : une seule offre à la fois | ❌ | Seul le doublon sur une même offre est bloqué |
| Assistant IA d'aide à la présélection | ❌ | Non commencé (mentionné comme « conception » dans `ped.md`) |

### 5.4 Module Mises en stage

| Exigence | État | Détail |
|---|---|---|
| Démarrer un stage à partir d'une sélection | ✅ | `POST /api/mises-en-stage` puis `POST /{id}/demarrer` |
| Suivre un stage en cours | ✅ | `GET /api/mises-en-stage`, `/{id}` |
| Renouveler un stage (nouvelles dates) | ✅ | `POST /{id}/renouvellement` |
| Déclarer un décrochage avec motif | ✅ | `POST /{id}/decrochage` |
| Terminer un stage | ✅ | `POST /{id}/terminer` |
| RG-09 : le FONEA gère la mise en stage | ❌ | Aujourd'hui c'est `ROL_ENTREPRISE` (`PERM_STAGE_GERER`) |
| RG-10 : un seul stage par entreprise (renouvellement possible) | ❌ | Seul le doublon par sélection est bloqué |

### 5.5 Module Insertion

| Exigence | État | Détail |
|---|---|---|
| Enregistrer l'embauche (date, type de contrat, poste) | ✅ | `POST /api/insertions` |
| Un seul contrat par insertion (RG-08) | ✅ | Une insertion par mise en stage, un contrat par insertion |
| Consulter / trier / calculer les insertions | ❌ | Aucun `GET` (la route renvoie 405) |

### 5.6 Module Notifications

| Exigence | État | Détail |
|---|---|---|
| Alerter sur les changements de statut | ❌ | `Notification` + `JdbcNotificationRepository` existent, **jamais appelés** |
| Envoi web + mobile | ❌ | Aucun endpoint, aucun push |
| Webhook ACPE | ❌ | Absent |

### 5.7 Module Transverse

| Exigence | État | Détail |
|---|---|---|
| JWT access + refresh tokens | ❌ | Access token uniquement |
| Déconnexion | ❌ | Absente (pas de révocation) |
| Rafraîchissement | ❌ | Absent |
| Gestion des utilisateurs (créer, modifier, supprimer, rôle) | ❌ | Aucun contrôleur ni cas d'usage |
| Gestion des comptes diplômés / entreprises | 🟡 | Création de profil seulement ; **pas d'inscription autonome du diplômé** |
| Référentiels : secteur, domaine, métier, qualification, compétence, poste, types de contrat, motifs | 🟡 | Lecture seule pour 7 référentiels ; métier/qualification/compétence/poste non exposés ; **aucun CRUD** |
| Tableaux de bord et statistiques | ❌ | Absent |
| Traçabilité / journal d'audit | ❌ | Logs techniques seulement |
| Sauvegarde des fichiers | ❌ | Seuls des chemins textuels sont stockés |

### 5.8 Matrice rôles / permissions

Rôles attendus par `ped.md` : **Entreprise, Secrétaire DG, DG, Agent publication, Gestionnaire compte,
Diplômé, Agent ACPE, Agent Présélection, Admin**.
Rôles implémentés : **4** (`ADMIN`, `AGENT_FONEA`, `ENTREPRISE`, `DIPLOME`).

| Règle de la matrice | État actuel | Verdict |
|---|---|---|
| Convention · Créer = Secrétaire DG, DG | accordée à `ENTREPRISE` | ❌ |
| Convention · Supprimer / Modifier = DG | absent | ❌ |
| Convention · Résilier = Entreprise, DG | accordée à `AGENT_FONEA` (et pas à `ENTREPRISE`) | ❌ |
| Convention · Consulter = Entreprise, Secrétaire DG, DG | accordée à Entreprise, Agent, Admin | 🟡 |
| Convention · Télécharger = Entreprise, DG | absent | ❌ |
| Offre · Publier / Modifier / Supprimer = Agent publication | accordée à `AGENT_FONEA` (rôle générique) | 🟡 |
| Offre · Afficher = Agent publication, Gestionnaire compte, Diplômé, ACPE, Agent Présélection | accordée à Entreprise, Agent, Diplômé, Admin | 🟡 |
| Offre · Postuler = Diplômé | ✅ | ✅ |
| Présélection · Faire = Agent Présélection | accordée à `AGENT_FONEA` | 🟡 |
| Sélection · Faire = Entreprise | accordée à `AGENT_FONEA` | ❌ |
| Mise en stage · Faire = Agent Présélection | accordée à `ENTREPRISE` | ❌ |
| Décrocher = Gestionnaire compte | accordée à `ENTREPRISE` | ❌ |
| Contrat · Créer / Envoyer = Entreprise | `INSERTION_FAIRE` à Entreprise | ✅ |
| Contrat · Consulter = Entreprise, Gestionnaire compte, ACPE | absent | ❌ |
| Notification · Envoyer / Recevoir = Entreprise, Gestionnaire compte, Admin | absent | ❌ |
| Utilisateur · Créer = Diplômé, Admin ; Modifier/Supprimer/Droits = Admin | absent | ❌ |
| Compte · Connexion / Déconnexion / Modifier = tous | connexion ✅, déconnexion ❌ | 🟡 |
| Admin = gestionnaire de comptes (pas super-utilisateur) | `ADMIN_TOTAL` sur tout | ❌ |

> **Point d'attention :** la matrice du cahier des charges donne à l'Admin un périmètre **limité** (utilisateurs,
> notifications, compte), alors que le code en fait un super-utilisateur. Il faut trancher (voir section 6).

---

## 6. Décisions à trancher (bloquantes)

Ces ambiguïtés viennent de contradictions internes à `ped.md` ou d'un écart avec le flux déjà validé.
**Aucune modification de code ne sera faite sur ces points sans arbitrage.**

| # | Question | Options | Impact |
|---|---|---|---|
| D1 | **Qui crée la convention ?** | (a) Secrétaire DG / DG (matrice) · (b) Entreprise (flux déjà validé) | Rôles + permissions `CONVENTION_CREER` |
| D2 | **Qui met en stage ?** | (a) Agent Présélection FONEA (RG-09 + matrice) · (b) Entreprise (code actuel) | `STAGE_GERER` + contrôle de propriété |
| D3 | **Qui déclare le décrochage ?** | (a) Gestionnaire de compte (matrice) · (b) Entreprise (code actuel) | `STAGE_GERER` |
| D4 | **L'Admin est-il super-utilisateur ?** | (a) Oui (`ADMIN_TOTAL`) · (b) Non, périmètre limité (matrice) | Toute la sécurité |
| D5 | **RG-06 « une seule offre à la fois »** | (a) une seule candidature active, toutes offres confondues · (b) une seule par offre | `PostulerUseCase` |
| D6 | **Statut `VALIDE`** | Qui le pose ? Après sélection ? Après entretien ? | Enum + transitions |
| D7 | **Statut `CADUQUE`** | Déclenché par expiration de l'offre ? Par le FONEA ? | Enum + traitement planifié |
| D8 | **Sélection par l'entreprise** | Confirmer que `SELECTION_FAIRE` doit passer de l'agent à l'entreprise | Correction P0 |
| D9 | **Documents obligatoires** | Les 5 types (CV, CNI, diplôme, récépissé, lettre) ou seulement CV + CNI ? | `sontDocumentsComplets()` |
| D10 | **Résiliation** | L'entreprise peut-elle résilier seule (BF02) ou seulement le DG ? | Permissions |

---

## 7. Backlog priorisé

### P0 — Bloquants fonctionnels et de sécurité

- [ ] **P0-1** Corriger la matrice des rôles : créer les 9 rôles du cahier des charges (ou justifier un regroupement) et rattacher les permissions conformément au tableau.
- [ ] **P0-2** Accorder `SELECTION_FAIRE` à l'entreprise et la retirer à l'agent FONEA (BF08, RG-04).
- [ ] **P0-3** Accorder `CONVENTION_RESILIER` à l'entreprise (BF02) selon l'arbitrage D10.
- [ ] **P0-4** Ajouter le **refresh token** + **logout** + endpoint de rafraîchissement (JWT hybride).
- [ ] **P0-5** Émettre des **notifications** sur les transitions clés (candidature, convention, offre, stage) et exposer `GET /api/notifications`, `POST /{id}/lue`.
- [ ] **P0-6** Trancher et appliquer D2/D3 (mise en stage et décrochage) — sinon RG-09 et la matrice restent faux.
- [ ] **P0-7** RG-06 : bloquer une nouvelle candidature si le diplômé a déjà une candidature active (selon D5).
- [ ] **P0-8** RG-10 : empêcher une deuxième mise en stage du même diplômé dans la même entreprise (hors renouvellement).

### P1 — Fonctionnalités cœur manquantes

- [ ] **P1-1** Conventions : `PUT /api/conventions/{id}` (brouillon), `DELETE`, `POST /{id}/suspendre`, `POST /{id}/reactiver`.
- [ ] **P1-2** Offres : `PUT /api/offres/{id}` (brouillon uniquement, BF04), `DELETE`, `POST /{id}/cloturer`, `POST /{id}/prolonger`, expiration automatique.
- [ ] **P1-3** Candidatures : `POST /{id}/retirer`, `POST /{id}/rejeter`, `POST /{id}/caduque`, `POST /{id}/recevabilite`.
- [ ] **P1-4** Statuts de candidature complets : `EN_ATTENTE`, `PRESELECTIONNEE`, `SELECTIONNEE`, `VALIDEE`, `REJETEE`, `RETIREE`, `CADUQUE` + transitions testées.
- [ ] **P1-5** Documents : ajouter le type `RECEPISSE`, aligner les documents obligatoires (D9), upload/download multipart.
- [ ] **P1-6** Insertions : `GET /api/insertions`, `GET /api/insertions/{id}`, `GET /api/insertions/{id}/contrat` (filtrés par entreprise).
- [ ] **P1-7** Gestion des utilisateurs : `GET/POST/PUT/DELETE /api/utilisateurs`, attribution de rôle, activation/désactivation.
- [ ] **P1-8** Inscription autonome du diplômé : `POST /api/auth/inscription` créant `Utilisateur` + `Diplome` en une transaction.
- [ ] **P1-9** Suppression d'un processus de recrutement (présélection → mise en stage) par le responsable.

### P2 — Consolidation

- [ ] **P2-1** Statistiques : `GET /api/statistiques` (candidatures, stages, insertions, décrochages, taux d'insertion) + export CSV.
- [ ] **P2-2** Recherche et filtres sur les listes (conventions, offres, candidatures, stages) + pagination.
- [ ] **P2-3** Webhook ACPE : émission signée des événements (convention, stage, insertion).
- [ ] **P2-4** Journal d'audit des actions sensibles (qui, quoi, quand, sur quelle ressource).
- [ ] **P2-5** Référentiels : CRUD complet (secteur, domaine, métier, qualification, compétence, poste, types, motifs) + endpoints manquants.
- [ ] **P2-6** Téléversement/stockage des fichiers (conventions signées, documents, contrats, certificats de fin de stage).

### P3 — Options / recherche

- [ ] **P3-1** Assistant IA d'aide à la présélection (scoring des candidatures vs critères de l'offre, validation humaine).
- [ ] **P3-2** Client mobile (React Native) — hors périmètre backend, mais l'API doit rester compatible.
- [ ] **P3-3** Frontend React — hors périmètre de ce dépôt.

### Dette technique

- [ ] **DT-1** `StatutConvention.EXPIREE` contredit RG-01 : supprimer ou documenter.
- [ ] **DT-2** `nbrePlaces > 0` obligatoire alors que « le nombre de places n'est pas contrôlé par FONEA ».
- [ ] **DT-3** Nettoyer les blocs de code commenté (`Candidature.retirer`, imports morts, `LiaisonRepositories`).
- [ ] **DT-4** Ajouter des tests d'intégration HTTP (MockMvc) sur les parcours critiques.
- [ ] **DT-5** Documenter l'API (OpenAPI/Swagger).

---

## 8. Risques et points de vigilance

| Risque | Impact | Mitigation |
|---|---|---|
| Matrice des rôles non conforme | Démonstration de soutenance contredite par le cahier des charges | Traiter P0-1 à P0-3 en priorité |
| Absence de refresh token | Sessions expirées brutalement, pas de déconnexion | P0-4 |
| Notifications jamais émises | Exigence BF09 non démontrable | P0-5 |
| Mise en stage par le mauvais acteur | RG-09 faux | Décision D2 |
| Aucune statistique | Exigence BF12 (valeur de la thèse) non démontrable | P2-1 |
| Pas de gestion des utilisateurs | BF10 non démontrable | P1-7 |
| Pas d'upload de fichiers | Exigences « téléverser / télécharger » non démontrables | P1-5 / P2-6 |
| Base de démonstration polluée par les tests | Scénario de soutenance confus | Prévoir un script de réinitialisation |

---

## 9. Historique des mises à jour de ce fichier

| Date | Auteur | Nature |
|---|---|---|
| 2026-11-11 00:26 | Agent | Création du fichier, audit initial et backlog |
