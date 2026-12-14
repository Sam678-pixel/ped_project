PED – Règles de gestion consolidées

Plateforme de gestion des flux de stage et d’emploi du Programme Emploi-Diplômé – version de travail du 10 décembre 2026

Ce document consolide les décisions prises sur les conventions, les offres, les candidatures, la présélection, la sélection, la mise en stage, l’insertion et la gestion des fichiers téléversés, et corrige les incohérences relevées dans la version précédente du cahier des charges.

Légende : « Validée » signifie que la règle a été confirmée ; « À confirmer » signale une hypothèse retenue pour lever une contradiction ou combler un vide. Ces hypothèses sont listées dans la section 5.

# 1. Statuts et transitions

## 1.1 Offre

| **Statut** | **Modifiable** | **Visible par** | **Candidatures** |
| --- | --- | --- | --- |
| Brouillon | Oui | Auteur | Non |
| En\_attente | Oui (champs, images, reste) | Directeur de la Publication, autres agents, DG (permission attribuable au profil) | Non |
| Publiee | Non | Tous | Oui |
| Suspendue | Oui (correction) | Tous | Oui |
| Cloturee | Non | Hors liste publique ; acteurs de leurs processus | Non (la présélection s’ouvre) |
| Retiree | Non | Hors liste publique ; gestion | Non |

| **De** | **Vers** | **Acteur** | **Permission** | **Condition** |
| --- | --- | --- | --- | --- |
| Brouillon | En\_attente | Agent publication | OFFRE\_SOUMETTRE | Champs obligatoires renseignés |
| En\_attente | Publiee | Directeur de la Publication | OFFRE\_VALIDER | Convention active ; date de clôture future ; version inchangée depuis sa lecture |
| Publiee | Suspendue | Directeur de la Publication | OFFRE\_SUSPENDRE | Erreur mineure (dates, nombre de places) |
| Suspendue | Publiee | Directeur de la Publication | OFFRE\_VALIDER | Correction validée ; version inchangée |
| Publiee ou Suspendue | Retiree | Directeur de la Publication | OFFRE\_RETIRER | Erreur majeure ; candidatures liées annulées |
| Publiee ou Suspendue | Retiree | Système | — | Résiliation de la convention liée |
| Publiee ou Suspendue | Cloturee | Système | — | Date de clôture atteinte ; ouvre la présélection |
| Cloturee | (aucune) | — | — | Une offre clôturée ne peut plus être retirée ni modifiée |

## 1.2 Candidature (liste unique proposée)

| **Statut proposé** | **Signification** | **Posé par** |
| --- | --- | --- |
| EN\_ATTENTE | Candidature déposée, en attente de présélection | Diplômé |
| PRESELECTIONNEE | Retenue par FONEA après la clôture de l’offre | Agent présélection ; validée par le responsable |
| SELECTIONNEE | Retenue par l’entreprise après entretien | Entreprise |
| VALIDEE | Candidat dont la mise en stage est décidée | Responsable de présélection |
| REJETEE | Non retenue (auteur et motif enregistrés) | FONEA ou entreprise |
| DESISTEE | Retrait par le diplômé (ex-« démission ») ; la phase concernée est enregistrée | Diplômé |
| CADUQUE | Annulée par le système : offre retirée, convention résiliée, mise en stage ailleurs, délai de 3 mois dépassé | Système |
| ANNULEE | Annulée par un responsable (sélection par l’entreprise, mise en stage par le responsable de présélection) | Entreprise ou responsable de présélection |

## 1.3 Convention et mise en stage

| **Convention** | **Signification** |
| --- | --- |
| ACTIVE | État à l’enregistrement ; autorise de nouvelles offres |
| RESILIEE | Fin définitive ; nouvelles offres bloquées ; effet sur les offres selon RG-06 |

| **Mise en stage** | **Signification** |
| --- | --- |
| EN\_COURS | Stage en cours (3 mois maximum par période ; un seul renouvellement) |
| TERMINEE | Stage terminé, avec ou sans insertion |
| DECROCHAGE | Démission du diplômé, signalée par l’entreprise avec un motif |
| ANNULEE | Annulée par le responsable de présélection |

# 2. Règles de gestion

## 2.1 Convention

