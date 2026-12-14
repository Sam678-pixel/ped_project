package fonea.ped.test;

import fonea.ped.usecase.insertion.InsererRequest;
import fonea.ped.usecase.insertion.InsererUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.StatutStage;
import fonea.ped.entity.exceptions.DateEmbaucheInvalideException;
import fonea.ped.entity.exceptions.DatesContratInvalidesException;
import fonea.ped.entity.exceptions.InsertionDejaExistanteException;
import fonea.ped.entity.exceptions.InsertionImpossibleException;
import fonea.ped.entity.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.entity.exceptions.PosteIntrouvableException;
import fonea.ped.entity.exceptions.SalaireInvalideException;
import fonea.ped.entity.exceptions.TypeContratIntrouvableException;
import fonea.ped.entity.insertion.Contrat;
import fonea.ped.entity.insertion.Insertion;
import fonea.ped.entity.insertion.StatutContrat;
import fonea.ped.usecase.contrat.ContratRepository;
import fonea.ped.usecase.insertion.InsertionRepository;
import fonea.ped.usecase.parametres.TypeContratRepository;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.parametres.PosteRepository;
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
 * Tests du cas d'usage Â« inserer Â» : l'entreprise propose un contrat a
 * l'issue d'un stage termine (RG-50 a RG-52).
 */
class InsererUseCaseTest {

    private final MiseEnStageRepository miseEnStageRepository =
            mock(MiseEnStageRepository.class);
    private final InsertionRepository insertionRepository =
            mock(InsertionRepository.class);
    private final ContratRepository contratRepository =
            mock(ContratRepository.class);
    private final TypeContratRepository typeContratRepository =
            mock(TypeContratRepository.class);
    private final PosteRepository posteRepository = mock(PosteRepository.class);
    private final NotificationsRecrutement notifications =
            mock(NotificationsRecrutement.class);

    private final InsererUseCase useCase = new InsererUseCase(
            miseEnStageRepository, insertionRepository, contratRepository,
            typeContratRepository, posteRepository, notifications);

