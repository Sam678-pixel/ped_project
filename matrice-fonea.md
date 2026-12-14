# Matrice FONEA × cas d’usage

**Projet** : PED – Programme Emploi-Diplômé
**Date** : 10 décembre 2026
**Sources** : base `db_ped` (MariaDB 10.4.32) pour les rôles et permissions ; `@PreAuthorize` des contrôleurs pour les permissions réellement vérifiées ; code `*UseCase` pour le rattachement route → cas d’usage.
**Périmètre** : les 8 profils qui travaillent au FONEA. Les profils `ENTREPRISE` et `DIPLOME` sont externes et traités séparément (annexe B).

## Légende

| Symbole | Signification |
| --- | --- |
| ✅ | Le profil possède la permission **et** elle est vérifiée par un `@PreAuthorize` |
| ○ | Le profil possède la permission, mais **aucun code ne la vérifie** (permission déclarative) |
| – | Permission absente du rôle : l’appel renvoie **403** |
| Système | Cas d’usage exécuté par un planificateur, sans utilisateur |

---

## 1. Les profils FONEA

| Profil | Code du rôle | Permissions | Cas d’usage métier | Compte existant |
| --- | --- | ---: | ---: | --- |
| Administrateur | `ADMIN` | 52 | 40 | oui — `admin@fonea.bi` (AGT_ADMIN) |
| Responsable de présélection | `RESPONSABLE_PRESELECTION` | 15 | 7 | non |
| Agent de publication | `AGENT_PUBLICATION` | 11 | 6 | non |
| DG | `DG` | 15 | 5 | non |
| Directeur de la Publication | `DIRECTEUR_PUBLICATION` | 11 | 4 | non |
| Agent de présélection | `AGENT_PRESELECTION` | 9 | 3 | oui — `agent@fonea.bi` (AGT_DEMO, Ndayishimiye Claude) |
| Secrétaire DG | `SECRETAIRE_DG` | 8 | 1 | non |
| Gestionnaire de compte | `GESTIONNAIRE_COMPTE` | 5 | 0 | non |

Fiches `AgentFonea` réellement enregistrées :

```
AGT_ADMIN | FONEA Administrateur       | Administrateur     | admin@fonea.bi | ADMIN
AGT_DEMO  | Ndayishimiye Claude        | Agent de placement | agent@fonea.bi | AGENT_PRESELECTION
```

---

## 2. Matrice principale — 42 cas d’usage

