package fonea.ped.test;

import fonea.ped.usecase.selection.SelectionnerUseCase;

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

import fonea.ped.entity.exceptions.EntretienNonPlanifieException;
import fonea.ped.entity.exceptions.PreselectionNonValideeException;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.selection.ValiderSelectionRequest;
import fonea.ped.usecase.selection.ValiderSelectionResponse;
import fonea.ped.usecase.selection.ValiderSelectionUseCase;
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









