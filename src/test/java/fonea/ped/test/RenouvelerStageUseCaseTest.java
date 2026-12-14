package fonea.ped.test;

import fonea.ped.usecase.miseEnStage.RenouvelerStageUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.Renouvellement;
import fonea.ped.entity.MiseEnStage.StatutStage;
import fonea.ped.entity.exceptions.DatesRenouvellementInvalidesException;
import fonea.ped.entity.exceptions.RenouvellementDejaExistantException;
import fonea.ped.entity.exceptions.RenouvellementImpossibleException;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.RenouvellementRepository;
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
 * Tests du renouvellement unique d'une mise en stage (RG-46, RG-49).
 */
class RenouvelerStageUseCaseTest {

    private static final LocalDate DEBUT_INITIAL = LocalDate.of(2026, 9, 1);
    private static final LocalDate FIN_INITIALE = LocalDate.of(2026, 12, 1);

    private final MiseEnStageRepository miseEnStageRepository = mock(MiseEnStageRepository.class);
    private final RenouvellementRepository renouvellementRepository = mock(RenouvellementRepository.class);

    private final RenouvelerStageUseCase useCase =
            new RenouvelerStageUseCase(miseEnStageRepository, renouvellementRepository);

    private static MiseEnStage stage(StatutStage statut) {
        return new MiseEnStage("MES-1", DEBUT_INITIAL, FIN_INITIALE,
                statut, "SEL-1", "ENT-1");
    }

    private void preparer(StatutStage statut) {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(statut)));
        when(renouvellementRepository.existeParMiseEnStage("MES-1")).thenReturn(false);
        when(renouvellementRepository.prochainId()).thenReturn("REN-1");
    }

    @Test
    @DisplayName("Un stage terminé est renouvelé une fois pour trois mois")
    void renouvelleUneFois() {
        preparer(StatutStage.TERMINEE);

        RenouvelerStageResponse reponse = useCase.executer(new RenouvelerStageRequest(
                "MES-1", FIN_INITIALE.plusDays(1), LocalDate.of(2027, 3, 1)));

        assertThat(reponse.getIdRenouvellement()).isEqualTo("REN-1");
        assertThat(reponse.getStatutMiseStage()).isEqualTo(StatutStage.EN_COURS);
        verify(renouvellementRepository).sauvegarder(any(Renouvellement.class));
        verify(miseEnStageRepository).sauvegarder(any(MiseEnStage.class));
    }

    @Test
    @DisplayName("Un deuxième renouvellement est refusé")
    void refuseUnDeuxiemeRenouvellement() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.TERMINEE)));
        when(renouvellementRepository.existeParMiseEnStage("MES-1")).thenReturn(true);

        assertThatThrownBy(() -> useCase.executer(new RenouvelerStageRequest(
                "MES-1", FIN_INITIALE.plusDays(1), LocalDate.of(2027, 3, 1))))
                .isInstanceOf(RenouvellementDejaExistantException.class);

        verify(renouvellementRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une période de renouvellement de plus de trois mois est refusée")
    void refuseUnePeriodeTropLongue() {
        preparer(StatutStage.TERMINEE);

        assertThatThrownBy(() -> useCase.executer(new RenouvelerStageRequest(
                "MES-1", FIN_INITIALE.plusDays(1), LocalDate.of(2027, 3, 3))))
                .isInstanceOf(DatesRenouvellementInvalidesException.class);

        verify(renouvellementRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une durée totale de plus de six mois est refusée")
    void refuseUneDureeTotaleTropLongue() {
        preparer(StatutStage.TERMINEE);

        assertThatThrownBy(() -> useCase.executer(new RenouvelerStageRequest(
                "MES-1", FIN_INITIALE.plusDays(1), LocalDate.of(2027, 3, 2))))
                .isInstanceOf(DatesRenouvellementInvalidesException.class);

        verify(renouvellementRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un renouvellement qui ne prend pas la suite de la période est refusé")
    void refuseUneRuptureDeContinuite() {
        preparer(StatutStage.TERMINEE);

        assertThatThrownBy(() -> useCase.executer(new RenouvelerStageRequest(
                "MES-1", FIN_INITIALE.plusDays(15), LocalDate.of(2027, 3, 1))))
                .isInstanceOf(DatesRenouvellementInvalidesException.class);

        verify(renouvellementRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un stage annulé ou en décrochage ne peut pas être renouvelé")
    void refuseUnStageNonRenouvelable() {
        preparer(StatutStage.DECROCHAGE);

        assertThatThrownBy(() -> useCase.executer(new RenouvelerStageRequest(
                "MES-1", FIN_INITIALE.plusDays(1), LocalDate.of(2027, 3, 1))))
                .isInstanceOf(RenouvellementImpossibleException.class);

        verify(renouvellementRepository, never()).sauvegarder(any());
    }
}