| N° | Cas d’usage | Module | Permission | Admin | Resp. prés. | Ag. pub. | DG | Dir. pub. | Ag. prés. | Sec. DG | Gest. cpt | Système |
| ---: | --- | --- | --- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| 1 | `CreerOffreUseCase` | Offres | `OFFRE_CREER` | ✅ | – | ✅ | – | – | – | – | – | – |
| 2 | `SoumettreOffreUseCase` | Offres | `OFFRE_SOUMETTRE` | ✅ | – | ✅ | – | – | – | – | – | – |
| 3 | `ValiderOffreUseCase` | Offres | `OFFRE_VALIDER` | ✅ | – | – | – | ✅ | – | – | – | – |
| 4 | `SuspendreOffreUseCase` | Offres | `OFFRE_SUSPENDRE` | ✅ | – | – | – | ✅ | – | – | – | – |
| 5 | `RetirerOffreUseCase` | Offres | `OFFRE_RETIRER` | ✅ | – | – | – | ✅ | – | – | – | – |
| 6 | `ModifierOffreUseCase` | Offres | `OFFRE_MODIFIER` | ✅ | – | ✅ | – | – | – | – | – | – |
| 7 | `SupprimerOffreUseCase` | Offres | `OFFRE_SUPPRIMER` | ✅ | – | ✅ | – | – | – | – | – | – |
| 8 | `AjouterImageOffreUseCase` | Offres | `OFFRE_MODIFIER` | ✅ | – | ✅ | – | – | – | – | – | – |
| 9 | `SupprimerImageOffreUseCase` | Offres | `OFFRE_MODIFIER` | ✅ | – | ✅ | – | – | – | – | – | – |
| 10 | `CloturerOffresUseCase` | Offres | — | – | – | – | – | – | – | – | – | ✅ |
| 11 | `PreselectionnerUseCase` | Recrutement | `PRESELECTION_FAIRE` | ✅ | – | – | – | – | ✅ | – | – | – |
| 12 | `ProposerRepartitionPreselectionUseCase` | Recrutement | `PRESELECTION_REPARTIR` | ✅ | ✅ | – | – | – | – | – | – | – |
| 13 | `RepartirPreselectionUseCase` | Recrutement | `PRESELECTION_REPARTIR` | ✅ | ✅ | – | – | – | – | – | – | – |
| 14 | `ValiderLotPreselectionUseCase` | Recrutement | `PRESELECTION_FAIRE` | ✅ | – | – | – | – | ✅ | – | – | – |
| 15 | `ValiderPreselectionOffreUseCase` | Recrutement | `PRESELECTION_VALIDER` | ✅ | ✅ | – | – | – | – | – | – | – |
| 16 | `CaducitePreselectionsUseCase` | Recrutement | — | – | – | – | – | – | – | – | – | ✅ |
| 17 | `RejeterCandidatureUseCase` | Recrutement | `CANDIDATURE_REJETER` | ✅ | ✅ | – | – | – | ✅ | – | – | – |
| 18 | `RetirerCandidatureUseCase` | Recrutement | `CANDIDATURE_RETIRER` | ✅ | – | – | – | – | – | – | – | – |
| 19 | `TeleverserDocumentUseCase` | Recrutement | `CANDIDATURE_DEPOSER` | ✅ | – | – | – | – | – | – | – | – |
| 20 | `PlanifierEntretienUseCase` | Recrutement | `SELECTION_PLANIFIER_ENTRETIEN` | ✅ | – | – | – | – | – | – | – | – |
| 21 | `ReporterEntretienUseCase` | Recrutement | `SELECTION_PLANIFIER_ENTRETIEN` | ✅ | – | – | – | – | – | – | – | – |
| 22 | `AnnulerEntretienUseCase` | Recrutement | `SELECTION_PLANIFIER_ENTRETIEN` | ✅ | – | – | – | – | – | – | – | – |
| 23 | `SelectionnerUseCase` | Recrutement | `SELECTION_FAIRE` | ✅ | – | – | – | – | – | – | – | – |
| 24 | `ValiderSelectionUseCase` | Recrutement | `SELECTION_FAIRE` | ✅ | – | – | – | – | – | – | – | – |
| 25 | `AnnulerSelectionUseCase` | Recrutement | `SELECTION_ANNULER` | ✅ | – | – | – | – | – | – | – | – |
| 26 | `MettreEnStageUseCase` | Mise en stage | `MISE_EN_STAGE_FAIRE` | ✅ | ✅ | – | – | – | – | – | – | – |
| 27 | `DemarrerStageUseCase` | Mise en stage | `MISE_EN_STAGE_TERMINER` | ✅ | – | – | – | – | – | – | – | – |
| 28 | `TerminerStageUseCase` | Mise en stage | `MISE_EN_STAGE_TERMINER` | ✅ | – | – | – | – | – | – | – | – |
| 29 | `DeclarerDecrochageUseCase` | Mise en stage | `MISE_EN_STAGE_DECROCHAGE` | ✅ | – | – | – | – | – | – | – | – |
| 30 | `RenouvelerStageUseCase` | Mise en stage | `MISE_EN_STAGE_RENOUVELER` | ✅ | – | – | – | – | – | – | – | – |
| 31 | `AnnulerMiseEnStageUseCase` | Mise en stage | `MISE_EN_STAGE_ANNULER` | ✅ | ✅ | – | – | – | – | – | – | – |
| 32 | `InsererUseCase` | Insertion | `CONTRAT_CREER` | ✅ | – | – | – | – | – | – | – | – |
| 33 | `AccepterContratUseCase` | Insertion | `CONTRAT_ACCEPTER` | ✅ | – | – | – | – | – | – | – | – |
| 34 | `RefuserContratUseCase` | Insertion | `CONTRAT_ACCEPTER` | ✅ | – | – | – | – | – | – | – | – |
| 35 | `CreerConventionUseCase` | Convention | `CONVENTION_CREER` | ✅ | – | – | ✅ | – | – | ✅ | – | – |
| 36 | `ValiderConventionUseCase` | Convention | `CONVENTION_ACTIVER` | ✅ | – | – | ✅ | – | – | – | – | – |
| 37 | `ResilierConventionUseCase` | Convention | `CONVENTION_RESILIER` | ✅ | – | – | ✅ | – | – | – | – | – |
| 38 | `SupprimerConventionUseCase` | Convention | `CONVENTION_SUPPRIMER` | ✅ | – | – | ✅ | – | – | – | – | – |
| 39 | `CreerDiplomeUseCase` | Diplômé | `UTILISATEUR_CREER` | ✅ | – | – | – | – | – | – | – | – |
| 40 | `PostulerUseCase` | Diplômé | `CANDIDATURE_DEPOSER` | ✅ | – | – | – | – | – | – | – | – |
| 41 | `CreerEntrepriseUseCase` | Entreprise | `UTILISATEUR_CREER` | ✅ | – | – | – | – | – | – | – | – |
| 42 | `StatistiquesUseCase` | Statistiques | `STATISTIQUES_CONSULTER` | ✅ | ✅ | – | ✅ | ✅ | – | – | – | – |

