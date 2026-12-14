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

import fonea.ped.entity.MiseEnStage.MotifDecrochage;
import fonea.ped.entity.Offres.Competence;
import fonea.ped.entity.Offres.Critere;
import fonea.ped.entity.Offres.Domaine;
import fonea.ped.entity.Offres.Metier;
import fonea.ped.entity.Offres.Poste;
import fonea.ped.entity.Offres.PrerequisFormation;
import fonea.ped.entity.Offres.Qualification;
import fonea.ped.entity.Offres.Secteur;
import fonea.ped.entity.convention.model.MotifResiliation;
import fonea.ped.entity.convention.model.Programme;
import fonea.ped.entity.diplome.Diplome;
import fonea.ped.entity.entreprise.Entreprise;
import fonea.ped.entity.entreprise.EntrepriseSecteur;
import fonea.ped.entity.insertion.TypeContrat;
import fonea.ped.entity.recrutement.TypeDocument;
import fonea.ped.entity.securite.AgentFonea;
import fonea.ped.entity.securite.Permission;
import fonea.ped.entity.securite.Role;
import fonea.ped.entity.securite.RolePermission;
import fonea.ped.entity.securite.Utilisateur;
import fonea.ped.usecase.convention.MotifResiliationRepository;
import fonea.ped.usecase.parametres.ProgrammeRepository;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.entreprise.EntrepriseRepository;
import fonea.ped.usecase.parametres.TypeContratRepository;
import fonea.ped.usecase.miseEnStage.MotifDecrochageRepository;
import fonea.ped.usecase.parametres.CompetenceRepository;
import fonea.ped.usecase.parametres.CritereRepository;
import fonea.ped.usecase.parametres.DomaineRepository;
import fonea.ped.usecase.parametres.MetierRepository;
import fonea.ped.usecase.parametres.PosteRepository;
import fonea.ped.usecase.parametres.PrerequisRepository;
import fonea.ped.usecase.parametres.QualificationRepository;
import fonea.ped.usecase.parametres.SecteurRepository;
import fonea.ped.usecase.parametres.TypeDocumentRepository;
import fonea.ped.usecase.utilisateur.AgentFoneaRepository;
import fonea.ped.usecase.utilisateur.permission.PermissionRepository;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;
import fonea.ped.usecase.parametres.RoleRepository;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;

/**
 * Initialisation idempotente des donnÃ©es indispensables au dÃ©marrage :
 * rÃ´les, permissions, compte administrateur, rÃ©fÃ©rentiel de base et, en
 * environnement de dÃ©monstration, trois comptes de test.
 *
 * <p>Sans ce jeu de donnÃ©es, l'API dÃ©marrerait mais personne ne pouvait se
 * connecter (aucun utilisateur) et aucun formulaire n'Ã©tait utilisable (aucun
 * secteur, domaine, type de contrat...).</p>
 *
 * <p>Toutes les Ã©critures utilisent les upserts des repositories : relancer
 * l'application ne duplique rien.</p>
 */
@Component
public class InitialisationDonnees implements ApplicationRunner {

    private static final Logger JOURNAL = LoggerFactory.getLogger(InitialisationDonnees.class);

    // ==================== RÃ´les (matrice ped1.md) ====================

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
        PERMISSIONS.put("CONVENTION_CREER", "CrÃ©er une convention");
        PERMISSIONS.put("CONVENTION_MODIFIER", "Modifier une convention");
        PERMISSIONS.put("CONVENTION_SUPPRIMER", "Supprimer une convention");
        PERMISSIONS.put("CONVENTION_SUSPENDRE", "Suspendre une convention");
        PERMISSIONS.put("CONVENTION_ACTIVER", "Activer une convention");
        PERMISSIONS.put("CONVENTION_RESILIER", "RÃ©silier une convention");
        PERMISSIONS.put("CONVENTION_CONSULTER", "Consulter une convention");
        PERMISSIONS.put("CONVENTION_TELECHARGER", "TÃ©lÃ©charger le PDF d'une convention");

        // Offre
        PERMISSIONS.put("OFFRE_CREER", "CrÃ©er une offre de stage");
        PERMISSIONS.put("OFFRE_MODIFIER", "Modifier une offre de stage");
        PERMISSIONS.put("OFFRE_SOUMETTRE", "Soumettre une offre (Brouillon -> En_attente)");
        PERMISSIONS.put("OFFRE_SUPPRIMER", "Supprimer une offre en brouillon");
        PERMISSIONS.put("OFFRE_VOIR_EN_ATTENTE", "Voir les offres en attente");
        PERMISSIONS.put("OFFRE_VALIDER", "Valider/publier une offre");
        PERMISSIONS.put("OFFRE_SUSPENDRE", "Suspendre une offre");
        PERMISSIONS.put("OFFRE_RETIRER", "Retirer une offre");
        PERMISSIONS.put("OFFRE_CONSULTER", "Consulter les offres de stage");