| **ID** | **Règle** | **Statut** |
| --- | --- | --- |
| RG-01 | La convention n’a pas de date d’expiration ; seule la résiliation y met fin. | Validée |
| RG-02 | La convention est un document PDF portant les signatures (pas de signature électronique). Elle est téléversée à l’enregistrement et passe à l’état ACTIVE dès son enregistrement. | Validée |
| RG-03 | Tous les champs obligatoires doivent être renseignés pour enregistrer une convention, sinon une erreur est signalée. | Validée |
| RG-04 | La résiliation est décidée par le DG ou par l’entreprise ; le motif (référentiel) et l’initiateur sont enregistrés. | Validée |
| RG-05 | Une convention résiliée n’autorise plus de nouvelles offres. Une offre n’est publiée que si sa convention est active. | Validée |
| RG-06 | Effet de la résiliation sur les offres liées : les offres Publiee ou Suspendue passent à Retiree et leurs candidatures sont annulées ; les offres Cloturee restent Cloturee, leurs présélections sont annulées, les sélections et les mises en stage sont maintenues. La résiliation ne supprime jamais une offre. | Validée |
| RG-07 | Une offre est liée à une seule convention, qui doit être active. | Validée |
| RG-08 | Une convention qui porte des offres ne peut pas être supprimée ; on la résilie. | validée |

## 2.2 Offres

| **ID** | **Règle** | **Statut** |
| --- | --- | --- |
| RG-10 | Statuts d’une offre : Brouillon, En\_attente, Publiee, Suspendue, Cloturee, Retiree. Il n’y a pas de statut Rejetee : le Directeur informe l’agent directement, qui modifie l’offre. | Validée |
| RG-11 | Une offre est créée par un agent FONEA (intitulé, description, ville, durée, nombre de places, domaine, poste, critères, compétences, images) et rattachée à une convention. Le nombre de places est indicatif : FONEA ne le contrôle pas. | Validée |
| RG-12 | Galerie d’images : 5 images au maximum par offre, ordonnées selon l’ordre d’ajout (la première image est d’ordre 1). | Validée |
| RG-13 | Brouillon et En\_attente : tout est modifiable (champs, images, reste). Suspendue : modifiable pour correction. Publiee, Cloturee et Retiree : non modifiables. | Validée |
| RG-14 | Visibilité : Brouillon = auteur ; En\_attente = Directeur de la Publication, autres agents et DG (la permission de voir les offres en attente s’attribue au profil) ; Publiee et Suspendue = tous ; Cloturee et Retiree = hors liste publique, consultables par les acteurs de leurs processus (diplômés candidats, entreprise, FONEA). | Validée |
| RG-15 | La publication est décidée par le Directeur de la Publication, qui voit l’offre en entier, images comprises ; tout changement passe par lui. Une notification est envoyée à tous les diplômés à la publication. | Validée |
| RG-16 | Suspension : décidée par le Directeur seul ; l’offre reste visible et ouverte aux candidatures (erreurs mineures : dates, nombre de places). Un agent (le même ou un autre) corrige, puis le Directeur valide pour revenir à Publiee. Les corrections sont visibles dès leur enregistrement : la validation est a posteriori. | Validée |
| RG-17 | Retrait : décidé par le Directeur pour une erreur majeure, uniquement depuis Publiee ou Suspendue. Il annule les candidatures liées et bloque toute nouvelle candidature ; l’offre n’est jamais supprimée. Une offre Cloturee ne peut plus être retirée. | Validée |
| RG-18 | Clôture : automatique à la date de clôture, sans retour. Elle met fin aux candidatures, interdit toute modification et ouvre la présélection. Avant l’expiration, la date de clôture se modifie en passant par Suspendue ; il n’y a pas de prolongation après expiration. | Validée |
| RG-19 | Concurrence : une colonne version est comparée à la validation. Pas d’historique de statuts (OffreStatutHistorique) pour le moment. | Validée |
| RG-20 | La version est aussi contrôlée à chaque modification (images comprises), et des colonnes d’audit minimales sont conservées (créateur, dernier modificateur, validateur, dates). | À confirmer |
| RG-21 | Une offre ne peut être supprimée qu’à l’état Brouillon. | Validée |
| RG-22 | La notification de publication n’est envoyée qu’à la première publication, pas au retour de Suspendue à Publiee. | Validée |