> Les lignes marquées « Admin seul » ne signifient pas « seul utilisateur de la plateforme » : plusieurs de ces cas d’usage sont portés par `ENTREPRISE` ou `DIPLOME` (annexe B).

---

## 3. Matrice des consultations et services transverses

| Capacité | Permission | Admin | Resp. prés. | Ag. pub. | DG | Dir. pub. | Ag. prés. | Sec. DG | Gest. cpt |
| --- | --- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| Lister/consulter les offres, lister les images, télécharger une image | `OFFRE_CONSULTER` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Voir les offres à l’état `EN_ATTENTE` | `OFFRE_VOIR_EN_ATTENTE` | ○ | – | ○ | ○ | ○ | – | – | – |
| Lister/consulter les candidatures et les présélections | `CANDIDATURE_CONSULTER_DOSSIER` | ✅ | ✅ | – | – | – | ✅ | – | – |
| Lister les lots d’une offre | `PRESELECTION_FAIRE` | ✅ | – | – | – | – | ✅ | – | – |
| Consulter ses propres lots | `PRESELECTION_FAIRE` | ✅ | – | – | – | – | ✅ | – | – |
| Lister/consulter les sélections et les entretiens | `SELECTION_CONSULTER` | ✅ | ✅ | – | – | – | – | – | – |
| Lister/consulter les mises en stage | `MISE_EN_STAGE_CONSULTER` | ✅ | ✅ | – | – | – | – | – | – |
| Lister/consulter les conventions, télécharger le PDF | `CONVENTION_CONSULTER` / `CONVENTION_TELECHARGER` | ✅ | – | – | ✅ | – | – | ✅ | – |
| Lister/consulter les contrats et les insertions | `CONTRAT_CONSULTER` | ✅ | – | – | – | – | – | – | – |
| Notifications : liste, flux SSE, compteur, marquer lue, supprimer | `NOTIFICATION_RECEVOIR` | ✅ | ✅ | ✅ | – | ✅ | ✅ | – | – |
| Référentiels : secteurs, domaines, programmes, types, motifs | `REFERENTIEL_CONSULTER` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Compte : connexion, déconnexion, modification | `CONNEXION` / `DECONNEXION` / `COMPTE_MODIFIER` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Profil courant — `GET /api/auth/moi` | aucune (authentifié) | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |

