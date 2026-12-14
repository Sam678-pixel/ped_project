package fonea.ped.test;

import fonea.ped.usecase.miseEnStage.MettreEnStageRequest;
import fonea.ped.usecase.miseEnStage.MettreEnStageUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.StatutStage;
import fonea.ped.entity.exceptions.CandidatureNonSelectionneeException;
import fonea.ped.entity.exceptions.DatesStageInvalidesException;
import fonea.ped.entity.exceptions.DiplomeDejaEnStageException;
import fonea.ped.entity.exceptions.DureeStageDepasseeException;
import fonea.ped.entity.exceptions.SelectionIntrouvableException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.ChaineRecrutement;
import fonea.ped.usecase.candidature.CandidatureRepository;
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

/**
 * Tests du cas d'usage « FONEA met un candidat sélectionné en stage » (RG-43,
 * RG-44, RG-46, RG-48).
 */
class MettreEnStageUseCaseTest {

    private final SelectionRepository selectionRepository = mock(SelectionRepository.class);
    private final PreselectionRepository preselectionRepository = mock(PreselectionRepository.class);
    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);
    private final MiseEnStageRepository miseEnStageRepository = mock(MiseEnStageRepository.class);
    private final ChaineRecrutement chaineRecrutement = mock(ChaineRecrutement.class);
    private final NotificationsRecrutement notifications = mock(NotificationsRecrutement.class);

    private final MettreEnStageUseCase useCase = new MettreEnStageUseCase(
            selectionRepository, preselectionRepository, candidatureRepository,
            miseEnStageRepository, chaineRecrutement, notifications);

    private Selection selection;
    private Preselection preselection;
    private Candidature candidature;

    private void preparerSelection(StatutCandidature statut) {
        selection = new Selection("SEL-1", LocalDate.now(), statut, "PRE-1");
        preselection = new Preselection("PRE-1", LocalDate.now(),
                StatutCandidature.SELECTIONNEE, "AG-1", "CND-1");
        candidature = new Candidature("CND-1", LocalDate.now(),
                StatutCandidature.SELECTIONNEE, "DIP-1", "PUB-1", List.of());

        when(selectionRepository.trouverParId("SEL-1"))
                .thenReturn(Optional.of(selection));
        when(chaineRecrutement.entrepriseDeLaSelection("SEL-1"))
                .thenReturn(Optional.of("ENT-1"));
        when(chaineRecrutement.diplomeDeLaSelection("SEL-1"))
                .thenReturn(Optional.of("DIP-1"));
        when(miseEnStageRepository.existeParSelection("SEL-1")).thenReturn(false);
        when(miseEnStageRepository.trouverStageActifParDiplome("DIP-1"))
                .thenReturn(Optional.empty());
        when(miseEnStageRepository.prochainId()).thenReturn("MES-1");
        when(preselectionRepository.trouverParId("PRE-1"))
                .thenReturn(Optional.of(preselection));
        when(candidatureRepository.trouverParId("CND-1"))
                .thenReturn(Optional.of(candidature));
        when(candidatureRepository.candidaturesParDiplome("DIP-1"))
                .thenReturn(List.of(candidature));
    }

    private static MettreEnStageRequest requete(LocalDate debut, LocalDate fin) {
        return new MettreEnStageRequest("SEL-1", debut, fin);
    }

    @Test
    @DisplayName("Une sélection confirmée donne une mise en stage en cours validée par FONEA")
    void creeUneMiseEnStage() {
        preparerSelection(StatutCandidature.SELECTIONNEE);
        LocalDate debut = LocalDate.now().plusDays(15);

        MettreEnStageResponse reponse = useCase.executer(
                requete(debut, debut.plusMonths(3)));

        assertThat(reponse.getIdMiseStage()).isEqualTo("MES-1");
        assertThat(reponse.getStatutStage()).isEqualTo(StatutStage.EN_COURS);
        assertThat(reponse.getIdSelection()).isEqualTo("SEL-1");

        ArgumentCaptor<MiseEnStage> captor = ArgumentCaptor.forClass(MiseEnStage.class);
        verify(miseEnStageRepository).sauvegarder(captor.capture());
        assertThat(captor.getValue().getIdEntreprise()).isEqualTo("ENT-1");
        assertThat(candidature.getStatutCandidature()).isEqualTo(StatutCandidature.VALIDEE);
        verify(notifications).notifierCandidatDeSelection(
                anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Les autres présélections et sélections du diplômé deviennent caduques")
    void rendCaduquesLesAutresPistes() {
        preparerSelection(StatutCandidature.SELECTIONNEE);

        Candidature autre = new Candidature("CND-2", LocalDate.now(),
                StatutCandidature.PRESELECTIONNEE, "DIP-1", "PUB-2", List.of());
        Preselection autrePreselection = new Preselection("PRE-2", LocalDate.now(),
                StatutCandidature.PRESELECTIONNEE, "AG-2", "CND-2");
        Selection autreSelection = new Selection("SEL-2", LocalDate.now(),
                StatutCandidature.SELECTIONNEE, "PRE-2");

        when(candidatureRepository.candidaturesParDiplome("DIP-1"))
                .thenReturn(List.of(candidature, autre));
        when(preselectionRepository.trouverParCandidature("CND-2"))
                .thenReturn(List.of(autrePreselection));
        when(selectionRepository.trouverParPreselection("PRE-2"))
                .thenReturn(List.of(autreSelection));
        LocalDate debut = LocalDate.now().plusDays(15);

        useCase.executer(requete(debut, debut.plusMonths(3)));

        assertThat(autre.getStatutCandidature()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(autrePreselection.getStatutPreselection())
                .isEqualTo(StatutCandidature.CADUQUE);
        assertThat(autreSelection.getStatutSelection())
                .isEqualTo(StatutCandidature.CADUQUE);
        verify(candidatureRepository).sauvegarder(autre);
        verify(preselectionRepository).sauvegarder(autrePreselection);
        verify(selectionRepository).sauvegarder(autreSelection);
    }

    @Test
    @DisplayName("Une sélection introuvable est signalée")
    void refuseUneSelectionIntrouvable() {
        when(selectionRepository.trouverParId("SEL-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(
                requete(LocalDate.now(), LocalDate.now().plusMonths(3))))
                .isInstanceOf(SelectionIntrouvableException.class);
    }

    @Test
    @DisplayName("Une sélection non confirmée ne peut pas être mise en stage")
    void refuseUneSelectionNonValidee() {
        preparerSelection(StatutCandidature.PRESELECTIONNEE);

        assertThatThrownBy(() -> useCase.executer(
                requete(LocalDate.now(), LocalDate.now().plusMonths(3))))
                .isInstanceOf(CandidatureNonSelectionneeException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un diplômé déjà en stage ne peut pas être mis en stage ailleurs")
    void refuseUnDiplomeDejaEnStage() {
        preparerSelection(StatutCandidature.SELECTIONNEE);
        when(miseEnStageRepository.trouverStageActifParDiplome("DIP-1"))
                .thenReturn(Optional.of(new MiseEnStage(
                        "MES-EXISTANT", LocalDate.now(), LocalDate.now().plusMonths(2),
                        StatutStage.EN_COURS, "SEL-AUTRE", "ENT-AUTRE")));

        assertThatThrownBy(() -> useCase.executer(
                requete(LocalDate.now(), LocalDate.now().plusMonths(3))))
                .isInstanceOf(DiplomeDejaEnStageException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une période de plus de trois mois est refusée")
    void refuseUneDureeSuperieureATroisMois() {
        preparerSelection(StatutCandidature.SELECTIONNEE);
        LocalDate debut = LocalDate.now().plusDays(15);

        assertThatThrownBy(() -> useCase.executer(
                requete(debut, debut.plusMonths(3).plusDays(1))))
                .isInstanceOf(DureeStageDepasseeException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Des dates de stage incohérentes sont refusées")
    void refuseDesDatesIncoherentes() {
        preparerSelection(StatutCandidature.SELECTIONNEE);

        assertThatThrownBy(() -> useCase.executer(requete(
                LocalDate.now().plusMonths(3), LocalDate.now().plusDays(15))))
                .isInstanceOf(DatesStageInvalidesException.class);

        verify(miseEnStageRepository, never()).sauvegarder(any());
    }
}










