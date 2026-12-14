# API REST du backend PED

Ce document décrit les routes déclarées dans `src/main/java/fonea/ped/interfaceAdapter/controller`. Les identifiants de ressources sont des chaînes. Sauf `/api/auth/login`, les requêtes nécessitent un jeton JWT :

```http
Authorization: Bearer <jeton>
Content-Type: application/json
```

Les dates sont au format ISO (`YYYY-MM-DD` ou date/heure ISO selon le champ). Les erreurs HTTP sont renvoyées sous la forme `{ "statut": 400, "message": "..." }`. Les routes protégées exigent également l’autorité `PERM_...` indiquée ci-dessous. Les règles d’accès par propriété de ressource (par exemple entreprise ou diplôme propriétaire) s’appliquent en plus des permissions.

## Authentification

Base : `/api/auth`.

| Méthode | Route | Accès | Corps / réponse |
| --- | --- | --- | --- |
| `POST` | `/api/auth/login` | Public | Corps `Login` : `email`, `motDePasse`. Réponse `Jeton` : `jeton`, `type`, `expirationSecondes`, `idSession`, `idUtilisateur`, `email`, `role`. Une session est enregistrée à la connexion. |
| `GET` | `/api/auth/moi` | JWT requis | Réponse `UtilisateurConnecte` : identité, rôle et `autorites`. |

## Audit et historique RBAC

Base : `/api/historique`. Toutes les routes exigent `PERM_REFERENTIEL_GERER`.

| Méthode | Route | Description |
| --- | --- | --- |
| `GET` | `/api/historique` | Consulter le journal d’audit. |
| `GET` | `/api/historique/roles/{idRole}` | Modifications d’un rôle. |
| `GET` | `/api/historique/permissions/{idPermission}` | Modifications d’une permission. |
| `GET` | `/api/historique/utilisateurs/{idUtilisateur}` | Modifications d’un utilisateur. |
| `GET` | `/api/historique/affectations/{idUtilisateur}` | Changements de rôles de l’utilisateur. |
| `GET` | `/api/historique/administrateurs/{idAdministrateur}` | Actions d’un administrateur. |

Les mutations réussies sur les routes rôles, permissions, utilisateurs et système sont inscrites dans `HistoriqueAdministration`.

## Sessions et sécurité des comptes

Base : `/api/comptes`. Toutes les routes exigent `PERM_UTILISATEUR_ATTRIBUER_PROFIL`.

| Méthode | Route | Description / corps |
| --- | --- | --- |
| `GET` | `/api/comptes/utilisateurs/{idUtilisateur}/sessions` | Lister les sessions non expirées et non révoquées. |
| `DELETE` | `/api/comptes/utilisateurs/{idUtilisateur}/sessions/{idSession}` | Révoquer une session (204) ou renvoyer 404 si elle n’existe pas. |
| `DELETE` | `/api/comptes/utilisateurs/{idUtilisateur}/sessions` | Révoquer toutes les sessions actives de l’utilisateur. |
| `GET` | `/api/comptes/utilisateurs/{idUtilisateur}/tentatives-connexion` | Consulter les 200 dernières tentatives. |
| `GET` | `/api/comptes/connexions-suspectes` | Lister les tentatives identifiées comme suspectes. |
| `POST` | `/api/comptes/utilisateurs/{idUtilisateur}/verrouiller` | Corps `VerrouillerCompte` : `verrouilleJusqua` (date/heure future) et `motif`. Révoque aussi les sessions existantes. |

Les jetons JWT contiennent un `idSession`; le filtre d’authentification vérifie à chaque requête que cette session existe toujours. Les tentatives de connexion sont enregistrées au login et une série d’au moins cinq échecs dans une fenêtre de 15 minutes est marquée suspecte.

## Conventions

Base : `/api/conventions`.

