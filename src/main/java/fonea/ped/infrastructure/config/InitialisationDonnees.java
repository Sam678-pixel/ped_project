package fonea.ped.infrastructure.config;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.MiseEnStage.MotifDecrochage;
import fonea.ped.domain.Offres.Competence;
import fonea.ped.domain.Offres.Critere;
import fonea.ped.domain.Offres.Domaine;
import fonea.ped.domain.Offres.Metier;
import fonea.ped.domain.Offres.Poste;
import fonea.ped.domain.Offres.PrerequisFormation;
import fonea.ped.domain.Offres.Qualification;
import fonea.ped.domain.Offres.Secteur;
import fonea.ped.domain.convention.model.MotifResiliation;
import fonea.ped.domain.convention.model.Programme;
import fonea.ped.domain.diplome.Diplome;
import fonea.ped.domain.entreprise.Entreprise;
import fonea.ped.domain.entreprise.EntrepriseSecteur;
import fonea.ped.domain.insertion.TypeContrat;
import fonea.ped.domain.recrutement.TypeDocument;
import fonea.ped.domain.securite.AgentFonea;
import fonea.ped.domain.securite.Permission;
import fonea.ped.domain.securite.Role;
import fonea.ped.domain.securite.RolePermission;
import fonea.ped.domain.securite.Utilisateur;
import fonea.ped.useCase.UseCaseConvention.ports.MotifResiliationRepository;
import fonea.ped.useCase.UseCaseConvention.ports.ProgrammeRepository;
import fonea.ped.useCase.useCaseDiplome.port.DiplomeRepository;
import fonea.ped.useCase.useCaseEntreprise.port.EntrepriseRepository;
import fonea.ped.useCase.useCaseInsertion.ports.TypeContratRepository;
import fonea.ped.useCase.useCaseMiseEnStage.ports.MotifDecrochageRepository;
import fonea.ped.useCase.useCaseOffres.ports.CompetenceRepository;
import fonea.ped.useCase.useCaseOffres.ports.CritereRepository;
import fonea.ped.useCase.useCaseOffres.ports.DomaineRepository;
import fonea.ped.useCase.useCaseOffres.ports.EntrepriseSecteurRepository;
import fonea.ped.useCase.useCaseOffres.ports.MetierRepository;
import fonea.ped.useCase.useCaseOffres.ports.PosteRepository;
import fonea.ped.useCase.useCaseOffres.ports.PrerequisRepository;
import fonea.ped.useCase.useCaseOffres.ports.QualificationRepository;
import fonea.ped.useCase.useCaseOffres.ports.SecteurRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.TypeDocumentRepository;
import fonea.ped.useCase.useCaseSecurite.AgentFoneaRepository;
import fonea.ped.useCase.useCaseSecurite.PermissionRepository;
import fonea.ped.useCase.useCaseSecurite.RolePermissionRepository;
import fonea.ped.useCase.useCaseSecurite.RoleRepository;
import fonea.ped.useCase.useCaseSecurite.UtilisateurRepository;

/**
 * Initialisation idempotente des données indispensables au démarrage :
 * rôles, permissions, compte administrateur, référentiel de base et, en
 * environnement de démonstration, trois comptes de test.
 *
 * <p>Sans ce jeu de données, l'API démarrerait mais personne ne pouvait se
 * connecter (aucun utilisateur) et aucun formulaire n'était utilisable (aucun
 * secteur, domaine, type de contrat...).</p>
 *
 * <p>Toutes les écritures utilisent les upserts des repositories : relancer
 * l'application ne duplique rien.</p>
 */
@Component
public class InitialisationDonnees implements ApplicationRunner {

    private static final Logger JOURNAL = LoggerFactory.getLogger(InitialisationDonnees.class);

    // ==================== Rôles (matrice ped1.md) ====================