        // Candidature
        PERMISSIONS.put("CANDIDATURE_DEPOSER", "DÃ©poser une candidature");
        PERMISSIONS.put("CANDIDATURE_SUIVRE", "Suivre ses candidatures");
        PERMISSIONS.put("CANDIDATURE_RETIRER", "Retirer une candidature");
        PERMISSIONS.put("CANDIDATURE_REJETER", "Rejeter une candidature");
        PERMISSIONS.put("CANDIDATURE_CONSULTER_DOSSIER", "Consulter un dossier de candidature");

        // PrÃ©sÃ©lection
        PERMISSIONS.put("PRESELECTION_REPARTIR", "RÃ©partir les lots de prÃ©sÃ©lection");
        PERMISSIONS.put("PRESELECTION_FAIRE", "PrÃ©sÃ©lectionner un lot");
        PERMISSIONS.put("PRESELECTION_VALIDER", "Valider les lots de prÃ©sÃ©lection");

        // SÃ©lection
        PERMISSIONS.put("SELECTION_PLANIFIER_ENTRETIEN", "Planifier un entretien");
        PERMISSIONS.put("SELECTION_FAIRE", "SÃ©lectionner un candidat");
        PERMISSIONS.put("SELECTION_ANNULER", "Annuler une sÃ©lection");
        PERMISSIONS.put("SELECTION_CONSULTER", "Consulter les sÃ©lections");

        // Mise en stage
        PERMISSIONS.put("MISE_EN_STAGE_FAIRE", "DÃ©cider et enregistrer une mise en stage");
        PERMISSIONS.put("MISE_EN_STAGE_ANNULER", "Annuler une mise en stage");
        PERMISSIONS.put("MISE_EN_STAGE_RENOUVELER", "Renouveler une mise en stage");
        PERMISSIONS.put("MISE_EN_STAGE_DECROCHAGE", "DÃ©clarer un dÃ©crochage");
        PERMISSIONS.put("MISE_EN_STAGE_TERMINER", "Terminer une mise en stage");
        PERMISSIONS.put("MISE_EN_STAGE_CONSULTER", "Consulter les mises en stage");

        // Contrat
        PERMISSIONS.put("CONTRAT_CREER", "CrÃ©er un contrat");
        PERMISSIONS.put("CONTRAT_ENVOYER", "Envoyer un contrat");
        PERMISSIONS.put("CONTRAT_ACCEPTER", "Accepter ou refuser un contrat");
        PERMISSIONS.put("CONTRAT_CONSULTER", "Consulter les contrats");

        // Notification
        PERMISSIONS.put("NOTIFICATION_RECEVOIR", "Recevoir des notifications");
        PERMISSIONS.put("NOTIFICATION_ENVOYER", "Envoyer une notification (aucun envoi manuel)");