---

## 4. Récapitulatif chiffré

| Profil | Cas d’usage métier | Consultations ✅ | Total des capacités |
| --- | ---: | ---: | ---: |
| Admin | 40 | 12 | 52 |
| Responsable de présélection | 7 | 8 | 15 |
| Agent de publication | 6 | 5 | 11 |
| DG | 5 | 5 | 10 |
| Directeur de la Publication | 4 | 5 | 9 |
| Agent de présélection | 3 | 8 | 11 |
| Secrétaire DG | 1 | 5 | 6 |
| Gestionnaire de compte | 0 | 4 | 4 |
| **Total des affectations** | **66** | **52** | **118** |

> Les consultations comptent uniquement les ✅ du tableau 3. La ligne `OFFRE_VOIR_EN_ATTENTE` (○, permission déclarative) et les capacités non autorisées ne sont pas comptées.

```
Cas d’usage recensés     42  (40 exposés en HTTP + 2 planifiés)
Profils FONEA             8
Profils avec un compte    2
Cas d’usage sans porteur  0  (chacun a au moins un profil autorisé)
```

---

## 5. Observations

1. **Deux comptes seulement.** Sur 8 profils FONEA, seuls l’Administrateur et l’Agent de présélection peuvent se connecter. Les 6 autres profils ont des permissions mais **aucun compte ni fiche `AgentFonea`** : leurs cas d’usage sont inexerçables en l’état.
2. **Divergence avec `ped1.md`.** La matrice du document accorde `NOTIFICATION_RECEVOIR` au DG, au Secrétaire DG et au Gestionnaire de compte, alors que la base ne la leur donne **pas** : ces trois profils reçoivent un 403 sur `/api/notifications`.
3. **Colonne Admin vide dans `ped1.md`.** Le document affiche `–` pour l’Administrateur, alors qu’en base `ROL_ADMIN` porte les 52 permissions. L’administrateur exécute donc bien les 40 cas d’usage HTTP.
4. **13 permissions déclaratives**, dont `ADMIN_TOTAL`, `COMPTE_MODIFIER`, `CONNEXION`, `DECONNEXION`, `CONTRAT_ENVOYER`, `CONVENTION_MODIFIER`, `CONVENTION_SUSPENDRE`, `NOTIFICATION_ENVOYER`, `OFFRE_VOIR_EN_ATTENTE`, `REFERENTIEL_GERER`, `UTILISATEUR_ATTRIBUER_PROFIL`, `UTILISATEUR_MODIFIER`, `UTILISATEUR_SUPPRIMER`. Seule `OFFRE_VOIR_EN_ATTENTE` apparaît dans la matrice (marquée ○) ; les autres n’ont aucun effet technique.
5. **`PERM_ADMIN_TOTAL` est décorative.** Aucun code ne la teste : l’administrateur n’a pas de passe-droit, il cumule les 52 permissions. Retirer une permission à `ROL_ADMIN` le bloquerait réellement.
6. **Fiche agent incohérente.** `AGT_DEMO` porte la fonction « Agent de placement » mais le rôle applicatif `AGENT_PRESELECTION`. La fonction affichée ne correspond pas aux droits réels.
7. **Sur-permission du profil `DIPLOME`.** Il détient `UTILISATEUR_CREER`, donc il peut appeler `POST /api/diplomes` **et** `POST /api/entreprises` (créer d’autres comptes diplômés et des entreprises). C’est hors périmètre FONEA, mais à corriger.
8. **Aucun profil FONEA hors Admin ne planifie d’entretien, ne sélectionne, n’insère ou ne gère la vie du stage.** C’est cohérent avec les règles : ces actions appartiennent à l’entreprise (annexe B).
9. **Le Responsable de présélection est le seul profil FONEA non-admin à cumuler** présélection, mise en stage et statistiques : c’est le point de concentration des droits le plus sensible après l’Admin.
10. **Incohérence sur les lots.** Le Responsable de présélection peut les répartir (`PRESELECTION_REPARTIR`) et valider la présélection (`PRESELECTION_VALIDER`), mais **ne peut pas lister les lots d’une offre** : cet endpoint exige `PRESELECTION_FAIRE`, permission qu’il n’a pas. L’écran de répartition devra s’appuyer sur la proposition calculée (`GET .../proposition`), ou une permission de consultation des lots devra être ajoutée.

