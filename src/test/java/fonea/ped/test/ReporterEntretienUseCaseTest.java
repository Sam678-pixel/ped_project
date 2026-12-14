package fonea.ped.test;

import fonea.ped.usecase.entretien.ReporterEntretienUseCase;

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

import fonea.ped.entity.exceptions.DateEntretienInvalideException;
import fonea.ped.entity.recrutement.Entretien;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.entity.recrutement.StatutEntretien;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;
import fonea.ped.usecase.entretien.EntretienResponse;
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