    private static final String ROLE_ADMIN = "ROL_ADMIN";
    private static final String ROLE_DG = "ROL_DG";
    private static final String ROLE_SECRETAIRE_DG = "ROL_SECRETAIRE_DG";
    private static final String ROLE_DIRECTEUR_PUBLICATION = "ROL_DIRECTEUR_PUBLICATION";
    private static final String ROLE_AGENT_PUBLICATION = "ROL_AGENT_PUBLICATION";
    private static final String ROLE_RESPONSABLE_PRESELECTION = "ROL_RESPONSABLE_PRESELECTION";
    private static final String ROLE_AGENT_PRESELECTION = "ROL_AGENT_PRESELECTION";
    private static final String ROLE_ENTREPRISE = "ROL_ENTREPRISE";
    private static final String ROLE_DIPLOME = "ROL_DIPLOME";
    private static final String ROLE_GESTIONNAIRE_COMPTE = "ROL_GESTIONNAIRE_COMPTE";

    /** Code de permission -> description. */
    private static final Map<String, String> PERMISSIONS = new LinkedHashMap<>();

    static {
        // Convention
        PERMISSIONS.put("CONVENTION_CREER", "Créer une convention");
        PERMISSIONS.put("CONVENTION_MODIFIER", "Modifier une convention");
        PERMISSIONS.put("CONVENTION_SUPPRIMER", "Supprimer une convention");
        PERMISSIONS.put("CONVENTION_SUSPENDRE", "Suspendre une convention");
        PERMISSIONS.put("CONVENTION_ACTIVER", "Activer une convention");
        PERMISSIONS.put("CONVENTION_RESILIER", "Résilier une convention");
        PERMISSIONS.put("CONVENTION_CONSULTER", "Consulter une convention");
        PERMISSIONS.put("CONVENTION_TELECHARGER", "Télécharger le PDF d'une convention");

        // Offre
        PERMISSIONS.put("OFFRE_CREER", "Créer une offre de stage");
        PERMISSIONS.put("OFFRE_MODIFIER", "Modifier une offre de stage");
        PERMISSIONS.put("OFFRE_SOUMETTRE", "Soumettre une offre (Brouillon -> En_attente)");
        PERMISSIONS.put("OFFRE_SUPPRIMER", "Supprimer une offre en brouillon");
        PERMISSIONS.put("OFFRE_VOIR_EN_ATTENTE", "Voir les offres en attente");
        PERMISSIONS.put("OFFRE_VALIDER", "Valider/publier une offre");
        PERMISSIONS.put("OFFRE_SUSPENDRE", "Suspendre une offre");
        PERMISSIONS.put("OFFRE_RETIRER", "Retirer une offre");
        PERMISSIONS.put("OFFRE_CONSULTER", "Consulter les offres de stage");

        // Candidature
        PERMISSIONS.put("CANDIDATURE_DEPOSER", "Déposer une candidature");
        PERMISSIONS.put("CANDIDATURE_SUIVRE", "Suivre ses candidatures");
        PERMISSIONS.put("CANDIDATURE_RETIRER", "Retirer une candidature");
        PERMISSIONS.put("CANDIDATURE_REJETER", "Rejeter une candidature");
        PERMISSIONS.put("CANDIDATURE_CONSULTER_DOSSIER", "Consulter un dossier de candidature");

        // Présélection
        PERMISSIONS.put("PRESELECTION_REPARTIR", "Répartir les lots de présélection");
        PERMISSIONS.put("PRESELECTION_FAIRE", "Présélectionner un lot");
        PERMISSIONS.put("PRESELECTION_VALIDER", "Valider les lots de présélection");

        // Sélection
        PERMISSIONS.put("SELECTION_PLANIFIER_ENTRETIEN", "Planifier un entretien");
        PERMISSIONS.put("SELECTION_FAIRE", "Sélectionner un candidat");
        PERMISSIONS.put("SELECTION_ANNULER", "Annuler une sélection");
        PERMISSIONS.put("SELECTION_CONSULTER", "Consulter les sélections");

        // Mise en stage
        PERMISSIONS.put("MISE_EN_STAGE_FAIRE", "Décider et enregistrer une mise en stage");
        PERMISSIONS.put("MISE_EN_STAGE_ANNULER", "Annuler une mise en stage");
        PERMISSIONS.put("MISE_EN_STAGE_RENOUVELER", "Renouveler une mise en stage");
        PERMISSIONS.put("MISE_EN_STAGE_DECROCHAGE", "Déclarer un décrochage");
        PERMISSIONS.put("MISE_EN_STAGE_TERMINER", "Terminer une mise en stage");
        PERMISSIONS.put("MISE_EN_STAGE_CONSULTER", "Consulter les mises en stage");

        // Contrat
        PERMISSIONS.put("CONTRAT_CREER", "Créer un contrat");
        PERMISSIONS.put("CONTRAT_ENVOYER", "Envoyer un contrat");
        PERMISSIONS.put("CONTRAT_ACCEPTER", "Accepter ou refuser un contrat");
        PERMISSIONS.put("CONTRAT_CONSULTER", "Consulter les contrats");

        // Notification
        PERMISSIONS.put("NOTIFICATION_RECEVOIR", "Recevoir des notifications");
        PERMISSIONS.put("NOTIFICATION_ENVOYER", "Envoyer une notification (aucun envoi manuel)");

        // Statistiques, référentiel, utilisateurs et compte
        PERMISSIONS.put("STATISTIQUES_CONSULTER", "Consulter les statistiques");
        PERMISSIONS.put("REFERENTIEL_GERER", "Administrer le référentiel");
        // Lecture du référentiel : nécessaire à tous les formulaires, non
        // prévue par la matrice (qui ne liste que REFERENTIEL_GERER).
        PERMISSIONS.put("REFERENTIEL_CONSULTER", "Consulter le référentiel");
        PERMISSIONS.put("UTILISATEUR_CREER", "Créer un utilisateur");
        PERMISSIONS.put("UTILISATEUR_MODIFIER", "Modifier un utilisateur");
        PERMISSIONS.put("UTILISATEUR_SUPPRIMER", "Supprimer un utilisateur");
        PERMISSIONS.put("UTILISATEUR_ATTRIBUER_PROFIL", "Attribuer un profil");
        PERMISSIONS.put("CONNEXION", "Se connecter");
        PERMISSIONS.put("DECONNEXION", "Se déconnecter");
        PERMISSIONS.put("COMPTE_MODIFIER", "Modifier son compte");
    }

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AgentFoneaRepository agentFoneaRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecteurRepository secteurRepository;
    private final DomaineRepository domaineRepository;
    private final MetierRepository metierRepository;
    private final PosteRepository posteRepository;
    private final CompetenceRepository competenceRepository;
    private final CritereRepository critereRepository;
    private final PrerequisRepository prerequisRepository;
    private final QualificationRepository qualificationRepository;
    private final TypeContratRepository typeContratRepository;
    private final TypeDocumentRepository typeDocumentRepository;
    private final MotifDecrochageRepository motifDecrochageRepository;
    private final MotifResiliationRepository motifResiliationRepository;
    private final ProgrammeRepository programmeRepository;