| Méthode | Route | Permission | Description / corps |
| --- | --- | --- | --- |
| `GET` | `/api/conventions` | `PERM_CONVENTION_CONSULTER` | Lister les conventions. |
| `GET` | `/api/conventions/{idConvention}` | `PERM_CONVENTION_CONSULTER` | Consulter une convention. |
| `GET` | `/api/conventions/{idConvention}/pdf` | `PERM_CONVENTION_TELECHARGER` ou `PERM_CONVENTION_CONSULTER` | Télécharger le PDF. |
| `POST` | `/api/conventions` | `PERM_CONVENTION_CREER` | Créer depuis `CreerConvention` : dates, taux, type, programme et entreprise. |
| `POST` | `/api/conventions/{idConvention}/valider` | `PERM_CONVENTION_ACTIVER` | Valider une convention. |
| `POST` | `/api/conventions/{idConvention}/resilier` | `PERM_CONVENTION_RESILIER` | Corps `ResilierConvention` : `idMotifResiliation`, `precision`. |
| `DELETE` | `/api/conventions/{idConvention}` | `PERM_CONVENTION_SUPPRIMER` | Supprimer une convention. |

## Offres et images

Base : `/api/offres`.

| Méthode | Route | Permission | Description / corps |
| --- | --- | --- | --- |
| `GET` | `/api/offres` | `PERM_OFFRE_CONSULTER` | Lister les offres visibles. |
| `GET` | `/api/offres/{idOffre}` | `PERM_OFFRE_CONSULTER` | Consulter une offre. |
| `POST` | `/api/offres` | `PERM_OFFRE_CREER` | Créer depuis `CreerOffre` (intitulé, description, dates, convention, domaine, poste et listes d’identifiants associés). |
| `PUT` | `/api/offres/{idOffre}` | `PERM_OFFRE_MODIFIER` | Modifier depuis `ModifierOffre`, avec `version` obligatoire pour le contrôle de concurrence. |
| `POST` | `/api/offres/{idOffre}/soumettre` | `PERM_OFFRE_SOUMETTRE` | Corps `ActionOffre` : `version`. |
| `POST` | `/api/offres/{idOffre}/valider` | `PERM_OFFRE_VALIDER` | Corps `ValiderOffre` : `version`, `dateCloture`. |
| `POST` | `/api/offres/{idOffre}/suspendre` | `PERM_OFFRE_SUSPENDRE` | Corps `ActionOffre` : `version`. |
| `POST` | `/api/offres/{idOffre}/retirer` | `PERM_OFFRE_RETIRER` | Retirer une offre ; `version` est transmis en paramètre de requête. |
| `DELETE` | `/api/offres/{idOffre}` | `PERM_OFFRE_SUPPRIMER` | Supprimer ; `version` est transmis en paramètre de requête. |
| `GET` | `/api/offres/{idOffre}/images` | `PERM_OFFRE_CONSULTER` | Lister les images. |
| `POST` | `/api/offres/{idOffre}/images` | `PERM_OFFRE_MODIFIER` | `multipart/form-data` : `fichier`, `version`. |
| `DELETE` | `/api/offres/{idOffre}/images/{idImage}` | `PERM_OFFRE_MODIFIER` | Supprimer une image ; `version` en paramètre de requête. |
| `GET` | `/api/offres/{idOffre}/images/{idImage}` | `PERM_OFFRE_CONSULTER` | Télécharger/afficher l’image. |

## Référentiel

Toutes les routes nécessitent `PERM_REFERENTIEL_CONSULTER`.

| Méthode | Route | Données |
| --- | --- | --- |
| `GET` | `/api/referentiel/secteurs` | Secteurs |
| `GET` | `/api/referentiel/domaines` | Domaines |
| `GET` | `/api/referentiel/types-contrat` | Types de contrat |
| `GET` | `/api/referentiel/types-document` | Types de document |
| `GET` | `/api/referentiel/motifs-decrochage` | Motifs de décrochage |
| `GET` | `/api/referentiel/motifs-resiliation` | Motifs de résiliation |
| `GET` | `/api/referentiel/programmes` | Programmes |

