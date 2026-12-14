package fonea.ped.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import fonea.ped.infrastructure.persistence.repositories.JdbcProgrammeRepository;
import fonea.ped.interfaceAdapter.gateways.ConventionGateways;
import fonea.ped.interfaceAdapter.gateways.DiplomeGateway;
import fonea.ped.interfaceAdapter.gateways.EntrepriseGateway;
import fonea.ped.interfaceAdapter.gateways.InsertionGateways;
import fonea.ped.interfaceAdapter.gateways.LiaisonGateways;
import fonea.ped.interfaceAdapter.gateways.MiseEnStageGateways;
import fonea.ped.interfaceAdapter.gateways.OffreGateways;
import fonea.ped.interfaceAdapter.gateways.RecrutementGateways;
import fonea.ped.interfaceAdapter.gateways.ReferentielGateways;
import fonea.ped.interfaceAdapter.gateways.SecuriteGateways;

import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.convention.MotifResiliationRepository;
import fonea.ped.usecase.parametres.ProgrammeRepository;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.entreprise.EntrepriseRepository;
import fonea.ped.usecase.contrat.ContratRepository;
import fonea.ped.usecase.insertion.InsertionRepository;
import fonea.ped.usecase.parametres.TypeContratRepository;
import fonea.ped.usecase.miseEnStage.DecrochageMotifRepository;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.miseEnStage.MotifDecrochageRepository;
import fonea.ped.usecase.parametres.CompetencePosteRepository;
import fonea.ped.usecase.parametres.CompetenceRepository;
import fonea.ped.usecase.parametres.CritereCompetenceRepository;
import fonea.ped.usecase.parametres.CriterePrerequisRepository;
import fonea.ped.usecase.parametres.CritereRepository;
import fonea.ped.usecase.parametres.CritereTechniqueLinguistiqueRepository;
import fonea.ped.usecase.parametres.DomaineRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.parametres.MetierRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.parametres.PosteRepository;
import fonea.ped.usecase.parametres.PrerequisRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.parametres.QualificationCompetenceRepository;
import fonea.ped.usecase.parametres.QualificationRepository;
import fonea.ped.usecase.parametres.SecteurRepository;
import fonea.ped.usecase.parametres.TechniqueLinguistiqueRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.parametres.TypeDocumentRepository;
import fonea.ped.usecase.utilisateur.AgentFoneaRepository;
import fonea.ped.usecase.notification.NotificationRepository;
import fonea.ped.usecase.utilisateur.permission.PermissionRepository;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;
import fonea.ped.usecase.parametres.RoleRepository;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;

/**
 * CÃ¢blage des adaptateurs secondaires : chaque port est reliÃ© Ã  son gateway,
 * lui-mÃªme dÃ©lÃ©guant au repository JDBC.
 *
 * <p>Avant cette classe, aucun gateway n'Ã©tait un bean Spring : l'application
 * dÃ©marrait mais aucun use case n'Ã©tait instanciable.</p>
 */
@Configuration(proxyBeanMethods = false)
public class GatewayConfiguration {

    // ==================== RÃ©fÃ©rentiel ====================

    @Bean
    public SecteurRepository secteurRepository() {
        return new ReferentielGateways.SecteurGateway();
    }

    @Bean
    public DomaineRepository domaineRepository() {
        return new ReferentielGateways.DomaineGateway();
    }

    @Bean
    public MetierRepository metierRepository() {
        return new ReferentielGateways.MetierGateway();
    }

    @Bean
    public PosteRepository posteRepository() {
        return new ReferentielGateways.PosteGateway();
    }

    @Bean
    public CompetenceRepository competenceRepository() {
        return new ReferentielGateways.CompetenceGateway();
    }

    @Bean
    public CritereRepository critereRepository() {
        return new ReferentielGateways.CritereGateway();
    }

    @Bean
    public PrerequisRepository prerequisRepository() {
        return new ReferentielGateways.PrerequisGateway();
    }

    @Bean
    public QualificationRepository qualificationRepository() {
        return new ReferentielGateways.QualificationGateway();
    }

    @Bean
    public TechniqueLinguistiqueRepository techniqueLinguistiqueRepository() {
        return new ReferentielGateways.TechniqueLinguistiqueGateway();
    }

