package fonea.ped.test;

import fonea.ped.usecase.entretien.AnnulerEntretienUseCase;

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