## Utilisateurs, rôles et permissions

### Utilisateurs

Base : `/api/utilisateurs`. Toutes les routes exigent `PERM_UTILISATEUR_ATTRIBUER_PROFIL`.

| Méthode | Route | Corps / réponse |
| --- | --- | --- |
| `GET` | `/api/utilisateurs` | Liste des utilisateurs, sans hash de mot de passe. |
| `GET` | `/api/utilisateurs/{idUtilisateur}` | Détail d’un utilisateur. |
| `POST` | `/api/utilisateurs` | `CreerUtilisateur` : `email`, `motDePasse`, `telephone`, `idRole`. |
| `PUT` | `/api/utilisateurs/{idUtilisateur}` | `ModifierUtilisateur` : champs modifiables, tous facultatifs. |
| `POST` | `/api/utilisateurs/{idUtilisateur}/activer` | Activer le compte. |
| `POST` | `/api/utilisateurs/{idUtilisateur}/desactiver` | Désactiver le compte. |
| `POST` | `/api/utilisateurs/{idUtilisateur}/mot-de-passe` | `ReinitialiserMotDePasse` : `nouveauMotDePasse`. |
| `GET` | `/api/utilisateurs/{idUtilisateur}/statut` | Consulter l’état du compte. |
| `GET` | `/api/utilisateurs/role/{idRole}` | Lister les utilisateurs d’un rôle. |

### Rôles

Base : `/api/roles`. Toutes les routes exigent `PERM_REFERENTIEL_GERER`.

| Méthode | Route | Corps / réponse |
| --- | --- | --- |
| `GET` | `/api/roles` | Lister les rôles. |
| `GET` | `/api/roles/{idRole}` | Consulter un rôle. |
| `POST` | `/api/roles` | `CreerRole` : `codeRole`, `libelleRole`. |
| `PUT` | `/api/roles/{idRole}` | `ModifierRole` : `codeRole`, `libelleRole` (champs absents conservés). |
| `POST` | `/api/roles/{idRole}/activer` | Réactiver un rôle. |
| `POST` | `/api/roles/{idRole}/desactiver` | Désactiver un rôle. |
| `GET` | `/api/roles/{idRole}/utilisateurs` | Utilisateurs associés au rôle. |

### Permissions

Base : `/api/permissions`. Toutes les routes exigent `PERM_REFERENTIEL_GERER`.

| Méthode | Route | Corps / réponse |
| --- | --- | --- |
| `GET` | `/api/permissions` | Lister les permissions. |
| `GET` | `/api/permissions/{idPermission}` | Consulter une permission. |
| `POST` | `/api/permissions` | `CreerPermission` : `codePermission`, `description`. |
| `PUT` | `/api/permissions/{idPermission}` | `ModifierPermission` : `codePermission`, `description`. |
| `POST` | `/api/permissions/{idPermission}/desactiver` | Désactiver une permission. |
| `GET` | `/api/permissions/{idPermission}/roles` | Rôles portant cette permission. |
| `POST` | `/api/permissions/{idPermission}/roles/{idRole}` | Associer la permission au rôle. |
| `DELETE` | `/api/permissions/{idPermission}/roles/{idRole}` | Retirer l’association. |

## Recrutement

Les routes sont sous `/api`. La permission dépend de l’opération ; les contrôles de propriété d’entreprise/diplômé sont aussi appliqués.