    @Bean
    public TypeContratRepository typeContratRepository() {
        return new ReferentielGateways.TypeContratGateway();
    }

    @Bean
    public TypeDocumentRepository typeDocumentRepository() {
        return new ReferentielGateways.TypeDocumentGateway();
    }

    @Bean
    public MotifDecrochageRepository motifDecrochageRepository() {
        return new ReferentielGateways.MotifDecrochageGateway();
    }

    @Bean
    public MotifResiliationRepository motifResiliationRepository() {
        return new ReferentielGateways.MotifResiliationGateway();
    }

    @Bean
    public ProgrammeRepository programmeRepository() {
        return new JdbcProgrammeRepository();
    }

    // ==================== Offres ====================

    @Bean
    public OffreRepository offreRepository() {
        return new OffreGateways.OffreGateway();
    }

    @Bean
    public PublicationRepository publicationRepository() {
        return new OffreGateways.PublicationGateway();
    }

    @Bean
    public CompetencePosteRepository competencePosteRepository() {
        return new LiaisonGateways.CompetencePosteGateway();
    }

    @Bean
    public QualificationCompetenceRepository qualificationCompetenceRepository() {
        return new LiaisonGateways.QualificationCompetenceGateway();
    }

    @Bean
    public CritereCompetenceRepository critereCompetenceRepository() {
        return new LiaisonGateways.CritereCompetenceGateway();
    }

    @Bean
    public CriterePrerequisRepository criterePrerequisRepository() {
        return new LiaisonGateways.CriterePrerequisGateway();
    }

    @Bean
    public CritereTechniqueLinguistiqueRepository critereTechniqueLinguistiqueRepository() {
        return new LiaisonGateways.CritereTechniqueLinguistiqueGateway();
    }

    // ==================== Recrutement ====================

    @Bean
    public CandidatureRepository candidatureRepository() {
        return new RecrutementGateways.CandidatureGateway();
    }

    @Bean
    public PreselectionRepository preselectionRepository() {
        return new RecrutementGateways.PreselectionGateway();
    }

    @Bean
    public SelectionRepository selectionRepository() {
        return new RecrutementGateways.SelectionGateway();
    }

    @Bean
    public EntretienRepository entretienRepository() {
        return new RecrutementGateways.EntretienGateway();
    }

    // ==================== Mise en stage ====================

    @Bean
    public MiseEnStageRepository miseEnStageRepository() {
        return new MiseEnStageGateways.MiseEnStageGateway();
    }

    @Bean
    public DecrochageMotifRepository decrochageMotifRepository() {
        return new LiaisonGateways.DecrochageMotifGateway();
    }

    // ==================== Insertion ====================

    @Bean
    public InsertionRepository insertionRepository() {
        return new InsertionGateways.InsertionGateway();
    }

    @Bean
    public ContratRepository contratRepository() {
        return new InsertionGateways.ContratGateway();
    }

    // ==================== Convention ====================

    @Bean
    public ConventionRepository conventionRepository() {
        return new ConventionGateways.ConventionGateway();
    }

    // ==================== DiplÃ´me / Entreprise ====================

    @Bean
    public DiplomeRepository diplomeRepository() {
        return new DiplomeGateway();
    }

    @Bean
    public EntrepriseRepository entrepriseRepository() {
        return new EntrepriseGateway();
    }

    // ==================== SÃ©curitÃ© ====================

    @Bean
    public UtilisateurRepository utilisateurRepository() {
        return new SecuriteGateways.UtilisateurGateway();
    }

    @Bean
    public RoleRepository roleRepository() {
        return new SecuriteGateways.RoleGateway();
    }

    @Bean
    public PermissionRepository permissionRepository() {
        return new SecuriteGateways.PermissionGateway();
    }

    @Bean
    public RolePermissionRepository rolePermissionRepository() {
        return new LiaisonGateways.RolePermissionGateway();
    }

    @Bean
    public AgentFoneaRepository agentFoneaRepository() {
        return new SecuriteGateways.AgentFoneaGateway();
    }

    @Bean
    public NotificationRepository notificationRepository() {
        return new SecuriteGateways.NotificationGateway();
    }
}









