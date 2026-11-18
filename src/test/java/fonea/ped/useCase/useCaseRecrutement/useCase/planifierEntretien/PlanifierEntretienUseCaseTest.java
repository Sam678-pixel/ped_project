package fonea.ped.useCase.useCaseRecrutement.useCase.planifierEntretien;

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
import org.mockito.ArgumentCaptor;

import fonea.ped.domain.exceptions.DateEntretienInvalideException;
import fonea.ped.domain.exceptions.EntretienDejaPlanifieException;
import fonea.ped.domain.exceptions.PreselectionNonValideeException;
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
import fonea.ped.useCase.useCaseRecrutement.useCase.entretien.EntretienResponse;

class PlanifierEntretienUseCaseTest {

    private final PreselectionRepository preselectionRepository =
            mock(PreselectionRepository.class);
    private final CandidatureRepository candidatureRepository =
            mock(CandidatureRepository.class);
    private final SelectionRepository selectionRepository =
            mock(SelectionRepository.class);
    private final EntretienRepository entretienRepository =
            mock(EntretienRepository.class);
    private final NotificationsRecrutement notifications =
            mock(NotificationsRecrutement.class);

    private final PlanifierEntretienUseCase useCase = new PlanifierEntretienUseCase(
            preselectionRepository, candidatureRepository, selectionRepository,
            entretienRepository, notifications);

    private static final LocalDateTime DATE_FUTURE = LocalDateTime.now().plusDays(2);

    private static Preselection preselectionValidee() {
        return new Preselection("PRE-1", LocalDate.now(),
                StatutCandidature.PRESELECTIONNEE, "AG-1", "CAND-1", "LOT-1",
                LocalDate.now(), LocalDate.now().plusMonths(3));
    }

    private static Candidature candidaturePreselectionnee() {
        return new Candidature("CAND-1", LocalDate.now(),
                StatutCandidature.PRESELECTIONNEE, "DIP-1", "PUB-1", List.of());
    }

    private void preparerPreselectionEtCandidature() {
        when(preselectionRepository.trouverParId("PRE-1"))
                .thenReturn(Optional.of(preselectionValidee()));
        when(candidatureRepository.trouverParId("CAND-1"))
                .thenReturn(Optional.of(candidaturePreselectionnee()));
    }

    @Test
    @DisplayName("Planifier cree un entretien et notifie le candidat (RG-40)")
    void planifierCreeEntretien() {
        preparerPreselectionEtCandidature();
        Selection selection =
                new Selection("SEL-1", null, StatutCandidature.EN_ATTENTE, "PRE-1");
        when(selectionRepository.trouverParPreselection("PRE-1"))
                .thenReturn(List.of(selection));
        when(entretienRepository.trouverParSelection("SEL-1")).thenReturn(List.of());
        when(entretienRepository.prochainId()).thenReturn("ENT-1");

        EntretienResponse reponse = useCase.executer(
                new PlanifierEntretienRequest("PRE-1", DATE_FUTURE, "UTIL-1"));

        assertThat(reponse.getIdEntretien()).isEqualTo("ENT-1");
        assertThat(reponse.getIdSelection()).isEqualTo("SEL-1");
        assertThat(reponse.getStatutEntretien()).isEqualTo(StatutEntretien.PLANIFIE);
        assertThat(reponse.getDateHeure()).isEqualTo(DATE_FUTURE);

        ArgumentCaptor<Entretien> captor = ArgumentCaptor.forClass(Entretien.class);
        verify(entretienRepository).sauvegarder(captor.capture());
        assertThat(captor.getValue().getIdSelection()).isEqualTo("SEL-1");
        assertThat(captor.getValue().getIdAuteur()).isEqualTo("UTIL-1");

        verify(notifications).notifierCandidatDeSelection(
                anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Planifier prepare une sélection EN_ATTENTE si elle n'existe pas")
    void planifierCreeLaSelectionEnAttente() {
        preparerPreselectionEtCandidature();
        when(selectionRepository.trouverParPreselection("PRE-1")).thenReturn(List.of());
        when(selectionRepository.prochainId()).thenReturn("SEL-1");
        when(selectionRepository.sauvegarder(any(Selection.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(entretienRepository.trouverParSelection("SEL-1")).thenReturn(List.of());
        when(entretienRepository.prochainId()).thenReturn("ENT-1");

        EntretienResponse reponse = useCase.executer(
                new PlanifierEntretienRequest("PRE-1", DATE_FUTURE, "UTIL-1"));

        verify(selectionRepository).sauvegarder(any(Selection.class));
        assertThat(reponse.getIdSelection()).isEqualTo("SEL-1");
    }

    @Test
    @DisplayName("Refuser une date passee ou absente")
    void refuserDateInvalide() {
        assertThatThrownBy(() -> useCase.executer(
                new PlanifierEntretienRequest("PRE-1", LocalDateTime.now().minusDays(1),
                        "UTIL-1")))
                .isInstanceOf(DateEntretienInvalideException.class);
        assertThatThrownBy(() -> useCase.executer(
                new PlanifierEntretienRequest("PRE-1", null, "UTIL-1")))
                .isInstanceOf(DateEntretienInvalideException.class);
        verify(entretienRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Refuser une preselection non validee (RG-34)")
    void refuserPreselectionNonValidee() {
        when(preselectionRepository.trouverParId("PRE-1")).thenReturn(Optional.of(
                new Preselection("PRE-1", LocalDate.now(),
                        StatutCandidature.PRESELECTIONNEE, "AG-1", "CAND-1")));

        assertThatThrownBy(() -> useCase.executer(
                new PlanifierEntretienRequest("PRE-1", DATE_FUTURE, "UTIL-1")))
                .isInstanceOf(PreselectionNonValideeException.class);
    }

    @Test
    @DisplayName("Refuser un second entretien actif pour la meme selection")
    void refuserEntretienDejaPlanifie() {
        preparerPreselectionEtCandidature();
        Selection selection =
                new Selection("SEL-1", null, StatutCandidature.EN_ATTENTE, "PRE-1");
        when(selectionRepository.trouverParPreselection("PRE-1"))
                .thenReturn(List.of(selection));
        when(entretienRepository.trouverParSelection("SEL-1")).thenReturn(List.of(
                new Entretien("ENT-1", DATE_FUTURE, StatutEntretien.PLANIFIE,
                        "SEL-1", "UTIL-1", null)));

        assertThatThrownBy(() -> useCase.executer(
                new PlanifierEntretienRequest("PRE-1", DATE_FUTURE.plusDays(1), "UTIL-1")))
                .isInstanceOf(EntretienDejaPlanifieException.class);
        verify(entretienRepository, never()).sauvegarder(any());
    }
}
