package fonea.ped.test;



import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.Mockito.mock;

import static org.mockito.Mockito.when;



import java.time.LocalDate;

import java.util.List;



import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.api.Test;



import fonea.ped.entity.MiseEnStage.MiseEnStage;

import fonea.ped.entity.MiseEnStage.StatutStage;

import fonea.ped.entity.recrutement.Candidature;

import fonea.ped.entity.recrutement.StatutCandidature;

import fonea.ped.usecase.insertion.InsertionRepository;

import fonea.ped.usecase.DecrochageRepository;

import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;

import fonea.ped.usecase.candidature.CandidatureRepository;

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

 * Statistiques du tableau de bord (RG-53).

 */

class StatistiquesUseCaseTest {



    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);

    private final MiseEnStageRepository miseEnStageRepository = mock(MiseEnStageRepository.class);

    private final InsertionRepository insertionRepository = mock(InsertionRepository.class);

    private final DecrochageRepository decrochageRepository = mock(DecrochageRepository.class);



    private final StatistiquesUseCase useCase = new StatistiquesUseCase(

            candidatureRepository, miseEnStageRepository, insertionRepository,

            decrochageRepository);



    private static Candidature candidature(String id, StatutCandidature statut) {

        return new Candidature(id, LocalDate.now(), statut, "DIP-1", "PUB-1", List.of());

    }



    private static MiseEnStage stage(String id, StatutStage statut) {

        LocalDate debut = LocalDate.now().minusMonths(2);

        return new MiseEnStage(id, debut, debut.plusMonths(3), statut, "SEL-" + id, "ENT-1");

    }



    @Test

    @DisplayName("Les indicateurs agrègent candidatures, stages, décrochages et insertions")

    void calculeLesIndicateurs() {

        when(candidatureRepository.compterToutes()).thenReturn(4L);

        when(candidatureRepository.trouverToutes()).thenReturn(List.of(

                candidature("C1", StatutCandidature.EN_ATTENTE),

                candidature("C2", StatutCandidature.EN_ATTENTE),

                candidature("C3", StatutCandidature.PRESELECTIONNEE),

                candidature("C4", StatutCandidature.VALIDEE)));

        when(miseEnStageRepository.compterStagesEnCours()).thenReturn(2L);

        when(miseEnStageRepository.trouverToutes()).thenReturn(List.of(

                stage("M1", StatutStage.EN_COURS),

                stage("M2", StatutStage.EN_COURS),

                stage("M3", StatutStage.TERMINEE)));

        when(insertionRepository.compterInsertions()).thenReturn(1L);

        when(decrochageRepository.compterDecrochages()).thenReturn(1L);



        StatistiquesResponse reponse = useCase.executer();



        assertThat(reponse.getNombreCandidatures()).isEqualTo(4);

        assertThat(reponse.getCandidaturesParStatut())

                .containsEntry(StatutCandidature.EN_ATTENTE.name(), 2L)

                .containsEntry(StatutCandidature.PRESELECTIONNEE.name(), 1L)

                .containsEntry(StatutCandidature.VALIDEE.name(), 1L)

                .containsEntry(StatutCandidature.REJETEE.name(), 0L)

                .hasSize(StatutCandidature.values().length);

        assertThat(reponse.getNombreStagesEnCours()).isEqualTo(2);

        assertThat(reponse.getNombreStagesTermines()).isEqualTo(1);

        assertThat(reponse.getNombreDecrochages()).isEqualTo(1);

        assertThat(reponse.getNombreInsertions()).isEqualTo(1);

        assertThat(reponse.getTauxInsertion()).isEqualTo(100.0);

    }



    @Test

    @DisplayName("Sans stage terminé, le taux d'insertion est nul")

    void tauxNulSansStageTermine() {

        when(candidatureRepository.compterToutes()).thenReturn(0L);

        when(candidatureRepository.trouverToutes()).thenReturn(List.of());

        when(miseEnStageRepository.compterStagesEnCours()).thenReturn(0L);

        when(miseEnStageRepository.trouverToutes()).thenReturn(List.of());

        when(insertionRepository.compterInsertions()).thenReturn(0L);

        when(decrochageRepository.compterDecrochages()).thenReturn(0L);



        StatistiquesResponse reponse = useCase.executer();



        assertThat(reponse.getNombreCandidatures()).isZero();

        assertThat(reponse.getTauxInsertion()).isZero();

        assertThat(reponse.getCandidaturesParStatut().values()).allMatch(valeur -> valeur == 0L);

    }



    @Test

    @DisplayName("Le taux d'insertion est arrondi à une décimale")

    void arronditLeTauxDInsertion() {

        when(candidatureRepository.compterToutes()).thenReturn(0L);

        when(candidatureRepository.trouverToutes()).thenReturn(List.of());

        when(miseEnStageRepository.compterStagesEnCours()).thenReturn(0L);

        when(miseEnStageRepository.trouverToutes()).thenReturn(List.of(

                stage("M1", StatutStage.TERMINEE),

                stage("M2", StatutStage.TERMINEE),

                stage("M3", StatutStage.TERMINEE)));

        when(insertionRepository.compterInsertions()).thenReturn(2L);

        when(decrochageRepository.compterDecrochages()).thenReturn(0L);



        assertThat(useCase.executer().getTauxInsertion()).isEqualTo(66.7);

    }

}