    private final EntrepriseRepository entrepriseRepository;
    private final EntrepriseSecteurRepository entrepriseSecteurRepository;
    private final DiplomeRepository diplomeRepository;

    @Value("${ped.securite.admin.email:admin@fonea.bi}")
    private String adminEmail;

    @Value("${ped.securite.admin.mot-de-passe:Admin@2026}")
    private String adminMotDePasse;

    @Value("${ped.securite.demo:true}")
    private boolean demoActive;

    public InitialisationDonnees(RoleRepository roleRepository,
                                 PermissionRepository permissionRepository,
                                 RolePermissionRepository rolePermissionRepository,
                                 UtilisateurRepository utilisateurRepository,
                                 AgentFoneaRepository agentFoneaRepository,
                                 PasswordEncoder passwordEncoder,
                                 SecteurRepository secteurRepository,
                                 DomaineRepository domaineRepository,
                                 MetierRepository metierRepository,
                                 PosteRepository posteRepository,
                                 CompetenceRepository competenceRepository,
                                 CritereRepository critereRepository,
                                 PrerequisRepository prerequisRepository,
                                 QualificationRepository qualificationRepository,
                                 TypeContratRepository typeContratRepository,
                                 TypeDocumentRepository typeDocumentRepository,
                                 MotifDecrochageRepository motifDecrochageRepository,
                                 MotifResiliationRepository motifResiliationRepository,
                                 ProgrammeRepository programmeRepository,
                                 EntrepriseRepository entrepriseRepository,
                                 EntrepriseSecteurRepository entrepriseSecteurRepository,
                                 DiplomeRepository diplomeRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.agentFoneaRepository = agentFoneaRepository;
        this.passwordEncoder = passwordEncoder;
        this.secteurRepository = secteurRepository;
        this.domaineRepository = domaineRepository;
        this.metierRepository = metierRepository;
        this.posteRepository = posteRepository;
        this.competenceRepository = competenceRepository;
        this.critereRepository = critereRepository;
        this.prerequisRepository = prerequisRepository;
        this.qualificationRepository = qualificationRepository;
        this.typeContratRepository = typeContratRepository;
        this.typeDocumentRepository = typeDocumentRepository;
        this.motifDecrochageRepository = motifDecrochageRepository;
        this.motifResiliationRepository = motifResiliationRepository;
        this.programmeRepository = programmeRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.entrepriseSecteurRepository = entrepriseSecteurRepository;
        this.diplomeRepository = diplomeRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        initialiserRolesEtPermissions();
        String idAdmin = initialiserAdministrateur();
        initialiserReferentiel();
        if (demoActive) {
            initialiserDemonstration(idAdmin);
        }
        JOURNAL.info("Initialisation des données terminée (admin={}).", adminEmail);
    }

