package fonea.ped.test;

import fonea.ped.usecase.preselection.RepartirPreselectionUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
import fonea.ped.entity.exceptions.OffreNonClotureeException;
import fonea.ped.entity.exceptions.RepartitionPreselectionInvalideException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.LotPreselection;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.entity.securite.AgentFonea;
import fonea.ped.entity.securite.Utilisateur;
import fonea.ped.usecase.offres.ServiceClotureOffres;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.LotPreselectionRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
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

class RepartirPreselectionUseCaseTest {

    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final PublicationRepository publicationRepository = mock(PublicationRepository.class);
    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);
    private final UtilisateurRepository utilisateurRepository = mock(UtilisateurRepository.class);
    private final AgentFoneaRepository agentFoneaRepository = mock(AgentFoneaRepository.class);
    private final LotPreselectionRepository lotPreselectionRepository = mock(LotPreselectionRepository.class);
    private final PreselectionRepository preselectionRepository = mock(PreselectionRepository.class);

    private RepartirPreselectionUseCase useCase;

    @BeforeEach
    void initialiser() {
        useCase = new RepartirPreselectionUseCase(
                offreRepository,
                new ServiceClotureOffres(offreRepository),
                new CandidaturesDeLOffre(publicationRepository, candidatureRepository),
                new EquipePreselection(utilisateurRepository, agentFoneaRepository),
                lotPreselectionRepository,
                preselectionRepository);
    }

    private void preparerContexte(StatutOffre statutOffre) {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre(statutOffre)));
        when(publicationRepository.trouverParOffre("OFF-1"))
                .thenReturn(List.of(new Publication("PUB-1", LocalDate.now(),
                        LocalDate.now(), "AG-1", "OFF-1")));
        when(candidatureRepository.trouverParPublication("PUB-1")).thenReturn(List.of(
                candidature("CAND-1"), candidature("CAND-2"), candidature("CAND-3")));
        when(preselectionRepository.trouverParOffre("OFF-1")).thenReturn(List.of());

        when(utilisateurRepository.trouverTous()).thenReturn(List.of(
                new Utilisateur("UT-1", "a1@fonea.bi", "pwd", null, "ROL_AGENT_PRESELECTION"),
                new Utilisateur("UT-2", "a2@fonea.bi", "pwd", null, "ROL_AGENT_PRESELECTION")));
        when(agentFoneaRepository.trouverTous()).thenReturn(List.of(
                new AgentFonea("AG-1", "Nom", "Prenom", "Agent", "UT-1"),
                new AgentFonea("AG-2", "Nom", "Prenom", "Agent", "UT-2")));

        when(lotPreselectionRepository.prochainId())
                .thenReturn("LOT-1", "LOT-2");
        when(lotPreselectionRepository.sauvegarder(any(LotPreselection.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private static OffresStages offre(StatutOffre statut) {
        return new OffresStages("OFF-1", "Stage", "Description", "Bujumbura", 3,
                statut, 1, "POSTE", "DOMAINE", "CONV", LocalDate.now().plusMonths(1), 1,
                "AG-1", null, null, null, null, null, null, false);
    }

    private static Candidature candidature(String id) {
        return new Candidature(id, LocalDate.now(), StatutCandidature.EN_ATTENTE,
                "DIP-1", "PUB-1", List.of());
    }

    @Test
    @DisplayName("La repartition ajustee enregistre un lot par agent (RG-31)")
    void enregistreLesLots() {
        preparerContexte(StatutOffre.CLOTUREE);

        RepartirPreselectionResponse resultat = useCase.executer(
                new RepartirPreselectionRequest("OFF-1", List.of(
                        new AffectationPreselection("AG-1", List.of("CAND-1", "CAND-2")),
                        new AffectationPreselection("AG-2", List.of("CAND-3")))));

        assertThat(resultat.getLots()).hasSize(2);
        assertThat(resultat.getLots().get(0).getIdAgent()).isEqualTo("AG-1");
        assertThat(resultat.getLots().get(0).getQuota()).isEqualTo(2);
        assertThat(resultat.getLots().get(1).getIdAgent()).isEqualTo("AG-2");
        assertThat(resultat.getLots().get(1).getQuota()).isEqualTo(1);
        verify(lotPreselectionRepository).supprimerParOffre("OFF-1");
    }

    @Test
    @DisplayName("Une offre non cloturee ne peut pas etre repartie (RG-30)")
    void refuseOffreNonCloturee() {
        preparerContexte(StatutOffre.PUBLIEE);

        assertThatThrownBy(() -> useCase.executer(
                new RepartirPreselectionRequest("OFF-1", List.of(
                        new AffectationPreselection("AG-1", List.of("CAND-1"))))))
                .isInstanceOf(OffreNonClotureeException.class);

        verify(lotPreselectionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("La repartition doit couvrir toutes les candidatures en attente")
    void refuseCandidatureOubliee() {
        preparerContexte(StatutOffre.CLOTUREE);

        assertThatThrownBy(() -> useCase.executer(
                new RepartirPreselectionRequest("OFF-1", List.of(
                        new AffectationPreselection("AG-1", List.of("CAND-1"))))))
                .isInstanceOf(RepartitionPreselectionInvalideException.class);
    }

    @Test
    @DisplayName("Une candidature ne peut etre affectee deux fois")
    void refuseDoublonCandidature() {
        preparerContexte(StatutOffre.CLOTUREE);

        assertThatThrownBy(() -> useCase.executer(
                new RepartirPreselectionRequest("OFF-1", List.of(
                        new AffectationPreselection("AG-1", List.of("CAND-1", "CAND-2")),
                        new AffectationPreselection("AG-2", List.of("CAND-2", "CAND-3"))))))
                .isInstanceOf(RepartitionPreselectionInvalideException.class);
    }

    @Test
    @DisplayName("Un agent hors equipe est refuse")
    void refuseAgentHorsEquipe() {
        preparerContexte(StatutOffre.CLOTUREE);

        assertThatThrownBy(() -> useCase.executer(
                new RepartirPreselectionRequest("OFF-1", List.of(
                        new AffectationPreselection("AG-X", List.of(
                                "CAND-1", "CAND-2", "CAND-3"))))))
                .isInstanceOf(RepartitionPreselectionInvalideException.class);
    }

    @Test
    @DisplayName("La repartition est figee des que la preselection a commence")
    void refuseRepartitionApresPreselection() {
        preparerContexte(StatutOffre.CLOTUREE);
        when(preselectionRepository.trouverParOffre("OFF-1")).thenReturn(List.of(
                new Preselection("PRE-1", LocalDate.now(),
                        StatutCandidature.PRESELECTIONNEE, "AG-1", "CAND-1")));

        assertThatThrownBy(() -> useCase.executer(
                new RepartirPreselectionRequest("OFF-1", List.of(
                        new AffectationPreselection("AG-1", List.of(
                                "CAND-1", "CAND-2", "CAND-3"))))))
                .isInstanceOf(RepartitionPreselectionInvalideException.class);
    }
}









