package fonea.ped.useCase.useCaseRecrutement.useCase.reporterEntretien;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.domain.exceptions.DateEntretienInvalideException;
import fonea.ped.domain.recrutement.Entretien;
import fonea.ped.domain.recrutement.Selection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.domain.recrutement.StatutEntretien;
import fonea.ped.useCase.useCaseRecrutement.ports.EntretienRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.SelectionRepository;
import fonea.ped.useCase.useCaseRecrutement.service.NotificationsRecrutement;
import fonea.ped.useCase.useCaseRecrutement.useCase.entretien.EntretienResponse;

class ReporterEntretienUseCaseTest {

    private final EntretienRepository entretienRepository =
            mock(EntretienRepository.class);
    private final SelectionRepository selectionRepository =
            mock(SelectionRepository.class);
    private final NotificationsRecrutement notifications =
            mock(NotificationsRecrutement.class);

    private final ReporterEntretienUseCase useCase = new ReporterEntretienUseCase(
            entretienRepository, selectionRepository, notifications);

    @Test
    @DisplayName("Le report enregistre la nouvelle date et notifie le candidat (RG-40)")
    void reporterEntretien() {
        Entretien entretien = new Entretien("ENT-1", LocalDateTime.now().plusDays(1),
                StatutEntretien.PLANIFIE, "SEL-1", "UTIL-1", null);
        when(entretienRepository.trouverParId("ENT-1")).thenReturn(Optional.of(entretien));
        when(selectionRepository.trouverParId("SEL-1")).thenReturn(Optional.of(
                new Selection("SEL-1", LocalDate.now(),
                        StatutCandidature.EN_ATTENTE, "PRE-1")));

        LocalDateTime nouvelleDate = LocalDateTime.now().plusDays(5);
        EntretienResponse reponse = useCase.executer(
                new ReporterEntretienRequest("ENT-1", nouvelleDate, "UTIL-2", "Report"));

        assertThat(reponse.getDateHeure()).isEqualTo(nouvelleDate);
        assertThat(reponse.getStatutEntretien()).isEqualTo(StatutEntretien.REPORTE);
        assertThat(reponse.getIdPreselection()).isEqualTo("PRE-1");
        verify(entretienRepository).sauvegarder(entretien);
        verify(notifications).notifierCandidatDeSelection(
                anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Refuser une nouvelle date passee")
    void refuserDatePassee() {
        assertThatThrownBy(() -> useCase.executer(new ReporterEntretienRequest(
                "ENT-1", LocalDateTime.now().minusDays(1), "UTIL-2", "Report")))
                .isInstanceOf(DateEntretienInvalideException.class);
    }
}