| Méthode | Route | Permission principale | Description / corps |
| --- | --- | --- | --- |
| `GET` | `/api/candidatures` | `PERM_CANDIDATURE_SUIVRE` ou `PERM_CANDIDATURE_CONSULTER_DOSSIER` | Lister les candidatures. |
| `GET` | `/api/candidatures/{idCandidature}` | Même permission | Consulter un dossier. |
| `GET` | `/api/preselections` | `PERM_PRESELECTION_FAIRE` ou `PERM_CANDIDATURE_CONSULTER_DOSSIER` | Lister les présélections. |
| `GET` | `/api/preselections/{idPreselection}` | Même permission | Consulter une présélection. |
| `GET` | `/api/offres/{idOffre}/preselections` | `PERM_PRESELECTION_FAIRE` ou `PERM_CANDIDATURE_CONSULTER_DOSSIER` | Présélections d’une offre. |
| `GET` | `/api/offres/{idOffre}/preselection/proposition` | `PERM_PRESELECTION_REPARTIR` | Proposer une répartition. |
| `POST` | `/api/offres/{idOffre}/preselection/repartition` | `PERM_PRESELECTION_REPARTIR` | Corps `RepartitionPreselection` contenant les agents et candidatures affectés. |
| `GET` | `/api/offres/{idOffre}/preselection/lots` | `PERM_PRESELECTION_REPARTIR` ou `PERM_PRESELECTION_FAIRE` | Lots de l’offre. |
| `GET` | `/api/preselections/lots/mes-lots` | `PERM_PRESELECTION_FAIRE` | Lots affectés à l’agent courant. |
| `POST` | `/api/preselections/lots/{idLot}/valider` | `PERM_PRESELECTION_VALIDER` | Valider un lot. |
| `POST` | `/api/offres/{idOffre}/preselection/valider` | `PERM_PRESELECTION_VALIDER` | Valider la présélection de l’offre. |
| `GET` | `/api/selections` | `PERM_SELECTION_FAIRE` ou `PERM_SELECTION_CONSULTER` | Lister les sélections. |
| `GET` | `/api/selections/{idSelection}` | Même permission | Consulter une sélection. |
| `GET` | `/api/selections/{idSelection}/entretiens` | `PERM_SELECTION_FAIRE`, `PERM_SELECTION_CONSULTER` ou `PERM_SELECTION_PLANIFIER_ENTRETIEN` | Entretiens d’une sélection. |
| `GET` | `/api/entretiens/{idEntretien}` | Mêmes permissions de consultation | Consulter un entretien. |
| `POST` | `/api/candidatures` | `PERM_CANDIDATURE_DEPOSER` | `Postuler` : `idDiplome`, `idOffre`, documents (identifiants). |
| `POST` | `/api/candidatures/documents` | `PERM_CANDIDATURE_DEPOSER` | `multipart/form-data` : `idOffre`, `idTypeDocument`, `fichier`. |
| `POST` | `/api/candidatures/{idCandidature}/retirer` | `PERM_CANDIDATURE_RETIRER` | `RetirerCandidature` : `motif`. |
| `POST` | `/api/candidatures/{idCandidature}/rejeter` | `PERM_CANDIDATURE_REJETER` | `RejeterCandidature` : `motif`. |
| `POST` | `/api/candidatures/{idCandidature}/preselectionner` | `PERM_PRESELECTION_FAIRE` | Préselectionner une candidature. |
| `POST` | `/api/preselections/{idPreselection}/selectionner` | `PERM_SELECTION_FAIRE` | Sélectionner une présélection. |
| `POST` | `/api/preselections/{idPreselection}/entretiens` | `PERM_SELECTION_PLANIFIER_ENTRETIEN` | `PlanifierEntretien` : `dateHeure`. |
| `POST` | `/api/entretiens/{idEntretien}/reporter` | `PERM_SELECTION_PLANIFIER_ENTRETIEN` | `ReporterEntretien` : `dateHeure`, `motif`. |
| `POST` | `/api/entretiens/{idEntretien}/annuler` | `PERM_SELECTION_PLANIFIER_ENTRETIEN` | `AnnulerEntretien` : `motif`. |
| `POST` | `/api/selections/{idSelection}/valider` | `PERM_SELECTION_FAIRE` | Valider une sélection. |
| `POST` | `/api/selections/{idSelection}/annuler` | `PERM_SELECTION_ANNULER` | `AnnulerSelection` : `motif`. |

