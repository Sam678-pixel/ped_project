package fonea.ped.test;

import fonea.ped.usecase.miseEnStage.TerminerStageUseCase;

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
 * Tests du cas d'usage « terminer un stage ».
 */
class TerminerStageUseCaseTest {

    private final MiseEnStageRepository miseEnStageRepository =
            mock(MiseEnStageRepository.class);

    private final TerminerStageUseCase useCase =
            new TerminerStageUseCase(miseEnStageRepository);

    private static MiseEnStage stage(StatutStage statut) {
        return new MiseEnStage("MES-1", LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 12, 1), statut, "SEL-1", "ENT-1");
    }

    @Test
    @DisplayName("Un stage en cours passe en termine et est persiste")
    void termineUnStageEnCours() {
        MiseEnStage miseEnStage = stage(StatutStage.EN_COURS);
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(miseEnStage));

        TerminerStageResponse reponse =
                useCase.executer(new TerminerStageRequest("MES-1"));

        assertThat(reponse.getStatutStage()).isEqualTo(StatutStage.TERMINEE);
        assertThat(reponse.getDateFin()).isEqualTo(LocalDate.now());

        ArgumentCaptor<MiseEnStage> captor = ArgumentCaptor.forClass(MiseEnStage.class);
        verify(miseEnStageRepository).sauvegarder(captor.capture());
        assertThat(captor.getValue().getStatutStage()).isEqualTo(StatutStage.TERMINEE);
        // Un stage termine est enregistre par defaut comme sans insertion (RG-52).
        assertThat(captor.getValue().isSansInsertion()).isTrue();
    }

    @Test
    @DisplayName("Un stage renouvele reste en cours et peut etre termine")
    void termineUnStageRenouvele() {
        MiseEnStage renouvele = new MiseEnStage("MES-1", LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 4, 1), StatutStage.EN_COURS, "SEL-1", "ENT-1");
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(renouvele));

        TerminerStageResponse reponse =
                useCase.executer(new TerminerStageRequest("MES-1"));

        assertThat(reponse.getStatutStage()).isEqualTo(StatutStage.TERMINEE);
        verify(miseEnStageRepository).sauvegarder(any());
    }

    @Test
    @DisplayName("Un stage annule ne peut pas etre termine")
    void refuseUnStageAnnule() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.ANNULEE)));

        assertThatThrownBy(() -> useCase.executer(new TerminerStageRequest("MES-1")))
                .isInstanceOf(IllegalStateException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un stage introuvable est signale")
    void refuseUnStageIntrouvable() {
        when(miseEnStageRepository.trouverParId("MES-404"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(new TerminerStageRequest("MES-404")))
                .isInstanceOf(MiseEnStageIntrouvableException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }
}










