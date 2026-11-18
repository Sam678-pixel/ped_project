package fonea.ped.useCase.useCaseRecrutement.useCase.selectionner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.domain.exceptions.EntretienNonPlanifieException;
import fonea.ped.domain.exceptions.PreselectionNonValideeException;
import fonea.ped.domain.recrutement.Preselection;
import fonea.ped.domain.recrutement.Selection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.SelectionRepository;
import fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection.ValiderSelectionRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection.ValiderSelectionResponse;
import fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection.ValiderSelectionUseCase;

class SelectionnerUseCaseTest {

    private final PreselectionRepository preselectionRepository =
            mock(PreselectionRepository.class);
    private final SelectionRepository selectionRepository =
            mock(SelectionRepository.class);
    private final ValiderSelectionUseCase validerSelectionUseCase =
            mock(ValiderSelectionUseCase.class);

    private final SelectionnerUseCase useCase = new SelectionnerUseCase(
            preselectionRepository, selectionRepository, validerSelectionUseCase);

    @Test
    @DisplayName("La selection exige une preselection validee (RG-34, RG-35)")
    void refusePreselectionNonValidee() {
        when(preselectionRepository.trouverParId("PRE-1")).thenReturn(Optional.of(
                new Preselection("PRE-1", LocalDate.now(),
                        StatutCandidature.PRESELECTIONNEE, "AG-1", "CAND-1")));

        assertThatThrownBy(() -> useCase.executer(new SelectionnerRequest("PRE-1")))
                .isInstanceOf(PreselectionNonValideeException.class);
    }

    @Test
    @DisplayName("La selection exige un entretien planifie au prealable (RG-39)")
    void refuseSansSelectionPreparee() {
        when(preselectionRepository.trouverParId("PRE-1")).thenReturn(Optional.of(
                new Preselection("PRE-1", LocalDate.now(),
                        StatutCandidature.PRESELECTIONNEE, "AG-1", "CAND-1", "LOT-1",
                        LocalDate.now(), LocalDate.now().plusMonths(3))));
        when(selectionRepository.trouverParPreselection("PRE-1")).thenReturn(List.of());

        assertThatThrownBy(() -> useCase.executer(new SelectionnerRequest("PRE-1")))
                .isInstanceOf(EntretienNonPlanifieException.class);
    }

    @Test
    @DisplayName("La selection delegue la validation a l'entretien (RG-41)")
    void delegueAValiderSelection() {
        when(preselectionRepository.trouverParId("PRE-1")).thenReturn(Optional.of(
                new Preselection("PRE-1", LocalDate.now(),
                        StatutCandidature.PRESELECTIONNEE, "AG-1", "CAND-1", "LOT-1",
                        LocalDate.now(), LocalDate.now().plusMonths(3))));
        when(selectionRepository.trouverParPreselection("PRE-1")).thenReturn(List.of(
                new Selection("SEL-1", null, StatutCandidature.EN_ATTENTE, "PRE-1")));
        when(validerSelectionUseCase.executer(any(ValiderSelectionRequest.class)))
                .thenReturn(new ValiderSelectionResponse("SEL-1", LocalDate.now(),
                        StatutCandidature.SELECTIONNEE, "PRE-1", "CAND-1"));

        SelectionnerResponse reponse = useCase.executer(
                new SelectionnerRequest("PRE-1"));

        assertThat(reponse.getIdSelection()).isEqualTo("SEL-1");
        assertThat(reponse.getStatutSelection())
                .isEqualTo(StatutCandidature.SELECTIONNEE);
        verify(validerSelectionUseCase).executer(any(ValiderSelectionRequest.class));
    }
}