## 2.3 Candidature

| **ID** | **Règle** | **Statut** |
| --- | --- | --- |
| RG-23 | Les diplômés postulent pendant Publiee et Suspendue, avec leurs documents (CV, CNI, diplôme, récépissé,photo). FONEA vérifie la recevabilité, rejette ou marque comme caduque une candidature. | Validée |
| RG-24 | Un diplômé peut postuler à plusieurs offres. | validée |
| RG-25 | Les statuts de candidature suivent la liste unique du paragraphe 1.2. | validée |
| RG-26 | Un diplômé peut retirer sa candidature ou annuler sa sélection ; le statut proposé est DESISTEE (ex-« démission »), avec la phase concernée. | Validée |
| RG-27 | L’annulation automatique (offre retirée, convention résiliée) ne vise que les candidatures jusqu’à la présélection ; de la sélection à la mise en stage, le processus continue. | Validée |
| RG-28 | On annule, on ne supprime pas : l’entreprise annule les sélections ; le responsable de présélection (chef de présélection, responsable recrutements) annule les mises en stage. | Validée |
| RG-29 | Toute annulation enregistre son auteur, sa date et un motif. | validée |

## 2.4 Présélection

| **ID** | **Règle** | **Statut** |
| --- | --- | --- |
| RG-30 | La présélection ne commence qu’à la clôture de l’offre, par équité. | Validée |
| RG-31 | Le responsable de présélection répartit la charge par offre entre les agents de son équipe : un lot de candidatures et un quota par agent. | Validée |
| RG-32 | Le système propose une répartition équitable que le responsable ajuste. | validée |
| RG-33 | Un agent valide son lot dès qu’il l’a terminé, puis passe au lot de l’offre suivante s’il y en a un. | Validée |
| RG-34 | Le responsable valide tous les lots ; la présélection de l’offre est alors terminée. Il peut revoir le travail d’un agent. | Validée |
| RG-35 | Une fois la présélection validée, l’entreprise est notifiée et peut consulter la liste des présélectionnés ; cette liste n’est accessible qu’à partir de cette validation. | Validée |
| RG-36 | Un assistant IA externe peut aider à la présélection ; la validation humaine est obligatoire et son absence n’affecte pas le fonctionnement du système. | Validée |
| RG-37 | La liste des présélectionnés reste utilisable pendant 3 mois ; au-delà, il faut une autre offre. | Validée |
| RG-38 | Le délai de 3 mois court à partir de la validation de la présélection ; à son terme, les candidatures restantes deviennent CADUQUE (tâche automatique). | validée |

## 2.5 Sélection

| **ID** | **Règle** | **Statut** |
| --- | --- | --- |
| RG-39 | FONEA ne fait que présélectionner ; la sélection est faite par l’entreprise après entretien. | Validée |
| RG-40 | L’entreprise planifie les entretiens des candidats présélectionnés (jour et heure) ; une notification est envoyée aux candidats concernés. En cas de report (nouveau jour et heure) ou d’annulation, une nouvelle notification est envoyée. Seuls les candidats présélectionnés sont concernés. | Validée |
| RG-41 | L’entreprise valide la liste des sélectionnés ; FONEA est notifié et la liste lui est accessible. | Validée |
| RG-42 | Une entreprise ne voit que ses offres, ses présélections, ses sélections, ses mises en stage et ses candidats. | Validée |

## 2.6 Mise en stage

| **ID** | **Règle** | **Statut** |
| --- | --- | --- |
| RG-43 | FONEA gère la mise en stage : seul un responsable FONEA décide et enregistre la mise en stage d’un candidat sélectionné. | Validée |
| RG-44 | Un diplômé peut être sélectionné par plusieurs entreprises mais n’a qu’une seule mise en stage active. Sa mise en stage annule ses autres présélections et sélections ; l’entreprise concernée peut alors sélectionner un autre candidat parmi ses présélectionnés. | Validée |
| RG-45 | Le diplômé est notifié de sa mise en stage ; l’entreprise reçoit la liste de ses candidats mis en stage. | Validée |
| RG-46 | Durée maximale d’une mise en stage : 3 mois. Le renouvellement n’est autorisé qu’une seule fois (nouvelles dates). | Validée |
| RG-47 | Seule l’entreprise signale un décrochage (démission du diplômé), avec un motif du référentiel. Elle peut alors sélectionner à nouveau parmi les présélectionnés non mis en stage. | Validée |
| RG-48 | La seule contrainte pour mettre un diplômé en stage est qu’il ne soit pas déjà en stage. | Validée |
| RG-49 | La durée de 3 mois s’applique à chaque période : avec un renouvellement, le total peut atteindre 6 mois. | validée |

