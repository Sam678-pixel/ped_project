package fonea.ped.test;

import fonea.ped.usecase.preselection.ProposerRepartitionPreselectionUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.Publication;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.AucunAgentPreselectionException;
import fonea.ped.entity.exceptions.OffreNonClotureeException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.entity.securite.AgentFonea;
import fonea.ped.entity.securite.Utilisateur;
import fonea.ped.usecase.offres.ServiceClotureOffres;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.preselection.AssistantPreselection;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.candidature.CandidaturesDeLOffre;
import fonea.ped.usecase.preselection.EquipePreselection;
import fonea.ped.usecase.utilisateur.AgentFoneaRepository;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.contrat.ContratRepository;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.entreprise.EntrepriseRepository;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.insertion.InsertionRepository;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationRepository;
import fonea.ped.usecase.notification.NotificationsUtilisateur;
import fonea.ped.usecase.notification.NotificationsRecrutement;
import fonea.ped.usecase.notification.DiffusionNotifications;
import fonea.ped.usecase.utilisateur.permission.PermissionRepository;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;
import fonea.ped.usecase.utilisateur.AgentFoneaRepository;
import fonea.ped.usecase.parametres.CompetenceRepository;
import fonea.ped.usecase.parametres.SecteurRepository;
import fonea.ped.usecase.parametres.CritereRepository;
import fonea.ped.usecase.parametres.DomaineRepository;
import fonea.ped.usecase.*;

class ProposerRepartitionPreselectionUseCaseTest {

    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final PublicationRepository publicationRepository = mock(PublicationRepository.class);
    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);
    private final UtilisateurRepository utilisateurRepository = mock(UtilisateurRepository.class);
    private final AgentFoneaRepository agentFoneaRepository = mock(AgentFoneaRepository.class);
    private final AssistantPreselection assistantPreselection = mock(AssistantPreselection.class);

    private ProposerRepartitionPreselectionUseCase useCase;

    @BeforeEach
    void initialiser() {
        useCase = new ProposerRepartitionPreselectionUseCase(
                offreRepository,
                new ServiceClotureOffres(offreRepository),
                new CandidaturesDeLOffre(publicationRepository, candidatureRepository),
                new EquipePreselection(utilisateurRepository, agentFoneaRepository),
                assistantPreselection);
    }

    private static OffresStages offre(StatutOffre statut) {
        return new OffresStages("OFF-1", "Stage", "Description", "Bujumbura", 3,
                statut, 1, "POSTE", "DOMAINE", "CONV", LocalDate.now().plusMonths(1), 1,
                "AG-1", null, null, null, null, null, null, false);
    }

    private static Candidature candidature(String id, StatutCandidature statut) {
        return new Candidature(id, LocalDate.now(), statut, "DIP-1", "PUB-1", List.of());
    }

    private void preparerDeuxAgents() {
        when(utilisateurRepository.trouverTous()).thenReturn(List.of(
                new Utilisateur("UT-1", "a1@fonea.bi", "pwd", null, "ROL_AGENT_PRESELECTION"),
                new Utilisateur("UT-2", "a2@fonea.bi", "pwd", null, "ROL_AGENT_PRESELECTION")));
        when(agentFoneaRepository.trouverTous()).thenReturn(List.of(
                new AgentFonea("AG-1", "Nom", "Prenom", "Agent", "UT-1"),
                new AgentFonea("AG-2", "Nom", "Prenom", "Agent", "UT-2")));
    }

    @Test
    @DisplayName("La proposition repartit equitablement les candidatures (RG-32)")
    void repartitionEquitable() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre(StatutOffre.CLOTUREE)));
        when(publicationRepository.trouverParOffre("OFF-1"))
                .thenReturn(List.of(new Publication("PUB-1", LocalDate.now(),
                        LocalDate.now(), "AG-1", "OFF-1")));
        when(candidatureRepository.trouverParPublication("PUB-1")).thenReturn(List.of(
                candidature("CAND-1", StatutCandidature.EN_ATTENTE),
                candidature("CAND-2", StatutCandidature.EN_ATTENTE),
                candidature("CAND-3", StatutCandidature.EN_ATTENTE),
                candidature("CAND-4", StatutCandidature.EN_ATTENTE),
                candidature("CAND-5", StatutCandidature.EN_ATTENTE)));
        preparerDeuxAgents();
        when(assistantPreselection.suggererRepartition("OFF-1",
                List.of("CAND-1", "CAND-2", "CAND-3", "CAND-4", "CAND-5")))
                .thenReturn(Optional.of("Suggestion facultative"));

        PropositionRepartitionResponse resultat = useCase.executer("OFF-1");

        assertThat(resultat.getAffectations()).hasSize(2);
        assertThat(resultat.getAffectations().get(0).getIdAgent()).isEqualTo("AG-1");
        assertThat(resultat.getAffectations().get(0).getIdCandidatures())
                .containsExactly("CAND-1", "CAND-2", "CAND-3");
        assertThat(resultat.getAffectations().get(1).getIdAgent()).isEqualTo("AG-2");
        assertThat(resultat.getAffectations().get(1).getIdCandidatures())
                .containsExactly("CAND-4", "CAND-5");
        assertThat(resultat.getSuggestionAssistant()).isEqualTo("Suggestion facultative");
    }

    @Test
    @DisplayName("La repartition est refusee avant la cloture de l'offre (RG-30)")
    void refuseOffreNonCloturee() {
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.PUBLIEE)));

        assertThatThrownBy(() -> useCase.executer("OFF-1"))
                .isInstanceOf(OffreNonClotureeException.class);
    }

    @Test
    @DisplayName("Sans agent de preselection, aucune repartition n'est possible")
    void refuseSansAgent() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre(StatutOffre.CLOTUREE)));
        when(publicationRepository.trouverParOffre("OFF-1")).thenReturn(List.of());
        when(utilisateurRepository.trouverTous()).thenReturn(List.of());
        when(agentFoneaRepository.trouverTous()).thenReturn(List.of());

        assertThatThrownBy(() -> useCase.executer("OFF-1"))
                .isInstanceOf(AucunAgentPreselectionException.class);
    }
}









