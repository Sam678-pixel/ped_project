package fonea.ped.test;

import fonea.ped.usecase.contrat.RefuserContratUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.StatutStage;
import fonea.ped.entity.exceptions.ContratDejaTraiteException;
import fonea.ped.entity.exceptions.ContratIntrouvableException;
import fonea.ped.entity.exceptions.InsertionIntrouvableException;
import fonea.ped.entity.insertion.Contrat;
import fonea.ped.entity.insertion.Insertion;
import fonea.ped.entity.insertion.StatutContrat;
import fonea.ped.usecase.contrat.ContratRepository;
import fonea.ped.usecase.insertion.InsertionRepository;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;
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

/**
 * Tests du refus du contrat par le diplome (RG-52).
 */
class RefuserContratUseCaseTest {

    private final ContratRepository contratRepository = mock(ContratRepository.class);
    private final InsertionRepository insertionRepository = mock(InsertionRepository.class);
    private final MiseEnStageRepository miseEnStageRepository =
            mock(MiseEnStageRepository.class);
    private final NotificationsRecrutement notifications =
            mock(NotificationsRecrutement.class);

    private final RefuserContratUseCase useCase = new RefuserContratUseCase(
            contratRepository, insertionRepository, miseEnStageRepository, notifications);

    private static Contrat contrat(StatutContrat statut) {
        return new Contrat("CTR-1", LocalDate.of(2027, 2, 1), LocalDate.of(2028, 2, 1),
                300000.0, "TYP-1", "INS-1", statut);
    }

    private void preparerChaine() {
        when(contratRepository.trouverParId("CTR-1"))
                .thenReturn(Optional.of(contrat(StatutContrat.EN_ATTENTE)));
        when(insertionRepository.trouverParId("INS-1"))
                .thenReturn(Optional.of(new Insertion("INS-1",
                        LocalDate.of(2027, 1, 15), "POS-1", "MES-1")));
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(new MiseEnStage("MES-1",
                        LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1),
                        StatutStage.TERMINEE, "SEL-1", "ENT-1",
                        null, null, null, false)));
    }

    @Test
    @DisplayName("Le diplome refuse : contrat clos, motif conserve et stage sans insertion")
    void refuseContrat() {
        preparerChaine();

        RefuserContratResponse reponse = useCase.executer(
                new RefuserContratRequest("CTR-1", "  Poste trop eloigne  "));

        assertThat(reponse.getStatutContrat()).isEqualTo(StatutContrat.REFUSE);
        assertThat(reponse.getDateReponse()).isEqualTo(LocalDate.now());
        assertThat(reponse.getMotif()).isEqualTo("Poste trop eloigne");

        ArgumentCaptor<Contrat> contratCaptor = ArgumentCaptor.forClass(Contrat.class);
        verify(contratRepository).sauvegarder(contratCaptor.capture());
        assertThat(contratCaptor.getValue().getStatut())
                .isEqualTo(StatutContrat.REFUSE);
        assertThat(contratCaptor.getValue().getMotifRefus())
                .isEqualTo("Poste trop eloigne");

        ArgumentCaptor<MiseEnStage> stageCaptor =
                ArgumentCaptor.forClass(MiseEnStage.class);
        verify(miseEnStageRepository).sauvegarder(stageCaptor.capture());
        assertThat(stageCaptor.getValue().isSansInsertion()).isTrue();

        verify(notifications).notifierCandidatDeSelection(
                eq("SEL-1"), eq(NotificationsRecrutement.CONTRAT_REFUSE), anyString());
    }

    @Test
    @DisplayName("Le refus sans motif laisse le motif vide")
    void refuseSansMotif() {
        preparerChaine();

        RefuserContratResponse reponse = useCase.executer(
                new RefuserContratRequest("CTR-1", null));

        assertThat(reponse.getStatutContrat()).isEqualTo(StatutContrat.REFUSE);
        assertThat(reponse.getMotif()).isNull();
    }

    @Test
    @DisplayName("Un contrat introuvable est signale")
    void refuseContratIntrouvable() {
        when(contratRepository.trouverParId("CTR-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(
                new RefuserContratRequest("CTR-404", null)))
                .isInstanceOf(ContratIntrouvableException.class);

        verify(contratRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un contrat deja refuse ne peut pas recevoir une seconde reponse")
    void refuseContratDejaTraite() {
        when(contratRepository.trouverParId("CTR-1"))
                .thenReturn(Optional.of(contrat(StatutContrat.REFUSE)));

        assertThatThrownBy(() -> useCase.executer(
                new RefuserContratRequest("CTR-1", "Motif")))
                .isInstanceOf(ContratDejaTraiteException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une insertion introuvable est signalee")
    void refuseInsertionIntrouvable() {
        when(contratRepository.trouverParId("CTR-1"))
                .thenReturn(Optional.of(contrat(StatutContrat.EN_ATTENTE)));
        when(insertionRepository.trouverParId("INS-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(
                new RefuserContratRequest("CTR-1", null)))
                .isInstanceOf(InsertionIntrouvableException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }
}