## 2.7 Insertion

| **ID** | **Règle** | **Statut** |
| --- | --- | --- |
| RG-50 | À la fin du stage, l’entreprise peut intégrer le stagiaire en lui soumettant un contrat de travail (date, type de contrat, poste). Un seul contrat par insertion ; l’insertion résulte d’une mise en stage préalable. | Validée |
| RG-51 | Le suivi jusqu’à l’insertion est à la charge de l’entreprise. | Validée |
| RG-52 | Le diplômé accepte ou refuse le contrat ; un stage terminé sans insertion est enregistré comme tel. | validée |

## 2.8 Accès, utilisateurs et notifications

| **ID** | **Règle** | **Statut** |
| --- | --- | --- |
| RG-53 | Un utilisateur a un seul profil ; un profil a plusieurs permissions (RESSOURCE\_ACTION) ; les profils sont créables par l’admin. | Validée |
| RG-54 | Le diplômé crée son propre compte ; tous les autres comptes sont créés par l’admin. | Validée |
| RG-55 | Les permissions s’appliquent avec une portée : une entreprise n’accède qu’à ses propres données. | Validée |
| RG-56 | L’ACPE est un système externe (webhook HTTP avec identifiants de service) et non un profil utilisateur ( a ne pas prendre en compte maintenant ) . | À confirmer |
| RG-57 | Le système notifie les changements de statut (candidature, convention, offre, stage) sur le web et sur le client mobile des diplômés. | Validée |
| RG-58 | Les notifications sont générées par le système ; aucun utilisateur n’en envoie manuellement (BF09 : messagerie ou notifications, voir point 11 de la section 5). | validée |

## 2.9 Gestion des fichiers et documents téléversés

Chaque offre possède son propre répertoire de stockage ; chaque candidature dépose ses pièces dans un sous-dossier au nom du candidat. L’arborescence est construite et maintenue par l’application, jamais par l’utilisateur.