        // Statistiques, rÃ©fÃ©rentiel, utilisateurs et compte
        PERMISSIONS.put("STATISTIQUES_CONSULTER", "Consulter les statistiques");
        PERMISSIONS.put("REFERENTIEL_GERER", "Administrer le rÃ©fÃ©rentiel");
        // Lecture du rÃ©fÃ©rentiel : nÃ©cessaire Ã  tous les formulaires, non
        // prÃ©vue par la matrice (qui ne liste que REFERENTIEL_GERER).
        PERMISSIONS.put("REFERENTIEL_CONSULTER", "Consulter le rÃ©fÃ©rentiel");
        PERMISSIONS.put("UTILISATEUR_CREER", "CrÃ©er un utilisateur");
        PERMISSIONS.put("UTILISATEUR_MODIFIER", "Modifier un utilisateur");
        PERMISSIONS.put("UTILISATEUR_SUPPRIMER", "Supprimer un utilisateur");
        PERMISSIONS.put("UTILISATEUR_ATTRIBUER_PROFIL", "Attribuer un profil");
        PERMISSIONS.put("CONNEXION", "Se connecter");
        PERMISSIONS.put("DECONNEXION", "Se dÃ©connecter");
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
        JOURNAL.info("Initialisation des donnÃ©es terminÃ©e (admin={}).", adminEmail);
    }

    // ==================== SÃ©curitÃ© ====================

    private void initialiserRolesEtPermissions() {
        sauvegarderRole(ROLE_ADMIN, "ADMIN", "Administrateur");
        sauvegarderRole(ROLE_DG, "DG", "Directeur GÃ©nÃ©ral");
        sauvegarderRole(ROLE_SECRETAIRE_DG, "SECRETAIRE_DG", "SecrÃ©taire DG");
        sauvegarderRole(ROLE_DIRECTEUR_PUBLICATION,
                "DIRECTEUR_PUBLICATION", "Directeur de la Publication");
        sauvegarderRole(ROLE_AGENT_PUBLICATION,
                "AGENT_PUBLICATION", "Agent publication");
        sauvegarderRole(ROLE_RESPONSABLE_PRESELECTION,
                "RESPONSABLE_PRESELECTION", "Responsable de prÃ©sÃ©lection");
        sauvegarderRole(ROLE_AGENT_PRESELECTION,
                "AGENT_PRESELECTION", "Agent de prÃ©sÃ©lection");
        sauvegarderRole(ROLE_ENTREPRISE, "ENTREPRISE", "Entreprise");
        sauvegarderRole(ROLE_DIPLOME, "DIPLOME", "DiplÃ´mÃ©");
        sauvegarderRole(ROLE_GESTIONNAIRE_COMPTE,
                "GESTIONNAIRE_COMPTE", "Gestionnaire de compte");

        for (Map.Entry<String, String> entree : PERMISSIONS.entrySet()) {
            sauvegarderPermission(entree.getKey(), entree.getValue());
        }

        // L'administrateur reste superutilisateur pour l'administration technique.
        // Les liens ne sont semÃ©s qu'une fois : un retrait via le module C doit
        // survivre au redÃ©marrage de l'application.
        if (rolePermissionRepository.trouverParRole(ROLE_ADMIN).isEmpty()) {
            for (String code : PERMISSIONS.keySet()) {
                accorder(ROLE_ADMIN, code);
            }
        }

        // --- RÃ´les FONEA de la matrice ---
        accorderSiVierge(ROLE_DG, List.of(
                "CONVENTION_CREER", "CONVENTION_MODIFIER", "CONVENTION_SUPPRIMER",
                "CONVENTION_SUSPENDRE", "CONVENTION_ACTIVER", "CONVENTION_RESILIER",
                "CONVENTION_CONSULTER", "CONVENTION_TELECHARGER",
                "OFFRE_VOIR_EN_ATTENTE", "OFFRE_CONSULTER",
                "STATISTIQUES_CONSULTER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        accorderSiVierge(ROLE_SECRETAIRE_DG, List.of(
                "CONVENTION_CREER", "CONVENTION_CONSULTER", "CONVENTION_TELECHARGER",
                "OFFRE_CONSULTER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        accorderSiVierge(ROLE_DIRECTEUR_PUBLICATION, List.of(
                "OFFRE_VOIR_EN_ATTENTE", "OFFRE_VALIDER", "OFFRE_SUSPENDRE",
                "OFFRE_RETIRER", "OFFRE_CONSULTER",
                "NOTIFICATION_RECEVOIR", "STATISTIQUES_CONSULTER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        accorderSiVierge(ROLE_AGENT_PUBLICATION, List.of(
                "OFFRE_CREER", "OFFRE_MODIFIER", "OFFRE_SOUMETTRE", "OFFRE_SUPPRIMER",
                "OFFRE_VOIR_EN_ATTENTE", "OFFRE_CONSULTER",
                "NOTIFICATION_RECEVOIR",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        accorderSiVierge(ROLE_RESPONSABLE_PRESELECTION, List.of(
                "OFFRE_CONSULTER",
                "CANDIDATURE_CONSULTER_DOSSIER", "CANDIDATURE_REJETER",
                "PRESELECTION_REPARTIR", "PRESELECTION_VALIDER",
                "SELECTION_CONSULTER",
                "MISE_EN_STAGE_FAIRE", "MISE_EN_STAGE_ANNULER", "MISE_EN_STAGE_CONSULTER",
                "NOTIFICATION_RECEVOIR", "STATISTIQUES_CONSULTER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        accorderSiVierge(ROLE_AGENT_PRESELECTION, List.of(
                "OFFRE_CONSULTER",
                "CANDIDATURE_CONSULTER_DOSSIER", "CANDIDATURE_REJETER",
                "PRESELECTION_FAIRE",
                "NOTIFICATION_RECEVOIR",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        // --- Entreprise ---
        accorderSiVierge(ROLE_ENTREPRISE, List.of(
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

        // --- DiplÃ´mÃ© ---
        accorderSiVierge(ROLE_DIPLOME, List.of(
                "CANDIDATURE_DEPOSER", "CANDIDATURE_SUIVRE", "CANDIDATURE_RETIRER",
                "OFFRE_CONSULTER",
                "MISE_EN_STAGE_CONSULTER",
                "CONTRAT_ACCEPTER", "CONTRAT_CONSULTER",
                "NOTIFICATION_RECEVOIR", "UTILISATEUR_CREER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));

        // --- Gestionnaire de compte ---
        accorderSiVierge(ROLE_GESTIONNAIRE_COMPTE, List.of(
                "OFFRE_CONSULTER",
                "CONNEXION", "DECONNEXION", "COMPTE_MODIFIER",
                "REFERENTIEL_CONSULTER"));
    }

    /**
     * RÃ©enregistre un rÃ´le sans Ã©craser son Ã©tat d'activation : un rÃ´le
     * dÃ©sactivÃ© via le module B doit le rester aprÃ¨s un redÃ©marrage.
     */
    private void sauvegarderRole(String idRole, String codeRole, String libelleRole) {
        boolean actif = roleRepository.trouverParId(idRole)
                .map(Role::isActif)
                .orElse(true);
        roleRepository.sauvegarder(new Role(idRole, codeRole, libelleRole, actif));
    }

    /**
     * RÃ©enregistre une permission sans Ã©craser son Ã©tat d'activation : une
     * permission dÃ©sactivÃ©e via le module C doit le rester aprÃ¨s un redÃ©marrage.
     */
    private void sauvegarderPermission(String codePermission, String description) {
        String id = idPermission(codePermission);
        boolean actif = permissionRepository.trouverParId(id)
                .map(Permission::isActif)
                .orElse(true);
        permissionRepository.sauvegarder(
                new Permission(id, codePermission, description, actif));
    }

    /** SÃ¨me les permissions par dÃ©faut d'un rÃ´le seulement Ã  sa premiÃ¨re initialisation. */
    private void accorderSiVierge(String idRole, List<String> codes) {
        if (rolePermissionRepository.trouverParRole(idRole).isEmpty()) {
            accorder(idRole, codes);
        }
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
                    "Administrateur", admin.getIdUtilisateur(),
                    adminEmail, "M", "+257 22 22 00 00",
                    "Boulevard de l'Uprona, Bujumbura");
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
                "Administrateur", idAdmin,
                adminEmail, "M", "+257 22 22 00 00",
                "Boulevard de l'Uprona, Bujumbura");
        return idAdmin;
    }

    private void creerAgentSiAbsent(String idAgent, String nom, String prenom,
                                    String fonction, String idUtilisateur,
                                    String email, String sexe, String telephone,
                                    String adresse) {
        if (!agentFoneaRepository.existeParId(idAgent)) {
            agentFoneaRepository.sauvegarder(
                    new AgentFonea(idAgent, nom, prenom, fonction, idUtilisateur,
                            email, sexe, telephone, adresse));
        }
    }

    // ==================== RÃ©fÃ©rentiel ====================

    private void initialiserReferentiel() {
        // Secteurs
        secteurRepository.sauvegarder(new Secteur("SEC_INFO", "Informatique"));
        secteurRepository.sauvegarder(new Secteur("SEC_FIN", "Finance"));
        secteurRepository.sauvegarder(new Secteur("SEC_SANTE", "SantÃ©"));
        secteurRepository.sauvegarder(new Secteur("SEC_EDU", "Ã‰ducation"));
        secteurRepository.sauvegarder(new Secteur("SEC_AGRI", "Agriculture"));

        // Domaines
        domaineRepository.sauvegarder(new Domaine("DOM_DEV", "DÃ©veloppement logiciel"));
        domaineRepository.sauvegarder(new Domaine("DOM_DATA", "Data et analyse"));
        domaineRepository.sauvegarder(new Domaine("DOM_RESEAU", "RÃ©seaux et sÃ©curitÃ©"));
        domaineRepository.sauvegarder(new Domaine("DOM_GESTION", "Gestion et comptabilitÃ©"));

        // MÃ©tiers et postes
        metierRepository.sauvegarder(new Metier("MET_DEV", "DÃ©veloppeur", "SEC_INFO"));
        metierRepository.sauvegarder(new Metier("MET_COMPTA", "Comptable", "SEC_FIN"));
        posteRepository.sauvegarder(new Poste("POS_DEV_JUNIOR", "DÃ©veloppeur junior", "MET_DEV"));
        posteRepository.sauvegarder(new Poste("POS_ASSISTANT_COMPTA",
                "Assistant comptable", "MET_COMPTA"));

        // CompÃ©tences, critÃ¨res, prÃ©requis, qualifications
        competenceRepository.sauvegarder(new Competence("COMP_JAVA", "Java"));
        competenceRepository.sauvegarder(new Competence("COMP_SQL", "SQL"));
        competenceRepository.sauvegarder(new Competence("COMP_COMM", "Communication"));

        critereRepository.sauvegarder(new Critere("CRIT_JUNIOR", 18, 30, "Licence"));
        critereRepository.sauvegarder(new Critere("CRIT_SENIOR", 25, 45, "Master"));

        prerequisRepository.sauvegarder(new PrerequisFormation(
                "PREQ_BAC", "BaccalaurÃ©at", null, "BaccalaurÃ©at"));
        prerequisRepository.sauvegarder(new PrerequisFormation(
                "PREQ_FR", "FranÃ§ais courant", null, "FranÃ§ais courant"));

        qualificationRepository.sauvegarder(
                new Qualification("QUAL_DEV", "DÃ©veloppeur junior", "MET_DEV"));
        qualificationRepository.sauvegarder(
                new Qualification("QUAL_COMPTA", "Comptable junior", "MET_COMPTA"));

        // Types de contrat
        typeContratRepository.sauvegarder(new TypeContrat("TC_CDI", "CDI"));
        typeContratRepository.sauvegarder(new TypeContrat("TC_CDD", "CDD"));
        typeContratRepository.sauvegarder(new TypeContrat("TC_STAGE", "Stage"));

        // Types de document : les identifiants CV, IDENTITE, DIPLOME, RECEPISSE
        // et PHOTO sont exigÃ©s par RG-23. LETTRE reste facultative.
        typeDocumentRepository.sauvegarder(new TypeDocument("CV", "Curriculum vitae"));
        typeDocumentRepository.sauvegarder(new TypeDocument("IDENTITE", "PiÃ¨ce d'identitÃ©"));
        typeDocumentRepository.sauvegarder(new TypeDocument("DIPLOME", "DiplÃ´me"));
        typeDocumentRepository.sauvegarder(new TypeDocument("RECEPISSE", "RÃ©cÃ©pissÃ©"));
        typeDocumentRepository.sauvegarder(new TypeDocument("PHOTO", "Photo"));
        typeDocumentRepository.sauvegarder(new TypeDocument("LETTRE", "Lettre de motivation"));

        // Motifs
        motifDecrochageRepository.sauvegarder(
                new MotifDecrochage("MD_ABANDON", "Abandon du stage", "VOLONTAIRE"));
        motifDecrochageRepository.sauvegarder(
                new MotifDecrochage("MD_MALADIE", "Raison mÃ©dicale", "INVOLONTAIRE"));
        motifDecrochageRepository.sauvegarder(
                new MotifDecrochage("MD_INCOMPATIBILITE", "IncompatibilitÃ©", "INVOLONTAIRE"));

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

    // ==================== DÃ©monstration ====================

    /**
     * CrÃ©e trois comptes de test et leurs profils, pour pouvoir dÃ©rouler le
     * flux complet sans Ã©crire de SQL. DÃ©sactivable avec
     * {@code ped.securite.demo=false}.
     */
    private void initialiserDemonstration(String idAdmin) {
        // L'agent de dÃ©monstration porte le rÃ´le d'agent de prÃ©sÃ©lection : il
        // alimente l'Ã©quipe de prÃ©sÃ©lection (RG-31) et permet de dÃ©rouler le
        // flux de rÃ©partition. Les autres rÃ´les FONEA sont couverts par l'admin.
        String idAgent = creerUtilisateurSiAbsent(
                "USR_AGENT", "agent@fonea.bi", "Agent@2026", ROLE_AGENT_PRESELECTION);
        creerAgentSiAbsent("AGT_DEMO", "Ndayishimiye", "Claude",
                "Agent de placement", idAgent,
                "agent@fonea.bi", "M", "+257 79 00 00 01",
                "Avenue de l'IndÃ©pendance, Bujumbura");

        String idEntreprise = creerUtilisateurSiAbsent(
                "USR_ENTREPRISE", "entreprise@demo.bi", "Entreprise@2026", ROLE_ENTREPRISE);
        if (!entrepriseRepository.existeParId("ENT_DEMO")) {
            entrepriseRepository.sauvegarder(new Entreprise(
                    "ENT_DEMO",
                    "Entreprise DÃ©mo SARL",
                    "Avenue de l'IndÃ©pendance, Bujumbura",
                    "NIU-DEMO-0001",
                    idEntreprise));
            entrepriseRepository.sauvegarder(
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

        JOURNAL.info("Comptes de dÃ©monstration prÃªts : agent@fonea.bi, "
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