## Mises en stage

Base : `/api/mises-en-stage`.

| Méthode | Route | Permission | Corps / réponse |
| --- | --- | --- | --- |
| `GET` | `/api/mises-en-stage` | `PERM_MISE_EN_STAGE_CONSULTER` | Lister les stages. |
| `GET` | `/api/mises-en-stage/{idMiseStage}` | `PERM_MISE_EN_STAGE_CONSULTER` | Consulter un stage. |
| `POST` | `/api/mises-en-stage` | `PERM_MISE_EN_STAGE_FAIRE` | `MettreEnStage` : `idSelection`, `dateDebut`, `dateFinStage`. |
| `POST` | `/api/mises-en-stage/{idMiseStage}/demarrer` | `PERM_MISE_EN_STAGE_TERMINER` | Démarrer le stage. |
| `POST` | `/api/mises-en-stage/{idMiseStage}/terminer` | `PERM_MISE_EN_STAGE_TERMINER` | Terminer le stage. |
| `POST` | `/api/mises-en-stage/{idMiseStage}/decrochage` | `PERM_MISE_EN_STAGE_DECROCHAGE` | `DeclarerDecrochage` : `idMotifDecrochage`. |
| `POST` | `/api/mises-en-stage/{idMiseStage}/renouvellement` | `PERM_MISE_EN_STAGE_RENOUVELER` | `RenouvelerStage` : `nouvelleDateDebut`, `nouvelleDateFin`. |
| `POST` | `/api/mises-en-stage/{idMiseStage}/annuler` | `PERM_MISE_EN_STAGE_ANNULER` | `AnnulerMiseEnStage` : `motif`. |

## Insertion et contrats

Base : `/api/insertions`.

| Méthode | Route | Permission | Description / corps |
| --- | --- | --- | --- |
| `POST` | `/api/insertions` | `PERM_CONTRAT_CREER` | `Inserer` : mise en stage, poste, type de contrat, dates et salaire. |
| `GET` | `/api/insertions` | `PERM_CONTRAT_CONSULTER` | Lister les insertions. |
| `GET` | `/api/insertions/{idInsertion}` | `PERM_CONTRAT_CONSULTER` | Consulter une insertion. |
| `GET` | `/api/insertions/contrats` | `PERM_CONTRAT_CONSULTER` | Lister les contrats. |
| `GET` | `/api/insertions/contrats/{idContrat}` | `PERM_CONTRAT_CONSULTER` | Consulter un contrat. |
| `POST` | `/api/insertions/contrats/{idContrat}/accepter` | `PERM_CONTRAT_ACCEPTER` | Accepter le contrat. |
| `POST` | `/api/insertions/contrats/{idContrat}/refuser` | `PERM_CONTRAT_ACCEPTER` | `RefuserContrat` : `motif`. |

## Diplômes et entreprises

| Méthode | Route | Permission | Corps |
| --- | --- | --- | --- |
| `POST` | `/api/diplomes` | `PERM_UTILISATEUR_CREER` | `CreerDiplome` : identité, diplôme et `idUtilisateur`. |
| `POST` | `/api/entreprises` | `PERM_UTILISATEUR_CREER` | `CreerEntreprise` : raison sociale, adresse, NIU, `idUtilisateur`, `idsSecteurs`. |

## Notifications

Base : `/api/notifications`. Toutes les routes exigent `PERM_NOTIFICATION_RECEVOIR` et agissent sur l’utilisateur authentifié.

