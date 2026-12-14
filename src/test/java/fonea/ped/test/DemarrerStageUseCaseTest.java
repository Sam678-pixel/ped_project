package fonea.ped.test;

import fonea.ped.usecase.miseEnStage.DemarrerStageUseCase;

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
import org.mockito.ArgumentCaptor;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.StatutStage;
import fonea.ped.entity.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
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
 * Tests du cas d'usage « demarrer un stage ».
 */
class DemarrerStageUseCaseTest {

    private final MiseEnStageRepository miseEnStageRepository =
            mock(MiseEnStageRepository.class);

    private final DemarrerStageUseCase useCase =
            new DemarrerStageUseCase(miseEnStageRepository);

    private static MiseEnStage stage(StatutStage statut, LocalDate dateDebut) {
        return new MiseEnStage("MES-1", dateDebut,
                LocalDate.of(2026, 12, 1), statut, "SEL-1", "ENT-1");
    }

    @Test
    @DisplayName("Un stage en cours sans date de debut est complete et persiste")
    void demarreUnStageEnCours() {
        MiseEnStage miseEnStage = stage(StatutStage.EN_COURS, null);
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(miseEnStage));

        DemarrerStageResponse reponse =
                useCase.executer(new DemarrerStageRequest("MES-1"));

        assertThat(reponse.getIdMiseStage()).isEqualTo("MES-1");
        assertThat(reponse.getStatutStage()).isEqualTo(StatutStage.EN_COURS);
        assertThat(reponse.getDateDebut()).isEqualTo(LocalDate.now());

        ArgumentCaptor<MiseEnStage> captor = ArgumentCaptor.forClass(MiseEnStage.class);
        verify(miseEnStageRepository).sauvegarder(captor.capture());
        assertThat(captor.getValue().getStatutStage()).isEqualTo(StatutStage.EN_COURS);
    }

    @Test
    @DisplayName("Demarrer un stage deja en cours conserve sa date planifiee")
    void demarrerEstIdempotent() {
        LocalDate debutPlanifie = LocalDate.of(2026, 9, 1);
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.EN_COURS, debutPlanifie)));

        DemarrerStageResponse reponse =
                useCase.executer(new DemarrerStageRequest("MES-1"));

        assertThat(reponse.getDateDebut()).isEqualTo(debutPlanifie);
        assertThat(reponse.getStatutStage()).isEqualTo(StatutStage.EN_COURS);
    }

    @Test
    @DisplayName("Un stage introuvable est signale")
    void refuseUnStageIntrouvable() {
        when(miseEnStageRepository.trouverParId("MES-404"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(new DemarrerStageRequest("MES-404")))
                .isInstanceOf(MiseEnStageIntrouvableException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un stage termine ne peut pas etre redemarre")
    void refuseUnStageTermine() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.TERMINEE, LocalDate.of(2026, 9, 1))));

        assertThatThrownBy(() -> useCase.executer(new DemarrerStageRequest("MES-1")))
                .isInstanceOf(IllegalStateException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }
}