| **ID** | **Règle** | **Statut** |
| --- | --- | --- |
| RG-59 | Chaque offre créée dispose d’un répertoire dédié : `storage/offres/{intitule}_{idOffre}/`, où `{intitule}` est l’intitulé de l’offre normalisé (minuscules, sans accents, séparateurs remplacés par `_`). La racine est configurable par `ped.stockage.offres-dir` (variable `PED_STOCKAGE_OFFRES_DIR`, défaut `storage/offres`) et reste hors du classpath, hors du répertoire web statique et hors du dépôt Git. | Validée |
| RG-60 | Le répertoire de l’offre est créé au moment de la création de l’offre (état Brouillon). Si l’intitulé est modifié (`PUT /api/offres/{id}`), le répertoire est renommé et les chemins des pièces déjà déposées sont mis à jour en base. Le répertoire est conservé dans tous les statuts ; il n’est supprimé qu’à la suppression physique de l’offre (Brouillon, RG-21). | Validée |
| RG-61 | Chaque candidature dépose un sous-dossier au nom du candidat : `storage/offres/{intitule}_{idOffre}/{nom}_{prenom}/`. Le dossier est créé au dépôt de la candidature (Postuler), une fois par couple (diplômé, offre). | Validée |
| RG-62 | Les pièces de la candidature (CV, CNI, diplôme, récépissé, photo — RG-23) sont enregistrées dans ce sous-dossier, nulle part ailleurs. Les images de la galerie de l’offre restent dans `ped.offre.image-dir` (`storage/offres`) et ne sont pas déplacées dans le répertoire de l’offre. | Validée |
| RG-63 | Nommage des dossiers : le nom et le prénom du candidat sont normalisés (minuscules, sans accents, tout caractère hors `[a-z0-9]` remplacé par `_`, séparateurs consécutifs réduits, `_` de début et de fin supprimés). Un libellé vide devient `candidat` pour un candidat et `offre` pour une offre. L’`idOffre` et l’`idDiplome` sont nettoyés pour ne former qu’un seul segment de chemin. | Validée |
| RG-64 | Homonymes : si le dossier `{nom}_{prenom}` existe déjà dans l’offre pour un autre candidat, le nouveau dossier reçoit le suffixe de sa candidature — `{nom}_{prenom}_{idCandidature}` — afin qu’aucune pièce ne soit partagée entre deux personnes. | Validée |
| RG-65 | Nommage des fichiers : sur disque, la pièce est nommée `{idDocument}.{extension}`. L’extension est déduite de la signature binaire (`pdf`, `jpg`, `png`) et non du nom fourni par le client. Aucun nom fourni par le client n’est utilisé tel quel : les identifiants sont nettoyés et les chemins résolus doivent rester sous la racine de stockage (protection contre la traversée de répertoire). | Validée |
| RG-66 | Téléversement avant candidature : une pièce peut être déposée avant que la candidature n’existe (RG-23). `POST /api/candidatures/documents` exige désormais `idOffre` ; la pièce est écrite dans le dossier provisoire `{nom}_{prenom}_{idDiplome}` du répertoire de l’offre, puis ce dossier est renommé `{nom}_{prenom}` (ou suffixé, RG-64) au dépôt de la candidature. | Validée |
| RG-67 | Traçabilité : le chemin de la pièce est enregistré en base dans `Document.cheminFichier`. Il est recalculé lors du renommage d’un répertoire d’offre ou de la finalisation d’un dossier de candidature, afin qu’il reste aligné sur le disque. Les renommages ne modifient ni l’identifiant de l’offre, ni celui de la candidature. | Validée |
| RG-68 | Accès : les fichiers ne sont jamais servis par un répertoire statique. Le téléchargement passe par un endpoint authentifié qui applique les mêmes permissions et la même portée que la candidature (RG-42, RG-55) : diplômé propriétaire, entreprise destinataire, agent en charge du lot, responsable de présélection et administrateur. | À confirmer |
| RG-69 | Contrôles à l’écriture : le contenu doit être un PDF, un JPEG ou un PNG, et sa taille ne peut pas dépasser 5 Mo. Ces contrôles sont effectués avant toute écriture. Le nombre de pièces par candidature est limité par les cinq types obligatoires de RG-23, à raison d’une pièce par type. | Validée |
| RG-70 | Conservation : le rejet, le désistement ou l’annulation d’une candidature ne supprime pas les fichiers (preuve). Seule la suppression physique d’une offre Brouillon supprime son répertoire et tout son contenu ; le retrait et la suspension le conservent. | Validée |
| RG-71 | Réparation : au démarrage, les répertoires manquants des offres déjà en base sont créés de manière idempotente ; une erreur est journalisée sans bloquer le démarrage. Un répertoire manquant est également recréé à la première écriture. Les fichiers présents sur disque sans ligne en base ne sont jamais supprimés automatiquement. | Validée |

Arborescence de référence :

```
storage/
├── offres/
│   ├── developpeur_java_OFF-78d636e6/
│   │   ├── habimana_bienaime/
│   │   │   ├── DOC-001.pdf
│   │   │   ├── DOC-002.pdf
│   │   │   └── DOC-003.pdf
│   │   └── uwase_marie_claire_CND-002/     homonyme suffixé par la candidature
│   │       └── DOC-010.pdf
│   └── OFF-78d636e6/                        images de la galerie (ped.offre.image-dir)
│       └── IMG-001.jpg
└── candidatures/                            anciens documents, conservés en l’état
```

Avant le dépôt, les pièces sont dans un dossier provisoire
`developpeur_java_OFF-78d636e6/habimana_bienaime_DIP-001/`, renommé au moment
de la postulation.

# 3. Matrice des permissions

Abréviations : Ent. = Entreprise ; Sec. DG = Secrétaire DG ; Dir. Pub. = Directeur de la Publication ; Ag. Pub. = Agent publication ; Resp. Prés. = Responsable de présélection ; Ag. Prés. = Agent de présélection ; Dipl. = Diplômé ; Gest. cpt = Gestionnaire de compte. Les permissions suivent la forme RESSOURCE\_ACTION ; la colonne de droite précise la portée (propres données ou toutes).