---

## Annexe A — Routes des 42 cas d’usage

| N° | Cas d’usage | Route | Permission |
| ---: | --- | --- | --- |
| 1 | CreerOffre | `POST /api/offres` | `OFFRE_CREER` |
| 2 | SoumettreOffre | `POST /api/offres/{idOffre}/soumettre` | `OFFRE_SOUMETTRE` |
| 3 | ValiderOffre | `POST /api/offres/{idOffre}/valider` | `OFFRE_VALIDER` |
| 4 | SuspendreOffre | `POST /api/offres/{idOffre}/suspendre` | `OFFRE_SUSPENDRE` |
| 5 | RetirerOffre | `POST /api/offres/{idOffre}/retirer` | `OFFRE_RETIRER` |
| 6 | ModifierOffre | `PUT /api/offres/{idOffre}` | `OFFRE_MODIFIER` |
| 7 | SupprimerOffre | `DELETE /api/offres/{idOffre}` | `OFFRE_SUPPRIMER` |
| 8 | AjouterImageOffre | `POST /api/offres/{idOffre}/images` (multipart) | `OFFRE_MODIFIER` |
| 9 | SupprimerImageOffre | `DELETE /api/offres/{idOffre}/images/{idImage}` | `OFFRE_MODIFIER` |
| 10 | CloturerOffres | planificateur 01:00 | — |
| 11 | Preselectionner | `POST /api/candidatures/{idCandidature}/preselectionner` | `PRESELECTION_FAIRE` |
| 12 | ProposerRepartitionPreselection | `GET /api/offres/{idOffre}/preselection/proposition` | `PRESELECTION_REPARTIR` |
| 13 | RepartirPreselection | `POST /api/offres/{idOffre}/preselection/repartition` | `PRESELECTION_REPARTIR` |
| 14 | ValiderLotPreselection | `POST /api/preselections/lots/{idLot}/valider` | `PRESELECTION_FAIRE` |
| 15 | ValiderPreselectionOffre | `POST /api/offres/{idOffre}/preselection/valider` | `PRESELECTION_VALIDER` |
| 16 | CaducitePreselections | planificateur 01:30 | — |
| 17 | RejeterCandidature | `POST /api/candidatures/{idCandidature}/rejeter` | `CANDIDATURE_REJETER` |
| 18 | RetirerCandidature | `POST /api/candidatures/{idCandidature}/retirer` | `CANDIDATURE_RETIRER` |
| 19 | TeleverserDocument | `POST /api/candidatures/documents` (multipart) | `CANDIDATURE_DEPOSER` |
| 20 | PlanifierEntretien | `POST /api/preselections/{idPreselection}/entretiens` | `SELECTION_PLANIFIER_ENTRETIEN` |
| 21 | ReporterEntretien | `POST /api/entretiens/{idEntretien}/reporter` | `SELECTION_PLANIFIER_ENTRETIEN` |
| 22 | AnnulerEntretien | `POST /api/entretiens/{idEntretien}/annuler` | `SELECTION_PLANIFIER_ENTRETIEN` |
| 23 | Selectionner | `POST /api/preselections/{idPreselection}/selectionner` | `SELECTION_FAIRE` |
| 24 | ValiderSelection | `POST /api/selections/{idSelection}/valider` | `SELECTION_FAIRE` |
| 25 | AnnulerSelection | `POST /api/selections/{idSelection}/annuler` | `SELECTION_ANNULER` |
| 26 | MettreEnStage | `POST /api/mises-en-stage` | `MISE_EN_STAGE_FAIRE` |
| 27 | DemarrerStage | `POST /api/mises-en-stage/{idMiseStage}/demarrer` | `MISE_EN_STAGE_TERMINER` |
| 28 | TerminerStage | `POST /api/mises-en-stage/{idMiseStage}/terminer` | `MISE_EN_STAGE_TERMINER` |
| 29 | DeclarerDecrochage | `POST /api/mises-en-stage/{idMiseStage}/decrochage` | `MISE_EN_STAGE_DECROCHAGE` |
| 30 | RenouvelerStage | `POST /api/mises-en-stage/{idMiseStage}/renouvellement` | `MISE_EN_STAGE_RENOUVELER` |
| 31 | AnnulerMiseEnStage | `POST /api/mises-en-stage/{idMiseStage}/annuler` | `MISE_EN_STAGE_ANNULER` |
| 32 | Inserer | `POST /api/insertions` | `CONTRAT_CREER` |
| 33 | AccepterContrat | `POST /api/insertions/contrats/{idContrat}/accepter` | `CONTRAT_ACCEPTER` |
| 34 | RefuserContrat | `POST /api/insertions/contrats/{idContrat}/refuser` | `CONTRAT_ACCEPTER` |
| 35 | CreerConvention | `POST /api/conventions` (multipart) | `CONVENTION_CREER` |
| 36 | ValiderConvention | `POST /api/conventions/{idConvention}/valider` | `CONVENTION_ACTIVER` |
| 37 | ResilierConvention | `POST /api/conventions/{idConvention}/resilier` | `CONVENTION_RESILIER` |
| 38 | SupprimerConvention | `DELETE /api/conventions/{idConvention}` | `CONVENTION_SUPPRIMER` |
| 39 | CreerDiplome | `POST /api/diplomes` | `UTILISATEUR_CREER` |
| 40 | Postuler | `POST /api/candidatures` | `CANDIDATURE_DEPOSER` |
| 41 | CreerEntreprise | `POST /api/entreprises` | `UTILISATEUR_CREER` |
| 42 | Statistiques | `GET /api/statistiques` | `STATISTIQUES_CONSULTER` |

