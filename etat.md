# État d'alignement du code sur `ped1.md`

Mis à jour : 13/11/2026 - **Lots 0, 1, 2, 3, 4, 5, 6, 7, 8 et 9 terminés**.
Vérification : `.\mvnw.cmd -o clean test` → **BUILD SUCCESS** (419 tests, 0 échec).

## Aligné

| Élément | État |
|---|---|
| Statuts d'offre | `BROUILLON, EN_ATTENTE, PUBLIEE, SUSPENDUE, CLOTUREE, RETIREE` |
| Statuts de candidature | Les 8 statuts de la liste unique |
| Statuts de convention | `ACTIVE, RESILIEE` uniquement ; `SUSPENDUE` supprimé |
| Statuts de mise en stage | `EN_COURS, TERMINEE, DECROCHAGE, ANNULEE` |
| PDF de convention (RG-02/RG-03) | PDF obligatoire à l'enregistrement, stockage local, empreinte SHA-256, endpoint de téléchargement |
| Résiliation (RG-04) | Motif du référentiel obligatoire, précision libre, initiateur authentifié (DG ou entreprise propriétaire) |
| Effet de la résiliation (RG-06) | Offres `PUBLIEE`/`SUSPENDUE` → `RETIREE` ; offres `CLOTUREE` conservées ; candidatures et présélections jusqu'à la sélection → `CADUQUE` ; sélections et stages maintenus ; aucune offre supprimée |
| Cycle de vie d'une offre (RG-10, RG-15 à RG-18) | Transitions explicites : `Brouillon → En_attente → Publiee ⇄ Suspendue`, `→ Retiree`, clôture automatique |
| Création d'offre (RG-11) | Entreprise déduite de la convention ; listes de compétences/critères/prérequis/qualifications facultatives ; nombre de places indicatif |
| Galerie d'images (RG-12) | 5 images maximum, ordre d'ajout, upload multipart, stockage local, types JPEG/PNG/GIF/WEBP |
| Modifiabilité (RG-13) | Brouillon, En_attente et Suspendue modifiables ; Publiee, Cloturee et Retiree figées |
| Visibilité (RG-14) | Brouillon = auteur ; En_attente = permission `OFFRE_VOIR_EN_ATTENTE` ; Publiee/Suspendue = tous ; Cloturee/Retiree = acteurs du processus |
| Concurrence et audit (RG-19, RG-20) | Version optimiste sur chaque modification (champs et images), conflit → 409, créateur/dernier modificateur/validateur et dates |
| Suppressions (RG-08, RG-21) | Offre supprimable en Brouillon seulement ; convention non supprimable si une offre est rattachée |
| Première publication (RG-22) | Marqueur `dejaPubliee` enregistré ; envoi des notifications prévu au lot Notifications |
| Postulation | Acceptée sur `PUBLIEE` et `SUSPENDUE` tant que la date de clôture n'est pas atteinte ; 5 documents RG-23 obligatoires (CV, CNI, diplôme, récépissé, photo) |
| Pièces de candidature (RG-23) | Téléversement multipart, stockage local, PDF/JPEG/PNG, 5 Mo maximum, type contrôlé contre `TypeDocument`, unicité par type |
| Désistement et rejet (RG-23, RG-26) | Retrait par le diplômé → `DESISTEE` avec phase ; rejet FONEA → `REJETEE` ; auteur, date et motif enregistrés |
| Annulation (RG-27 à RG-29) | Annulation par un responsable → `ANNULEE` ; caducité système → `CADUQUE` avec auteur `SYSTEME`, date, motif et phase ; transitions gardées |
| Présélection (RG-30 à RG-34) | Démarre après clôture de l'offre ; proposition équitable non persistée, répartition ajustée en lots/quotas par agent ; validation du lot par l'agent puis de l'offre par le responsable |
| Liste des présélectionnés (RG-35) | Accessible à l'entreprise uniquement après validation de la présélection de l'offre, via `CANDIDATURE_CONSULTER_DOSSIER` |
| Assistant IA (RG-36) | Port `AssistantPreselection` sans implémentation active ; aucune décision automatique, validation humaine obligatoire |
| Validité 3 mois (RG-37, RG-38) | `dateFinValidite = dateValidation + 3 mois` ; tâche quotidienne et contrôle à la sélection ; candidatures `PRESELECTIONNEE` restantes → `CADUQUE` |
| Sélection (RG-39 à RG-41) | FONEA présélectionne, l'entreprise sélectionne après entretien ; sélection créée `EN_ATTENTE` à la planification puis confirmée `SELECTIONNEE` |
| Entretiens (RG-40) | Planification avec jour et heure, report, annulation ; date future obligatoire, un seul entretien actif par sélection, traces auteur/date/motif |
| Annulation de sélection (RG-28, RG-29) | Entreprise uniquement, `ANNULEE` avec auteur/date/motif ; entretien actif annulé et candidature annulée ; refusée après mise en stage |
| Notifications internes (RG-40, RG-41) | Notification persistée au candidat (entretien) et à l'agent FONEA (sélection) ; diffusion web/mobile assurée au Lot 9 |
| Notifications système (RG-22, RG-57) | Première publication d'une offre → tous les diplômés ; rejet de candidature et caducité de présélection → diplômé concerné ; types `OFFRE_PUBLIEE`, `CANDIDATURE_REJETEE`, `PRESELECTION_CADUQUE` |
| Boîte de réception (RG-57) | `GET /api/notifications`, compteur de non-lues, acquittement unitaire ou global, suppression ; portée stricte au compte connecté, permission `NOTIFICATION_RECEVOIR` |
| Diffusion web/mobile (RG-57) | Flux temps réel SSE `GET /api/notifications/flux` par utilisateur ; API REST identique pour le web et le mobile ; échec de diffusion sans impact sur l'opération métier |
| Statistiques (RG-53) | Tableau de bord : candidatures et répartition par statut, stages en cours/terminés, décrochages, insertions, taux d'insertion ; permission `STATISTIQUES_CONSULTER` |
| Tests d'intégration (Lot 9) | Chaîne réelle publication → notification → persistance → diffusion vérifiée sans mock du service ; suite verte |
| Mise en stage (RG-43 à RG-45, RG-48) | Décision par un responsable FONEA (`MISE_EN_STAGE_FAIRE`) ; entreprise déduite de la sélection ; un seul stage actif par diplômé ; les autres présélections/sélections du diplômé passent `CADUQUE` ; diplômé notifié, entreprise voit ses stages |
| Durée et renouvellement (RG-46, RG-49) | Trois mois maximum par période ; renouvellement unique, sans trou, total ≤ six mois ; trace du renouvellement conservée |
| Décrochage (RG-47) | Réservé à l'entreprise propriétaire (`MISE_EN_STAGE_DECROCHAGE`) avec motif du référentiel ; auteur, date et motif persistés |
| Annulation de stage (RG-28, RG-29) | Réservée au responsable FONEA (`MISE_EN_STAGE_ANNULER`) ; stage → `ANNULEE`, candidature `VALIDEE` → `ANNULEE`, auteur/date/motif conservés |
| Consultation des stages | FONEA : tous ; entreprise : les siens ; diplômé : le sien ; traces d'annulation exposées |
| Insertion (RG-50, RG-51) | Réservée à l'entreprise propriétaire d'un stage `TERMINEE`, via `CONTRAT_CREER` ; une seule insertion par mise en stage, donc un seul contrat |
| Contrat (RG-50, RG-52) | Créé `EN_ATTENTE` et envoyé au diplômé en une opération ; acceptation → `ACTIF` + `dateReponse` ; refus → `REFUSE` + `dateReponse` + motif optionnel ; une seule réponse possible |
| Issue du stage (RG-52) | `MiseEnStage.sansInsertion` vrai à la clôture et au refus, faux à l'acceptation : un stage terminé sans insertion est enregistré comme tel |
| Consultation insertion / contrat | `CONTRAT_CONSULTER` avec portée entreprise, diplômé ou FONEA ; le diplômé ne répond qu'à ses propres contrats |
| Rôles | 10 rôles cibles ; `ROL_AGENT_FONEA` supprimé (comptes migrés vers agent de présélection) |
| Permissions | Codes `RESSOURCE_ACTION` de la matrice ; alias hérités supprimés |
| Contexte de sécurité | `estAdmin()` basé sur `ADMIN` ; vision FONEA élargie aux rôles métier ; portée entreprise/diplômé sur les ressources |
| Contrôleurs | Permissions réelles par endpoint : `CONVENTION_CONSULTER/ACTIVER`, `CANDIDATURE_SUIVRE/CONSULTER_DOSSIER`, `UTILISATEUR_CREER`, `REFERENTIEL_CONSULTER`, `NOTIFICATION_RECEVOIR`, `STATISTIQUES_CONSULTER` |
| Portée « son lot » (RG-31, RG-55) | Un agent de présélection ne lit que les candidatures et présélections de ses lots ; le responsable (répartition/validation) garde la vision globale |
| Création d'entreprise | Réservée à l'administrateur (`UTILISATEUR_CREER` + garde `estAdmin`), RG-54 |
| Schéma | `StatutConvention`, PDF/empreinte, précision de résiliation, audit/version, annulations, contrat (`statutContrat`, `dateReponse`, `motifRefus`), `MiseEnStage.sansInsertion`, `offre_image`, `lot_preselection`, `ligne_lot`, `entretien`, colonnes de validité de `Preselection` |
| Tests | Adaptés et étendus ; suite verte |