    private static MiseEnStage stage(StatutStage statut) {
        return new MiseEnStage("MES-1", LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 12, 1), statut, "SEL-1", "ENT-1");
    }

    private static InsererRequest requete() {
        return new InsererRequest("MES-1", "POS-1", "TYP-1",
                LocalDate.of(2027, 1, 15),
                LocalDate.of(2027, 2, 1),
                LocalDate.of(2028, 2, 1),
                300000.0);
    }

    private void preparerReferencesValides() {
        when(posteRepository.existeParId("POS-1")).thenReturn(true);
        when(typeContratRepository.existeParId("TYP-1")).thenReturn(true);
    }

    @Test
    @DisplayName("Un stage termine produit une insertion et un contrat en attente")
    void creeInsertionEtContratEnAttente() {
        MiseEnStage miseEnStage = stage(StatutStage.TERMINEE);
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(miseEnStage));
        when(insertionRepository.existeParMiseEnStage("MES-1")).thenReturn(false);
        preparerReferencesValides();
        when(insertionRepository.prochainId()).thenReturn("INS-1");
        when(contratRepository.prochainId()).thenReturn("CTR-1");

        InsererResponse reponse = useCase.executer(requete());

        assertThat(reponse.getIdInsertion()).isEqualTo("INS-1");
        assertThat(reponse.getIdContrat()).isEqualTo("CTR-1");
        assertThat(reponse.getStatutContrat()).isEqualTo(StatutContrat.EN_ATTENTE);
        assertThat(reponse.getSalaire()).isEqualTo(300000.0);

        ArgumentCaptor<Insertion> insertionCaptor =
                ArgumentCaptor.forClass(Insertion.class);
        verify(insertionRepository).sauvegarder(insertionCaptor.capture());
        assertThat(insertionCaptor.getValue().getIdMiseStage()).isEqualTo("MES-1");
        assertThat(insertionCaptor.getValue().getIdPoste()).isEqualTo("POS-1");

        ArgumentCaptor<Contrat> contratCaptor =
                ArgumentCaptor.forClass(Contrat.class);
        verify(contratRepository).sauvegarder(contratCaptor.capture());
        assertThat(contratCaptor.getValue().getStatut())
                .isEqualTo(StatutContrat.EN_ATTENTE);
        assertThat(contratCaptor.getValue().getIdInsertion()).isEqualTo("INS-1");

        // Tant que le diplome n'a pas accepte, le stage reste sans insertion.
        assertThat(miseEnStage.isSansInsertion()).isTrue();
        verify(miseEnStageRepository).sauvegarder(miseEnStage);
        verify(notifications).notifierCandidatDeSelection(
                eq("SEL-1"), eq(NotificationsRecrutement.CONTRAT_PROPOSE), anyString());
    }

    @Test
    @DisplayName("Une mise en stage introuvable est signalee")
    void refuseMiseEnStageIntrouvable() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(requete()))
                .isInstanceOf(MiseEnStageIntrouvableException.class);

        verify(insertionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une insertion n'est possible qu'apres un stage termine")
    void refuseStageNonTermine() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.EN_COURS)));

        assertThatThrownBy(() -> useCase.executer(requete()))
                .isInstanceOf(InsertionImpossibleException.class);

        verify(insertionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une mise en stage ne peut porter qu'une seule insertion")
    void refuseInsertionDejaExistante() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.TERMINEE)));
        when(insertionRepository.existeParMiseEnStage("MES-1")).thenReturn(true);

        assertThatThrownBy(() -> useCase.executer(requete()))
                .isInstanceOf(InsertionDejaExistanteException.class);

        verify(insertionRepository, never()).sauvegarder(any());
        verify(contratRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un poste inexistant est refuse")
    void refusePosteIntrouvable() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.TERMINEE)));
        when(insertionRepository.existeParMiseEnStage("MES-1")).thenReturn(false);
        when(posteRepository.existeParId("POS-1")).thenReturn(false);

        assertThatThrownBy(() -> useCase.executer(requete()))
                .isInstanceOf(PosteIntrouvableException.class);

        verify(contratRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un type de contrat inexistant est refuse")
    void refuseTypeContratIntrouvable() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.TERMINEE)));
        when(insertionRepository.existeParMiseEnStage("MES-1")).thenReturn(false);
        when(posteRepository.existeParId("POS-1")).thenReturn(true);
        when(typeContratRepository.existeParId("TYP-1")).thenReturn(false);

        assertThatThrownBy(() -> useCase.executer(requete()))
                .isInstanceOf(TypeContratIntrouvableException.class);

        verify(insertionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("La date d'embauche est obligatoire")
    void refuseDateEmbaucheNulle() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.TERMINEE)));
        when(insertionRepository.existeParMiseEnStage("MES-1")).thenReturn(false);
        preparerReferencesValides();

        InsererRequest sansDate = new InsererRequest("MES-1", "POS-1", "TYP-1",
                null, LocalDate.of(2027, 2, 1), null, 300000.0);

        assertThatThrownBy(() -> useCase.executer(sansDate))
                .isInstanceOf(DateEmbaucheInvalideException.class);

        verify(insertionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Le salaire doit etre strictement positif")
    void refuseSalaireInvalide() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.TERMINEE)));
        when(insertionRepository.existeParMiseEnStage("MES-1")).thenReturn(false);
        preparerReferencesValides();

        InsererRequest salaireNul = new InsererRequest("MES-1", "POS-1", "TYP-1",
                LocalDate.of(2027, 1, 15), LocalDate.of(2027, 2, 1), null, 0.0);

        assertThatThrownBy(() -> useCase.executer(salaireNul))
                .isInstanceOf(SalaireInvalideException.class);

        verify(insertionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("La date de fin du contrat doit suivre la date de debut")
    void refuseDatesContratInvalides() {
        when(miseEnStageRepository.trouverParId("MES-1"))
                .thenReturn(Optional.of(stage(StatutStage.TERMINEE)));
        when(insertionRepository.existeParMiseEnStage("MES-1")).thenReturn(false);
        preparerReferencesValides();

        InsererRequest datesInversees = new InsererRequest("MES-1", "POS-1", "TYP-1",
                LocalDate.of(2027, 1, 15),
                LocalDate.of(2027, 6, 1),
                LocalDate.of(2027, 3, 1),
                300000.0);

        assertThatThrownBy(() -> useCase.executer(datesInversees))
                .isInstanceOf(DatesContratInvalidesException.class);

        verify(insertionRepository, never()).sauvegarder(any());
    }
}