---

## Annexe B — Cas d’usage portés par les profils externes

| Cas d’usage | `ENTREPRISE` | `DIPLOME` |
| --- | :---: | :---: |
| Planifier / reporter / annuler un entretien | ✅ | – |
| Sélectionner / valider une sélection / annuler une sélection | ✅ | – |
| Démarrer / terminer un stage | ✅ | – |
| Déclarer un décrochage | ✅ | – |
| Renouveler un stage | ✅ | – |
| Insérer (créer un contrat) | ✅ | – |
| Créer / résilier une convention | ✅ | – |
| Postuler | – | ✅ |
| Téléverser un document | – | ✅ |
| Retirer sa candidature | – | ✅ |
| Accepter / refuser un contrat | – | ✅ |
| Créer un compte diplômé | – | ✅ |
| Créer une entreprise | – | ✅ (sur-permission) |

---

## Sources techniques

- Rôles, permissions et comptes : `db_ped` (`Role`, `Permission`, `accorder`, `Utilisateur`, `AgentFonea`).
- Contrôle des accès : `@PreAuthorize("hasAuthority('PERM_...')")` dans `src/main/java/fonea/ped/interfaceAdapters/controllers/`.
- Autorités construites par `UtilisateurDetailsService` : `PERM_` + `codePermission` et `ROLE_` + `codeRole`.
- Tâches planifiées : `CloturerOffresUseCase` (01:00) et `CaducitePreselectionsUseCase` (01:30).
