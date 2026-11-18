package fonea.ped.useCase.useCaseMiseEnStage.UseCase.annulerMiseEnStage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.domain.MiseEnStage.MiseEnStage;
import fonea.ped.domain.MiseEnStage.StatutStage;
import fonea.ped.domain.exceptions.MiseEnStageDejaAnnuleeException;
import fonea.ped.domain.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.domain.exceptions.MiseEnStageNonAnnulableException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.Preselection;
import fonea.ped.domain.recrutement.Selection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.useCaseMiseEnStage.ports.MiseEnStageRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.SelectionRepository;
import fonea.ped.useCase.useCaseRecrutement.service.NotificationsRecrutement;

/**
 * Tests de l'annulation d'une mise en stage par un responsable FONEA (RG-28).
 */
class AnnulerMiseEnStageUseCaseTest {

    private final MiseEnStageRepository miseEnStageRepository = mock(MiseEnStageRepository.class);
    private final SelectionRepository selectionRepository = mock(SelectionRepository.class);
    private final PreselectionRepository preselectionRepository = mock(PreselectionRepository.class);
    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);
    private final NotificationsRecrutement notifications = mock(NotificationsRecrutement.class);

    private final AnnulerMiseEnStageUseCase useCase = new AnnulerMiseEnStageUseCase(
            miseEnStageRepository, selectionRepository, preselectionRepository,
            candidatureRepository, notifications);

    private static MiseEnStage stage(StatutStage statut) {
        return new MiseEnStage("MES-1", LocalDate.now(), LocalDate.now().plusMonths(3),
                statut, "SEL-1", "ENT-1");
    }

    private void preparerChaine() {
        when(selectionRepository.trouverParId("SEL-1")).thenReturn(Optional.of(
                new Selection("SEL-1", LocalDate.now(),
                        StatutCandidature.SELECTIONNEE, "PRE-1")));
        when(preselectionRepository.trouverParId("PRE-1")).thenReturn(Optional.of(
                new Preselection("PRE-1", LocalDate.now(),
                        StatutCandidature.SELECTIONNEE, "AG-1", "CND-1")));
        when(candidatureRepository.trouverParId("CND-1")).thenReturn(Optional.of(
                new Candidature("CND-1", LocalDate.now(),
                        StatutCandidature.VALIDEE, "DIP-1", "PUB-1", List.of())));
    }

    @Test
    @DisplayName("Un responsable FONEA annule une mise en stage et la candidature")
    void annuleUneMiseEnStage() {
        MiseEnStage stage = stage(StatutStage.EN_COURS);
        when(miseEnStageRepository.trouverParId("MES-1")).thenReturn(Optional.of(stage));
        preparerChaine();

        MiseEnStage resultat = useCase.executer(
                new AnnulerMiseEnStageRequest("MES-1", "RESP-1", "Erreur de dossier"));

        assertThat(resultat.getStatutStage()).isEqualTo(StatutStage.ANNULEE);
        assertThat(resultat.getIdAuteurAnnulation()).isEqualTo("RESP-1");
        assertThat(resultat.getMotifAnnulation()).isEqualTo("Erreur de dossier");
        verify(miseEnStageRepository).sauvegarder(stage);
        verify(candidatureRepository).sauvegarder(any());
        verify(notifications).notifierCandidatDeSelection(
                anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Une mise en stage introuvable est signalée")
    void refuseUneMiseEnStageIntrouvable() {
        when(miseEnStageRepository.trouverParId("MES-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(
                new AnnulerMiseEnStageRequest("MES-404", "RESP-1", "Motif")))
                .isInstanceOf(MiseEnStageIntrouvableException.class);
    }

    @Test
    @DisplayName("Une mise en stage déjà annulée ne peut pas l'être deux fois")
    void refuseUneMiseEnStageDejaAnnulee() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.ANNULEE)));

        assertThatThrownBy(() -> useCase.executer(
                new AnnulerMiseEnStageRequest("MES-1", "RESP-1", "Motif")))
                .isInstanceOf(MiseEnStageDejaAnnuleeException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une mise en stage close par un décrochage n'est pas annulable")
    void refuseUneMiseEnStageEnDecrochage() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.DECROCHAGE)));

        assertThatThrownBy(() -> useCase.executer(
                new AnnulerMiseEnStageRequest("MES-1", "RESP-1", "Motif")))
                .isInstanceOf(MiseEnStageNonAnnulableException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }
}
