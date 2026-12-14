package fonea.ped.test;

import fonea.ped.usecase.selection.ValiderSelectionUseCase;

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

import fonea.ped.entity.exceptions.EntretienNonPlanifieException;
import fonea.ped.entity.exceptions.SelectionDejaAnnuleeException;
import fonea.ped.entity.exceptions.SelectionDejaExistanteException;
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

class ValiderSelectionUseCaseTest {

    private final SelectionRepository selectionRepository =
            mock(SelectionRepository.class);
    private final EntretienRepository entretienRepository =
            mock(EntretienRepository.class);
    private final PreselectionRepository preselectionRepository =
            mock(PreselectionRepository.class);
    private final CandidatureRepository candidatureRepository =
            mock(CandidatureRepository.class);
    private final NotificationsRecrutement notifications =
            mock(NotificationsRecrutement.class);

    private final ValiderSelectionUseCase useCase = new ValiderSelectionUseCase(
            selectionRepository, entretienRepository, preselectionRepository,
            candidatureRepository, notifications);

    private static Preselection preselection() {
        return new Preselection("PRE-1", LocalDate.now(),
                StatutCandidature.PRESELECTIONNEE, "AG-1", "CAND-1", "LOT-1",
                LocalDate.now(), LocalDate.now().plusMonths(3));
    }

    private static Candidature candidature() {
        return new Candidature("CAND-1", LocalDate.now(),
                StatutCandidature.PRESELECTIONNEE, "DIP-1", "PUB-1", List.of());
    }

    private static Entretien entretienActif() {
        return new Entretien("ENT-1", LocalDateTime.now().plusDays(1),
                StatutEntretien.PLANIFIE, "SEL-1", "UTIL-1", null);
    }

    private void preparerChaine(Selection selection, List<Entretien> entretiens) {
        when(selectionRepository.trouverParId("SEL-1"))
                .thenReturn(Optional.of(selection));
        when(entretienRepository.trouverParSelection("SEL-1")).thenReturn(entretiens);
        when(preselectionRepository.trouverParId("PRE-1"))
                .thenReturn(Optional.of(preselection()));
        when(candidatureRepository.trouverParId("CAND-1"))
                .thenReturn(Optional.of(candidature()));
    }

    @Test
    @DisplayName("Valider une selection apres entretien propage le statut (RG-39, RG-41)")
    void validerSelectionApresEntretien() {
        Selection selection =
                new Selection("SEL-1", null, StatutCandidature.EN_ATTENTE, "PRE-1");
        preparerChaine(selection, List.of(entretienActif()));

        ValiderSelectionResponse reponse = useCase.executer(
                new ValiderSelectionRequest("SEL-1", "UTIL-1"));

        assertThat(reponse.getStatutSelection()).isEqualTo(StatutCandidature.SELECTIONNEE);
        assertThat(reponse.getDateSelection()).isNotNull();
        assertThat(reponse.getIdCandidature()).isEqualTo("CAND-1");
        assertThat(selection.estValidee()).isTrue();

        verify(selectionRepository).sauvegarder(selection);
        verify(preselectionRepository).sauvegarder(any(Preselection.class));
        verify(candidatureRepository).sauvegarder(any(Candidature.class));
        verify(notifications).notifierAgentDePreselection(
                anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Refuser la validation sans entretien actif (RG-39)")
    void refuserSansEntretienActif() {
        Selection selection =
                new Selection("SEL-1", null, StatutCandidature.EN_ATTENTE, "PRE-1");
        preparerChaine(selection, List.of());
        when(entretienRepository.trouverParSelection("SEL-1")).thenReturn(List.of());

        assertThatThrownBy(() -> useCase.executer(
                new ValiderSelectionRequest("SEL-1", "UTIL-1")))
                .isInstanceOf(EntretienNonPlanifieException.class);
        verify(selectionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Refuser un entretien annule")
    void refuserEntretienAnnule() {
        Selection selection =
                new Selection("SEL-1", null, StatutCandidature.EN_ATTENTE, "PRE-1");
        Entretien annule = new Entretien("ENT-1", LocalDateTime.now().plusDays(1),
                StatutEntretien.PLANIFIE, "SEL-1", "UTIL-1", null);
        annule.annuler("UTIL-1", "Indisponibilite");
        preparerChaine(selection, List.of(annule));

        assertThatThrownBy(() -> useCase.executer(
                new ValiderSelectionRequest("SEL-1", "UTIL-1")))
                .isInstanceOf(EntretienNonPlanifieException.class);
    }

    @Test
    @DisplayName("Refuser une selection deja validee")
    void refuserSelectionDejaValidee() {
        Selection selection = new Selection("SEL-1", LocalDate.now(),
                StatutCandidature.SELECTIONNEE, "PRE-1");
        preparerChaine(selection, List.of(entretienActif()));

        assertThatThrownBy(() -> useCase.executer(
                new ValiderSelectionRequest("SEL-1", "UTIL-1")))
                .isInstanceOf(SelectionDejaExistanteException.class);
    }

    @Test
    @DisplayName("Refuser une selection annulee")
    void refuserSelectionAnnulee() {
        Selection selection =
                new Selection("SEL-1", null, StatutCandidature.EN_ATTENTE, "PRE-1");
        selection.annuler("UTIL-1", LocalDateTime.now(), "Motif");
        preparerChaine(selection, List.of(entretienActif()));

        assertThatThrownBy(() -> useCase.executer(
                new ValiderSelectionRequest("SEL-1", "UTIL-1")))
                .isInstanceOf(SelectionDejaAnnuleeException.class);
    }
}