## Reste à aligner

Aucun lot en attente : les lots 0 à 9 sont terminés et la suite de tests est verte.

## Choix par défaut (à confirmer)

- PDF stocké localement dans `storage/conventions` (configurable par `ped.convention.pdf-dir`).
- Images d'offre stockées localement dans `storage/offres` (configurable par `ped.offre.image-dir`).
- Pièces de candidature stockées localement dans `storage/candidatures` (configurable par `ped.candidature.document-dir`).
- Rejet d'une candidature protégé par la permission `CANDIDATURE_REJETER`, attribuée aux responsables et agents de présélection (la matrice ne la prévoyait pas explicitement).
- Équipe de présélection = tous les comptes ayant le rôle `ROL_AGENT_PRESELECTION` ; pas de table d'équipe.
- Proposition de répartition calculée à la demande ; seule la répartition ajustée est enregistrée.
- Consultation de la liste des présélectionnés par l'entreprise via `CANDIDATURE_CONSULTER_DOSSIER`, après validation seulement.
- Caducité RG-38 : seules les présélections encore `PRESELECTIONNEE` à l'expiration des 3 mois passent à `CADUQUE` (avec leurs candidatures).
- Assistant IA RG-36 : port sans implémentation active, aucune décision automatique.
- Sélection : `Selection` est le pivot ; elle sert de clé à l'entretien (table `entretien`) et reste `EN_ATTENTE` jusqu'à la validation après entretien.
- Entretien obligatoire (RG-39) : une sélection n'est validable que si un entretien actif (`PLANIFIE` ou `REPORTE`) existe ; un entretien annulé ne suffit pas.
- Annulation entreprise refusée dès qu'une mise en stage existe (RG-28) ; auteur/date/motif conservés sur la sélection, l'entretien et la candidature.
- Notifications Lot 5 : persistées en interne via `NotificationsRecrutement` ; la diffusion web/mobile est assurée au Lot 9 par l'API REST et le flux SSE.
- Mise en stage Lot 6 : décidée par un responsable FONEA, jamais par l'entreprise ; un seul stage `EN_COURS` par diplômé.
- Mise en stage ailleurs : seules les candidatures encore `PRESELECTIONNEE` ou `SELECTIONNEE` deviennent `CADUQUE` (les autres pistes sont ignorées), avec leurs présélections et sélections.
- Renouvellement : la nouvelle période commence le jour de fin de la précédente ou le lendemain ; le total est calculé depuis la date de début initiale.
- Décrochage : l'entreprise propriétaire déclare, le motif du référentiel est enregistré dans `Decrochage` ; le stage passe `DECROCHAGE` et n'est plus renouvelable ni annulable.
- Annulation de mise en stage : le responsable FONEA conserve la trace sur le stage et annule la candidature `VALIDEE` ; le diplômé est notifié.
- Contrat Lot 7 : `StatutContrat = EN_ATTENTE, ACTIF, REFUSE, TERMINE, RESILIE, INACTIVE` (`EN_PREPARATION` supprimé) ; la création vaut envoi, d'où l'absence de statut intermédiaire.
- Contrat Lot 7 : une seule réponse du diplômé ; une seconde acceptation/refus est refusée (`ContratDejaTraiteException`).
- Contrat Lot 7 : `sansInsertion` passe à vrai à la clôture du stage et au refus du contrat, à faux à l'acceptation.
- Contrat Lot 7 : `InsertionController` utilise les permissions réelles `CONTRAT_CREER`, `CONTRAT_CONSULTER`, `CONTRAT_ACCEPTER`.
- Motif de résiliation : `idMotifResiliation` du référentiel + champ `precision` libre optionnel.
- Date de clôture portée par l'offre (`dateCloture`) ; `Publication.dateExpiration` reste synchronisée.
- Clôture des offres : tâche planifiée quotidienne (`ped.offre.cloture.cron`, 01:00 par défaut) + clôture paresseuse à la lecture et à la postulation.
- Caducité des présélections : tâche planifiée quotidienne (`ped.preselection.caducite.cron`, 01:30 par défaut) + garde à la sélection.
- `StatutContrat` et cycle de vie du contrat traités au Lot 7 (voir ci-dessus).
- `ROL_AGENT_FONEA` supprimé ; les comptes qui le portaient sont migrés vers `ROL_AGENT_PRESELECTION` au démarrage (et le compte de démonstration porte désormais ce rôle).
- Alias de permissions supprimés : `CONVENTION_LIRE`, `CONVENTION_VALIDER`, `OFFRE_LIRE`, `OFFRE_PUBLIER`, `CANDIDATURE_LIRE`, `STAGE_GERER`, `STAGE_LIRE`, `INSERTION_FAIRE`, `REFERENTIEL_LIRE`, `DIPLOME_CREER`, `ENTREPRISE_CREER`. Le schéma nettoie les lignes correspondantes au démarrage.
- `CONVENTION_VALIDER` remplacé par `CONVENTION_ACTIVER` (la convention est active dès l'enregistrement, RG-02) ; `CONVENTION_LIRE` par `CONVENTION_CONSULTER`.
- `CANDIDATURE_LIRE` remplacé par `CANDIDATURE_SUIVRE` (diplômé) et `CANDIDATURE_CONSULTER_DOSSIER` (entreprise et agents FONEA).
- `DIPLOME_CREER` et `ENTREPRISE_CREER` remplacés par `UTILISATEUR_CREER` (RG-54) ; la création d'entreprise est en plus réservée à l'administrateur.
- `REFERENTIEL_LIRE` renommé `REFERENTIEL_CONSULTER` : permission de lecture accordée à tous les rôles, distincte de `REFERENTIEL_GERER` réservée à l'admin.
- Démarrage d'un stage : la matrice ne prévoit pas de permission dédiée, l'endpoint reste réservé à l'entreprise via `MISE_EN_STAGE_TERMINER`.
- Portée « Agent : son lot » : un agent de présélection (seul `PRESELECTION_FAIRE`) ne voit que les candidatures et présélections de ses lots en lecture ; `PRESELECTION_REPARTIR` ou `PRESELECTION_VALIDER` rétablit la vision globale.
- L'administrateur reste superutilisateur (toutes les permissions).
- Notifications personnelles : portée stricte au compte connecté ; un administrateur ne lit pas les notifications d'autrui.
- Diffusion temps réel : Server-Sent Events (`GET /api/notifications/flux`, 30 minutes par flux) ; la persistance reste la source de vérité et le REST sert de repli.
- Notifications système ajoutées au Lot 9 : rejet de candidature et caducité de présélection au diplômé, en plus des notifications d'entretien, de sélection, de stage et de contrat.
- Statistiques globales (aucun filtre par entreprise ou par offre) ; taux d'insertion = insertions / stages terminés, arrondi à une décimale.
- `suivi.md` reste l'ancien suivi : ce fichier (`etat.md`) est la référence.