| **Objet** | **Permission** | **Ent.** | **Sec. DG** | **DG** | **Dir. Pub.** | **Ag. Pub.** | **Resp. Prés.** | **Ag. Prés.** | **Dipl.** | **Gest. cpt** | **Admin** | **Remarque / portée** |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| **Convention** | CONVENTION\_CREER | – | oui | oui | – | – | – | – | – | – | – | Téléversement du PDF signé inclus |
|  | CONVENTION\_MODIFIER | – | – | oui | – | – | – | – | – | – | – |  |
|  | CONVENTION\_SUPPRIMER | – | – | oui | – | – | – | – | – | – | – | Impossible si des offres sont liées (à confirmer) |
|  | CONVENTION\_SUSPENDRE / ACTIVER | – | – | oui | – | – | – | – | – | – | – | À confirmer : effet de la suspension |
|  | CONVENTION\_RESILIER | oui | – | oui | – | – | – | – | – | – | – | Motif et initiateur obligatoires ; entreprise : ses conventions |
|  | CONVENTION\_CONSULTER / TELECHARGER | oui | oui | oui | – | – | – | – | – | – | – | Entreprise : ses conventions uniquement |
| **Offre** | OFFRE\_CREER | – | – | – | – | oui | – | – | – | – | – | Crée en Brouillon |
|  | OFFRE\_MODIFIER | – | – | – | – | oui | – | – | – | – | – | Seulement en Brouillon, En\_attente, Suspendue |
|  | OFFRE\_SOUMETTRE | – | – | – | – | oui | – | – | – | – | – | Brouillon vers En\_attente |
|  | OFFRE\_SUPPRIMER | – | – | – | – | oui | – | – | – | – | – | Brouillon uniquement (à confirmer) |
|  | OFFRE\_VOIR\_EN\_ATTENTE | – | – | oui | oui | oui | – | – | – | – | – | Attribuable à d’autres profils à leur création |
|  | OFFRE\_VALIDER | – | – | – | oui | – | – | – | – | – | – | Publication et retour de Suspendue à Publiee |
|  | OFFRE\_SUSPENDRE | – | – | – | oui | – | – | – | – | – | – |  |
|  | OFFRE\_RETIRER | – | – | – | oui | – | – | – | – | – | – | Depuis Publiee ou Suspendue uniquement |
|  | OFFRE\_CONSULTER | oui | oui | oui | oui | oui | oui | oui | oui | oui | – | Diplômé : Publiee et Suspendue ; entreprise : ses offres |
| **Candidature** | CANDIDATURE\_DEPOSER | – | – | – | – | – | – | – | oui | – | – | Pendant Publiee et Suspendue |
|  | CANDIDATURE\_SUIVRE | – | – | – | – | – | – | – | oui | – | – | Ses candidatures |
|  | CANDIDATURE\_RETIRER | – | – | – | – | – | – | – | oui | – | – | Statut DESISTEE |
|  | CANDIDATURE\_CONSULTER\_DOSSIER | oui | – | – | – | – | oui | oui | – | – | – | Agent : son lot ; entreprise : présélectionnés après validation |
| **Présélection** | PRESELECTION\_REPARTIR | – | – | – | – | – | oui | – | – | – | – | Lots et quotas par offre |
|  | PRESELECTION\_FAIRE | – | – | – | – | – | – | oui | – | – | – | Traiter et valider son lot |
|  | PRESELECTION\_VALIDER | – | – | – | – | – | oui | – | – | – | – | Valider les lots ; revoir le travail d’un agent |
| **Sélection** | SELECTION\_PLANIFIER\_ENTRETIEN | oui | – | – | – | – | – | – | – | – | – | Jour et heure ; report ou annulation |
|  | SELECTION\_FAIRE | oui | – | – | – | – | – | – | – | – | – | Validation de la liste des sélectionnés |
|  | SELECTION\_ANNULER | oui | – | – | – | – | – | – | – | – | – |  |
|  | SELECTION\_CONSULTER | oui | – | – | – | – | oui | – | – | – | – | FONEA : liste des sélectionnés |
| **Mise en stage** | MISE\_EN\_STAGE\_FAIRE | – | – | – | – | – | oui | – | – | – | – | Décision par un responsable FONEA |
|  | MISE\_EN\_STAGE\_ANNULER | – | – | – | – | – | oui | – | – | – | – |  |
|  | MISE\_EN\_STAGE\_RENOUVELER | oui | – | – | – | – | – | – | – | – | – | Une seule fois (validation FONEA à confirmer) |
|  | MISE\_EN\_STAGE\_DECROCHAGE | oui | – | – | – | – | – | – | – | – | – | Seule l’entreprise ; motif du référentiel |
|  | MISE\_EN\_STAGE\_TERMINER | oui | – | – | – | – | – | – | – | – | – | À confirmer |
|  | MISE\_EN\_STAGE\_CONSULTER | oui | – | – | – | – | oui | – | oui | – | – | Entreprise : les siennes ; diplômé : la sienne |
| **Contrat** | CONTRAT\_CREER / ENVOYER | oui | – | – | – | – | – | – | – | – | – |  |
|  | CONTRAT\_ACCEPTER | – | – | – | – | – | – | – | oui | – | – | À confirmer (Valider n’était attribué à personne) |
|  | CONTRAT\_CONSULTER | oui | – | – | – | – | – | – | oui | – | – | Leurs contrats |
| **Notification** | NOTIFICATION\_RECEVOIR | oui | – | – | oui | oui | oui | oui | oui | – | – | Générées par le système |
|  | NOTIFICATION\_ENVOYER | – | – | – | – | – | – | – | – | – | – | Aucun envoi manuel (voir point 11) |
| **Statistiques** | STATISTIQUES\_CONSULTER | – | – | oui | oui | – | oui | – | – | – | – | À confirmer |
| **Référentiels** | REFERENTIEL\_GERER | – | – | – | – | – | – | – | – | – | oui | À confirmer |
| **Utilisateur** | UTILISATEUR\_CREER | – | – | – | – | – | – | – | oui | – | oui | Diplômé : son propre compte uniquement |
|  | UTILISATEUR\_MODIFIER / SUPPRIMER | – | – | – | – | – | – | – | – | – | oui |  |
|  | UTILISATEUR\_ATTRIBUER\_PROFIL | – | – | – | – | – | – | – | – | – | oui |  |
| **Compte** | CONNEXION / DECONNEXION / MODIFIER | oui | oui | oui | oui | oui | oui | oui | oui | oui | oui | Son propre compte |