    // ==================== Sécurité ====================

    private void initialiserRolesEtPermissions() {
        roleRepository.sauvegarder(new Role(ROLE_ADMIN, "ADMIN", "Administrateur"));
        roleRepository.sauvegarder(new Role(ROLE_DG, "DG", "Directeur Général"));
        roleRepository.sauvegarder(new Role(ROLE_SECRETAIRE_DG, "SECRETAIRE_DG", "Secrétaire DG"));
        roleRepository.sauvegarder(new Role(ROLE_DIRECTEUR_PUBLICATION,
                "DIRECTEUR_PUBLICATION", "Directeur de la Publication"));
        roleRepository.sauvegarder(new Role(ROLE_AGENT_PUBLICATION,
                "AGENT_PUBLICATION", "Agent publication"));
        roleRepository.sauvegarder(new Role(ROLE_RESPONSABLE_PRESELECTION,
                "RESPONSABLE_PRESELECTION", "Responsable de présélection"));
        roleRepository.sauvegarder(new Role(ROLE_AGENT_PRESELECTION,
                "AGENT_PRESELECTION", "Agent de présélection"));
        roleRepository.sauvegarder(new Role(ROLE_ENTREPRISE, "ENTREPRISE", "Entreprise"));
        roleRepository.sauvegarder(new Role(ROLE_DIPLOME, "DIPLOME", "Diplômé"));
        roleRepository.sauvegarder(new Role(ROLE_GESTIONNAIRE_COMPTE,
                "GESTIONNAIRE_COMPTE", "Gestionnaire de compte"));

        for (Map.Entry<String, String> entree : PERMISSIONS.entrySet()) {
            permissionRepository.sauvegarder(new Permission(
                    idPermission(entree.getKey()), entree.getKey(), entree.getValue()));
        }

        // L'administrateur reste superutilisateur pour l'administration technique.
        for (String code : PERMISSIONS.keySet()) {
            accorder(ROLE_ADMIN, code);
        }

        // --- Rôles FONEA de la matrice ---
        accorder(ROLE_DG, List.of(
                "CONVENTION_CREER", "CONVENTION_MODIFIER", "CONVENTION_SUPPRIMER",
                "CONVENTION_SUSPENDRE", "CONVENTION_ACTIVER", "CONVENTION_RESILIER",
                "CONVENTION_CONSULTER", "CONVENTION_TELECHARGER",
                "OFFRE_VOIR_EN_ATTENTE", "OFFRE_CONSULTER",
                "STATISTIQUES_CONSULTER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        accorder(ROLE_SECRETAIRE_DG, List.of(
                "CONVENTION_CREER", "CONVENTION_CONSULTER", "CONVENTION_TELECHARGER",
                "OFFRE_CONSULTER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        accorder(ROLE_DIRECTEUR_PUBLICATION, List.of(
                "OFFRE_VOIR_EN_ATTENTE", "OFFRE_VALIDER", "OFFRE_SUSPENDRE",
                "OFFRE_RETIRER", "OFFRE_CONSULTER",
                "NOTIFICATION_RECEVOIR", "STATISTIQUES_CONSULTER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        accorder(ROLE_AGENT_PUBLICATION, List.of(
                "OFFRE_CREER", "OFFRE_MODIFIER", "OFFRE_SOUMETTRE", "OFFRE_SUPPRIMER",
                "OFFRE_VOIR_EN_ATTENTE", "OFFRE_CONSULTER",
                "NOTIFICATION_RECEVOIR",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        accorder(ROLE_RESPONSABLE_PRESELECTION, List.of(
                "OFFRE_CONSULTER",
                "CANDIDATURE_CONSULTER_DOSSIER", "CANDIDATURE_REJETER",
                "PRESELECTION_REPARTIR", "PRESELECTION_VALIDER",
                "SELECTION_CONSULTER",
                "MISE_EN_STAGE_FAIRE", "MISE_EN_STAGE_ANNULER", "MISE_EN_STAGE_CONSULTER",
                "NOTIFICATION_RECEVOIR", "STATISTIQUES_CONSULTER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        accorder(ROLE_AGENT_PRESELECTION, List.of(
                "OFFRE_CONSULTER",
                "CANDIDATURE_CONSULTER_DOSSIER", "CANDIDATURE_REJETER",
                "PRESELECTION_FAIRE",
                "NOTIFICATION_RECEVOIR",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        // --- Entreprise ---
        accorder(ROLE_ENTREPRISE, List.of(
                "CONVENTION_CREER", "CONVENTION_RESILIER",
                "CONVENTION_CONSULTER", "CONVENTION_TELECHARGER",
                "OFFRE_CONSULTER",
                "CANDIDATURE_CONSULTER_DOSSIER",
                "SELECTION_PLANIFIER_ENTRETIEN", "SELECTION_FAIRE",
                "SELECTION_ANNULER", "SELECTION_CONSULTER",
                "MISE_EN_STAGE_RENOUVELER", "MISE_EN_STAGE_DECROCHAGE",
                "MISE_EN_STAGE_TERMINER", "MISE_EN_STAGE_CONSULTER",
                "CONTRAT_CREER", "CONTRAT_ENVOYER", "CONTRAT_CONSULTER",
                "NOTIFICATION_RECEVOIR",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        // --- Diplômé ---
        accorder(ROLE_DIPLOME, List.of(
                "CANDIDATURE_DEPOSER", "CANDIDATURE_SUIVRE", "CANDIDATURE_RETIRER",
                "OFFRE_CONSULTER",
                "MISE_EN_STAGE_CONSULTER",
                "CONTRAT_ACCEPTER", "CONTRAT_CONSULTER",
                "NOTIFICATION_RECEVOIR", "UTILISATEUR_CREER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        // --- Gestionnaire de compte ---
        accorder(ROLE_GESTIONNAIRE_COMPTE, List.of(
                "OFFRE_CONSULTER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));
    }

    private void accorder(String idRole, List<String> codes) {
        for (String code : codes) {
            accorder(idRole, code);
        }
    }

    private void accorder(String idRole, String codePermission) {
        rolePermissionRepository.sauvegarder(
                new RolePermission(idRole, idPermission(codePermission)));
    }

    private static String idPermission(String code) {
        return "PRM_" + code;
    }

    private String initialiserAdministrateur() {
        Optional<Utilisateur> existant = utilisateurRepository.trouverParEmail(adminEmail);
        if (existant.isPresent()) {
            Utilisateur admin = existant.get();
            if (!ROLE_ADMIN.equals(admin.getIdRole())) {
                admin.changerRole(ROLE_ADMIN);
                utilisateurRepository.sauvegarder(admin);
            }
            creerAgentSiAbsent("AGT_ADMIN", "FONEA", "Administrateur",
                    "Administrateur", admin.getIdUtilisateur());
            return admin.getIdUtilisateur();
        }

        String idAdmin = utilisateurRepository.existeParId("USR_ADMIN")
                ? utilisateurRepository.prochainId()
                : "USR_ADMIN";
        Utilisateur admin = new Utilisateur(
                idAdmin,
                adminEmail,
                passwordEncoder.encode(adminMotDePasse),
                null,
                ROLE_ADMIN);
        utilisateurRepository.sauvegarder(admin);
        creerAgentSiAbsent("AGT_ADMIN", "FONEA", "Administrateur",
                "Administrateur", idAdmin);
        return idAdmin;
    }

    private void creerAgentSiAbsent(String idAgent, String nom, String prenom,
                                    String fonction, String idUtilisateur) {
        if (!agentFoneaRepository.existeParId(idAgent)) {
            agentFoneaRepository.sauvegarder(
                    new AgentFonea(idAgent, nom, prenom, fonction, idUtilisateur));
        }
    }

    // ==================== Référentiel ====================

    private void initialiserReferentiel() {
        // Secteurs
        secteurRepository.sauvegarder(new Secteur("SEC_INFO", "Informatique"));
        secteurRepository.sauvegarder(new Secteur("SEC_FIN", "Finance"));
        secteurRepository.sauvegarder(new Secteur("SEC_SANTE", "Santé"));
        secteurRepository.sauvegarder(new Secteur("SEC_EDU", "Éducation"));
        secteurRepository.sauvegarder(new Secteur("SEC_AGRI", "Agriculture"));

        // Domaines
        domaineRepository.sauvegarder(new Domaine("DOM_DEV", "Développement logiciel"));
        domaineRepository.sauvegarder(new Domaine("DOM_DATA", "Data et analyse"));
        domaineRepository.sauvegarder(new Domaine("DOM_RESEAU", "Réseaux et sécurité"));
        domaineRepository.sauvegarder(new Domaine("DOM_GESTION", "Gestion et comptabilité"));

        // Métiers et postes
        metierRepository.sauvegarder(new Metier("MET_DEV", "Développeur", "SEC_INFO"));
        metierRepository.sauvegarder(new Metier("MET_COMPTA", "Comptable", "SEC_FIN"));
        posteRepository.sauvegarder(new Poste("POS_DEV_JUNIOR", "Développeur junior", "MET_DEV"));
        posteRepository.sauvegarder(new Poste("POS_ASSISTANT_COMPTA",
                "Assistant comptable", "MET_COMPTA"));

        // Compétences, critères, prérequis, qualifications
        competenceRepository.sauvegarder(new Competence("COMP_JAVA", "Java"));
        competenceRepository.sauvegarder(new Competence("COMP_SQL", "SQL"));
        competenceRepository.sauvegarder(new Competence("COMP_COMM", "Communication"));

        critereRepository.sauvegarder(new Critere("CRIT_JUNIOR", 18, 30, "Licence"));
        critereRepository.sauvegarder(new Critere("CRIT_SENIOR", 25, 45, "Master"));

        prerequisRepository.sauvegarder(new PrerequisFormation(
                "PREQ_BAC", "Baccalauréat", null, "Baccalauréat"));
        prerequisRepository.sauvegarder(new PrerequisFormation(
                "PREQ_FR", "Français courant", null, "Français courant"));

        qualificationRepository.sauvegarder(
                new Qualification("QUAL_DEV", "Développeur junior", "MET_DEV"));
        qualificationRepository.sauvegarder(
                new Qualification("QUAL_COMPTA", "Comptable junior", "MET_COMPTA"));

        // Types de contrat
        typeContratRepository.sauvegarder(new TypeContrat("TC_CDI", "CDI"));
        typeContratRepository.sauvegarder(new TypeContrat("TC_CDD", "CDD"));
        typeContratRepository.sauvegarder(new TypeContrat("TC_STAGE", "Stage"));

        // Types de document : les identifiants CV, IDENTITE, DIPLOME, RECEPISSE
        // et PHOTO sont exigés par RG-23. LETTRE reste facultative.
        typeDocumentRepository.sauvegarder(new TypeDocument("CV", "Curriculum vitae"));
        typeDocumentRepository.sauvegarder(new TypeDocument("IDENTITE", "Pièce d'identité"));
        typeDocumentRepository.sauvegarder(new TypeDocument("DIPLOME", "Diplôme"));
        typeDocumentRepository.sauvegarder(new TypeDocument("RECEPISSE", "Récépissé"));
        typeDocumentRepository.sauvegarder(new TypeDocument("PHOTO", "Photo"));
        typeDocumentRepository.sauvegarder(new TypeDocument("LETTRE", "Lettre de motivation"));

        // Motifs
        motifDecrochageRepository.sauvegarder(
                new MotifDecrochage("MD_ABANDON", "Abandon du stage", "VOLONTAIRE"));
        motifDecrochageRepository.sauvegarder(
                new MotifDecrochage("MD_MALADIE", "Raison médicale", "INVOLONTAIRE"));
        motifDecrochageRepository.sauvegarder(
                new MotifDecrochage("MD_INCOMPATIBILITE", "Incompatibilité", "INVOLONTAIRE"));

        motifResiliationRepository.sauvegarder(
                new MotifResiliation("MR_FIN", "Fin de programme"));
        motifResiliationRepository.sauvegarder(
                new MotifResiliation("MR_MANQUEMENT", "Manquement aux obligations"));
        motifResiliationRepository.sauvegarder(
                new MotifResiliation("MR_COMMUN", "Accord commun"));

        // Programmes
        programmeRepository.sauvegarder(new Programme("PROG_LICENCE", "Licence", "DIPLOME"));
        programmeRepository.sauvegarder(new Programme("PROG_MASTER", "Master", "DIPLOME"));
        programmeRepository.sauvegarder(new Programme("PROG_BTS", "BTS", "DIPLOME"));
    }

    // ==================== Démonstration ====================

    /**
     * Crée trois comptes de test et leurs profils, pour pouvoir dérouler le
     * flux complet sans écrire de SQL. Désactivable avec
     * {@code ped.securite.demo=false}.
     */
    private void initialiserDemonstration(String idAdmin) {
        // L'agent de démonstration porte le rôle d'agent de présélection : il
        // alimente l'équipe de présélection (RG-31) et permet de dérouler le
        // flux de répartition. Les autres rôles FONEA sont couverts par l'admin.
        String idAgent = creerUtilisateurSiAbsent(
                "USR_AGENT", "agent@fonea.bi", "Agent@2026", ROLE_AGENT_PRESELECTION);
        creerAgentSiAbsent("AGT_DEMO", "Ndayishimiye", "Claude",
                "Agent de placement", idAgent);

        String idEntreprise = creerUtilisateurSiAbsent(
                "USR_ENTREPRISE", "entreprise@demo.bi", "Entreprise@2026", ROLE_ENTREPRISE);
        if (!entrepriseRepository.existeParId("ENT_DEMO")) {
            entrepriseRepository.sauvegarder(new Entreprise(
                    "ENT_DEMO",
                    "Entreprise Démo SARL",
                    "Avenue de l'Indépendance, Bujumbura",
                    "NIU-DEMO-0001",
                    idEntreprise));
            entrepriseSecteurRepository.sauvegarder(
                    new EntrepriseSecteur("ENT_DEMO", "SEC_INFO"));
        }

        String idDiplome = creerUtilisateurSiAbsent(
                "USR_DIPLOME", "diplome@demo.bi", "Diplome@2026", ROLE_DIPLOME);
        if (!diplomeRepository.existeParId("DIP_DEMO")) {
            diplomeRepository.sauvegarder(new Diplome(
                    "DIP_DEMO",
                    "Nkurunziza",
                    "Alice",
                    LocalDate.of(1998, 5, 12),
                    "F",
                    "Licence",
                    "2024",
                    "Informatique",
                    idDiplome));
        }

        JOURNAL.info("Comptes de démonstration prêts : agent@fonea.bi, "
                + "entreprise@demo.bi, diplome@demo.bi (admin={}).", idAdmin);
    }

    private String creerUtilisateurSiAbsent(String idParDefaut, String email,
                                            String motDePasse, String idRole) {
        Optional<Utilisateur> existant = utilisateurRepository.trouverParEmail(email);
        if (existant.isPresent()) {
            Utilisateur utilisateur = existant.get();
            if (!idRole.equals(utilisateur.getIdRole())) {
                utilisateur.changerRole(idRole);
                utilisateurRepository.sauvegarder(utilisateur);
            }
            return utilisateur.getIdUtilisateur();
        }
        String id = utilisateurRepository.existeParId(idParDefaut)
                ? utilisateurRepository.prochainId()
                : idParDefaut;
        utilisateurRepository.sauvegarder(new Utilisateur(
                id, email, passwordEncoder.encode(motDePasse), null, idRole));
        return id;
    }
}
