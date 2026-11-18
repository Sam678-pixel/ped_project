package fonea.ped.useCase.useCaseRecrutement.useCase.annulerSelection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.domain.exceptions.SelectionDejaAnnuleeException;
import fonea.ped.domain.exceptions.SelectionNonAnnulableException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.Entretien;
import fonea.ped.domain.recrutement.Preselection;
import fonea.ped.domain.recrutement.Selection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.domain.recrutement.StatutEntretien;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.EntretienRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.SelectionRepository;
import fonea.ped.useCase.useCaseRecrutement.service.NotificationsRecrutement;

class AnnulerSelectionUseCaseTest {

    private final SelectionRepository selectionRepository =
            mock(SelectionRepository.class);
    private final PreselectionRepository preselectionRepository =
            mock(PreselectionRepository.class);
    private final CandidatureRepository candidatureRepository =
            mock(CandidatureRepository.class);
    private final EntretienRepository entretienRepository =
            mock(EntretienRepository.class);
    private final NotificationsRecrutement notifications =
            mock(NotificationsRecrutement.class);

    private final AnnulerSelectionUseCase useCase = new AnnulerSelectionUseCase(
            selectionRepository, preselectionRepository, candidatureRepository,
            entretienRepository, notifications);

    private static Preselection preselection() {
        return new Preselection("PRE-1", LocalDate.now(),
                StatutCandidature.PRESELECTIONNEE, "AG-1", "CAND-1", "LOT-1",
                LocalDate.now(), LocalDate.now().plusMonths(3));
    }

    private void preparerChaine(Candidature candidature) {
        when(selectionRepository.trouverParId("SEL-1")).thenReturn(Optional.of(
                new Selection("SEL-1", LocalDate.now(),
                        StatutCandidature.SELECTIONNEE, "PRE-1")));
        when(preselectionRepository.trouverParId("PRE-1"))
                .thenReturn(Optional.of(preselection()));
        when(candidatureRepository.trouverParId("CAND-1"))
                .thenReturn(Optional.of(candidature));
        when(entretienRepository.trouverParSelection("SEL-1")).thenReturn(List.of(
                new Entretien("ENT-1", LocalDateTime.now().plusDays(1),
                        StatutEntretien.PLANIFIE, "SEL-1", "UTIL-1", null)));
    }

    @Test
    @DisplayName("Annuler la selection annule aussi l'entretien et la candidature (RG-28, RG-29)")
    void annulerSelectionEtEntretien() {
        preparerChaine(new Candidature("CAND-1", LocalDate.now(),
                StatutCandidature.SELECTIONNEE, "DIP-1", "PUB-1", List.of()));

        Selection selection = useCase.executer(
                new AnnulerSelectionRequest("SEL-1", "UTIL-9", "Poste supprime"));

        assertThat(selection.estAnnulee()).isTrue();
        assertThat(selection.getIdAuteurAnnulation()).isEqualTo("UTIL-9");
        assertThat(selection.getMotifAnnulation()).isEqualTo("Poste supprime");
        verify(selectionRepository).sauvegarder(selection);
        verify(entretienRepository).sauvegarder(any(Entretien.class));
        verify(candidatureRepository).sauvegarder(any(Candidature.class));
        verify(notifications).notifierCandidatDeSelection(
                anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Une selection deja suivie d'une mise en stage n'est pas annulable (RG-28)")
    void refuserAnnulationApresMiseEnStage() {
        preparerChaine(new Candidature("CAND-1", LocalDate.now(),
                StatutCandidature.VALIDEE, "DIP-1", "PUB-1", List.of()));

        assertThatThrownBy(() -> useCase.executer(
                new AnnulerSelectionRequest("SEL-1", "UTIL-9", "Motif")))
                .isInstanceOf(SelectionNonAnnulableException.class);
        verify(selectionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Refuser une double annulation")
    void refuserDoubleAnnulation() {
        Selection annulee = new Selection("SEL-1", LocalDate.now(),
                StatutCandidature.EN_ATTENTE, "PRE-1");
        annulee.annuler("UTIL-1", LocalDateTime.now(), "Motif");
        when(selectionRepository.trouverParId("SEL-1")).thenReturn(Optional.of(annulee));

        assertThatThrownBy(() -> useCase.executer(
                new AnnulerSelectionRequest("SEL-1", "UTIL-9", "Autre")))
                .isInstanceOf(SelectionDejaAnnuleeException.class);
    }
}
