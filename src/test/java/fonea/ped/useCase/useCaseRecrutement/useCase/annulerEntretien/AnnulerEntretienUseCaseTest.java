package fonea.ped.useCase.useCaseRecrutement.useCase.annulerEntretien;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.domain.recrutement.Entretien;
import fonea.ped.domain.recrutement.Selection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.domain.recrutement.StatutEntretien;
import fonea.ped.useCase.useCaseRecrutement.ports.EntretienRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.SelectionRepository;
import fonea.ped.useCase.useCaseRecrutement.service.NotificationsRecrutement;
import fonea.ped.useCase.useCaseRecrutement.useCase.entretien.EntretienResponse;

class AnnulerEntretienUseCaseTest {

    private final EntretienRepository entretienRepository =
            mock(EntretienRepository.class);
    private final SelectionRepository selectionRepository =
            mock(SelectionRepository.class);
    private final NotificationsRecrutement notifications =
            mock(NotificationsRecrutement.class);

    private final AnnulerEntretienUseCase useCase = new AnnulerEntretienUseCase(
            entretienRepository, selectionRepository, notifications);

    @Test
    @DisplayName("L'annulation conserve l'auteur et le motif et notifie (RG-29, RG-40)")
    void annulerEntretien() {
        Entretien entretien = new Entretien("ENT-1", LocalDateTime.now().plusDays(1),
                StatutEntretien.PLANIFIE, "SEL-1", "UTIL-1", null);
        when(entretienRepository.trouverParId("ENT-1")).thenReturn(Optional.of(entretien));
        when(selectionRepository.trouverParId("SEL-1")).thenReturn(Optional.of(
                new Selection("SEL-1", LocalDate.now(),
                        StatutCandidature.EN_ATTENTE, "PRE-1")));

        EntretienResponse reponse = useCase.executer(
                new AnnulerEntretienRequest("ENT-1", "UTIL-2", "Candidat absent"));

        assertThat(reponse.getStatutEntretien()).isEqualTo(StatutEntretien.ANNULE);
        assertThat(reponse.getIdAuteur()).isEqualTo("UTIL-2");
        assertThat(reponse.getMotif()).isEqualTo("Candidat absent");
        verify(entretienRepository).sauvegarder(entretien);
        verify(notifications).notifierCandidatDeSelection(
                anyString(), anyString(), anyString());
    }
}