| Méthode | Route | Description / réponse |
| --- | --- | --- |
| `GET` | `/api/notifications` | Liste `NotificationVue`. |
| `GET` | `/api/notifications/compteur` | Compteurs total et non lus. |
| `POST` | `/api/notifications/{id}/lue` | Marquer une notification comme lue. |
| `POST` | `/api/notifications/lues` | Marquer toutes les notifications comme lues. |
| `DELETE` | `/api/notifications/{id}` | Supprimer une notification (204). |
| `GET` | `/api/notifications/flux` | Flux SSE (`text/event-stream`) temps réel. |

## Statistiques et administration système

| Méthode | Route | Permission | Description |
| --- | --- | --- | --- |
| `GET` | `/api/statistiques` | `PERM_STATISTIQUES_CONSULTER` | Statistiques métier (candidatures, stages, insertions, taux). |
| `GET` | `/api/systeme/parametres` | `PERM_REFERENTIEL_GERER` | Paramètres système exposés. |
| `PUT` | `/api/systeme/parametres` | `PERM_REFERENTIEL_GERER` | Modifier uniquement `logging.level.fonea.ped` et `ped.supervision.limite-logs`. |
| `GET` | `/api/systeme/securite` | `PERM_REFERENTIEL_GERER` | Configuration de sécurité sans secret. |
| `PUT` | `/api/systeme/securite` | `PERM_REFERENTIEL_GERER` | Modifier `ped.securite.expiration-minutes` (1 à 1440). |
| `GET` | `/api/systeme/etat` | `PERM_REFERENTIEL_GERER` | État de l’application et de la base. |
| `GET` | `/api/systeme/services` | `PERM_REFERENTIEL_GERER` | État application/base de données. |
| `GET` | `/api/systeme/logs` | `PERM_REFERENTIEL_GERER` | Dernières lignes du fichier de logs configuré. |
| `GET` | `/api/systeme/erreurs` | `PERM_REFERENTIEL_GERER` | Dernières lignes de niveau `ERROR`/`FATAL`. |
| `GET` | `/api/systeme/statistiques` | `PERM_REFERENTIEL_GERER` | Métriques du processus JVM. |
| `GET` | `/api/systeme/base-de-donnees` | `PERM_REFERENTIEL_GERER` | Test de connexion SQL et latence. |

Les limites de lecture des journaux sont configurées par `PED_LOG_LIMIT` (par défaut 200, maximum 1000). Le chemin du fichier est configurable avec `PED_LOG_FILE` ; valeur par défaut : `storage/logs/ped.log`.

## Couverture des cas d’usage et écarts constatés

- Les flux métier conventions, offres, recrutement, stages, insertion, notifications, statistiques, référentiels, utilisateurs, rôles et permissions ont des routes dans les sections ci-dessus.
- `CloturerOffresUseCase` et `CaducitePreselectionsUseCase` sont déclenchés par des planificateurs d’infrastructure ; ils n’ont pas de route manuelle dédiée.
- Les cinq opérations de `ParametreSysteme` sont exposées sous `/api/systeme`, avec un adaptateur infrastructure `ParametreSystemeGateway`.
- `Historique` est exposé via `/api/historique` et persisté par `JdbcHistoriqueRepository`; les opérations d’écriture administrative réussies sont capturées par un intercepteur HTTP.
- Les opérations de sécurité de `CompteUseCase` sont exposées via `/api/comptes` et persistées par `JdbcCompteRepository`. Les sessions JWT enregistrées permettent leur révocation effective.
- Les contrôleurs utilisateur/rôle/permission exposent leurs opérations mais s’appuient en partie sur les méthodes métier de `AgentFonea`, plutôt que sur les classes `UtilisateurUseCase`, `RoleUseCase` et `PermissionUseCase`.
- `MotifRepository` et `RoleHistoryRepository` sont des ports sans adaptateur d’infrastructure. `MotifRepository` n’est pas utilisé par les routes actuelles.

Les routes ci-dessus ont été relevées dans les contrôleurs présents. La compilation de production vérifie leur compilation, mais ne remplace pas un test d’intégration HTTP avec une base active.
