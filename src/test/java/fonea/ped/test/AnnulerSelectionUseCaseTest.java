package fonea.ped.test;

import fonea.ped.usecase.selection.AnnulerSelectionUseCase;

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

import fonea.ped.entity.exceptions.SelectionDejaAnnuleeException;
import fonea.ped.entity.exceptions.SelectionNonAnnulableException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Entretien;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.entity.recrutement.StatutEntretien;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;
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