L’ACPE n’est pas un profil : c’est un système externe qui échange par webhook HTTP avec des identifiants de service.

# 4. Limites connues à documenter dans la thèse

Ces choix sont assumés. Ils doivent être écrits comme des décisions de conception avec leur limite, pas laissés implicites.

* Offre Suspendue : les corrections sont visibles de tous avant la validation du Directeur (validation a posteriori). Une note de correction aide le Directeur à savoir quoi valider.
* Décrochage déclaré par l’entreprise seule
* Notification de publication envoyée à tous les diplômés, sans ciblage par secteur ou domaine.
* Pas d’historique de statuts : la traçabilité repose sur les colonnes d’audit et les journaux d’actions.
* Convention en PDF sans signature électronique : la preuve repose sur la vérification humaine du document téléversé (une empreinte du fichier est recommandée).
* Après résiliation d’une convention, les candidats déjà sélectionnés ou en stage poursuivent leur parcours chez l’entreprise concernée.
* Gestion des fichiers sur disque local : pas de stockage objet (type S3), pas de réplication ni de déduplication. La sauvegarde et la restauration du répertoire `storage/` incombent à l’exploitant.
* Le nom du dossier d’un candidat est figé à la création : un changement d’état civil ne renomme pas les dossiers existants, le chemin en base fait foi.
* Les pièces des candidatures rejetées ou désistées sont conservées pour la preuve ; leur purge relève de la politique de conservation.

# 5. Points à confirmer

| **N°** | **Point à confirmer** | **Hypothèse retenue dans ce document** |
| --- | --- | --- |
| 1 | La règle « le diplômé ne postule qu’à une seule offre à la fois » contredit « sélectionné pour plusieurs offres » | Plusieurs candidatures possibles ; l’ancienne règle est retirée |
| 2 | Liste unique des statuts de candidature et sens de VALIDEE | Huit statuts (paragraphe 1.2) ; VALIDEE = mise en stage décidée |
| 3 | Qui décide la mise en stage | Le responsable de présélection, pas tout agent de présélection |
| 4 | Noms et nombre de rôles | Responsable présélection = chef de présélection = responsable recrutements ; Agent publication = Agent Communication ; |
| 5 | Point de départ du délai de 3 mois et son effet | Validation de la présélection ; candidatures restantes caduques |
| 6 | Durée de 3 mois et renouvellement | 3 mois par période, soit 6 mois au plus ; validation FONEA du renouvellement à décider |
| 7 | Insertion : réponse du diplômé au contrat | Il accepte ou refuse ; stage terminé sans insertion enregistré |
| 8 | Affectation des lots de présélection | Proposée par le système, ajustée par le responsable |
| 9 | Effet de la suspension d’une convention | Non défini (à décider) |
| 10 | ACPE : acteur technique ou profil utilisateur | Acteur technique avec identifiants de service |
| 11 | BF09 « échanger des informations » : messagerie ou notifications | Notifications générées par le système uniquement |
| 12 | Suppressions | Convention : impossible si offres liées ; offre : Brouillon uniquement |
| 13 | Notification de publication | Envoyée à la première publication seulement |
| 14 | Contrôle de version et audit | Version contrôlée à chaque modification ; colonnes d’audit minimales |
| 15 | Arborescence : dossier du candidat directement sous le répertoire de l’offre ou sous un niveau `candidatures/` | Directement sous le répertoire de l’offre, sans niveau intermédiaire |
| 16 | Traitement des homonymes dans une même offre | Suffixe `_{idCandidature}` sur le dossier |
| 17 | Sort des pièces déposées avant la candidature | Dossier provisoire `{nom}_{prenom}_{idDiplome}` renommé au dépôt |
| 18 | Durée de conservation et purge des pièces personnelles | Conservation pour la preuve ; purge administrative documentée |
| 19 | Migration de la galerie d’images et du PDF de convention vers la nouvelle arborescence | Galerie et convention restent dans leurs répertoires actuels dans un premier temps |

# 6. Corrections à reporter dans le cahier des charges

* Section Conventions et ancienne RG-03 : remplacer « clôturer automatiquement les offres liées » par la règle RG-06 ci-dessus.
* Section Offres : retirer « Prolonger une offre » ; la date de clôture se modifie avant l’expiration via Suspendue.
* Section Recrutement : remplacer les statuts de candidature par la liste du paragraphe 1.2 et « supprimer manuellement un processus » par « annuler ».
* Besoins fonctionnels : renuméroter BF07, BF08 et BF09 (en double) ; BF07 « présélection validée par un agent » devient « validée par le responsable de présélection ».
* Table offre\_image : chemin VARCHAR(255) au lieu de VARCHAR(50), date\_ajout en DATETIME ; la limite de 5 images est contrôlée par l’application.
* Exigences non fonctionnelles : donner des valeurs mesurables (temps de réponse, nombre d’utilisateurs simultanés, disponibilité, fréquence et durée de conservation des sauvegardes) et ajouter la protection des données personnelles (CNI, diplômes, traitement par l’assistant IA).
* Glossaire : compléter la définition de FONEA et retirer les crochets restants ; préciser le périmètre (ce qui est dans le projet, ce qui est en perspective).
* Modules : « Insertion » est listé deux fois ; ajouter Notifications.
* Cas d’utilisation : le « certificat de fin de stage » est cité sans cas d’utilisation ; décrire candidature, présélection, sélection, mise en stage et insertion comme pour convention et offre.
* Matrice de traçabilité : remplacer « accepter/annuler une sélection » par la règle retenue et renseigner l’acteur de la ligne « supervision des insertions ».
* Besoins fonctionnels : ajouter « gestion des fichiers des candidatures » (répertoire par offre, sous-dossier par candidat) et la propriété de configuration `ped.stockage.offres-dir`.
* Schéma : le chemin des pièces reste porté par `Document.cheminFichier` (chemin absolu, recalculé lors des renommages) ; aucun nouveau champ n’est ajouté. Les pièces existantes dans `storage/candidatures` restent inchangées.
* Exigences non fonctionnelles : ajouter la sauvegarde et la restauration de `storage/`, le chiffrement au repos et la politique de purge des pièces personnelles.