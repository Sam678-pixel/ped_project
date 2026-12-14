package fonea.ped.test;

import fonea.ped.usecase.offres.ModifierOffreRequest;
import fonea.ped.usecase.offres.ModifierOffreUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.convention.model.TypeConvention;
import fonea.ped.entity.exceptions.ConflitVersionException;
import fonea.ped.entity.exceptions.ModificationOffreImpossibleException;
import fonea.ped.entity.exceptions.OffreIncompleteException;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.parametres.DomaineRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.OffreCompetenceRepository;
import fonea.ped.usecase.OffreCritereRepository;
import fonea.ped.usecase.OffrePrerequisRepository;
import fonea.ped.usecase.OffreQualificationRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.parametres.PosteRepository;
import fonea.ped.usecase.StockageOffres;
import fonea.ped.usecase.DocumentRepository;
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
 * Tests de la correction d'une offre (RG-13, RG-19, RG-20).
 */
class ModifierOffreUseCaseTest {

    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final ConventionRepository conventionRepository = mock(ConventionRepository.class);
    private final DomaineRepository domaineRepository = mock(DomaineRepository.class);
    private final PosteRepository posteRepository = mock(PosteRepository.class);
    private final OffreCompetenceRepository offreCompetenceRepository =
            mock(OffreCompetenceRepository.class);
    private final OffreCritereRepository offreCritereRepository =
            mock(OffreCritereRepository.class);
    private final OffrePrerequisRepository offrePrerequisRepository =
            mock(OffrePrerequisRepository.class);
    private final OffreQualificationRepository offreQualificationRepository =
            mock(OffreQualificationRepository.class);
    private final StockageOffres stockageOffres = mock(StockageOffres.class);
    private final DocumentRepository documentRepository = mock(DocumentRepository.class);

    private final ModifierOffreUseCase useCase = new ModifierOffreUseCase(
            offreRepository, conventionRepository, domaineRepository, posteRepository,
            offreCompetenceRepository, offreCritereRepository,
            offrePrerequisRepository, offreQualificationRepository,
            stockageOffres, documentRepository);

    private static OffresStages offre(StatutOffre statut, int version) {
        return new OffresStages(
                "OFF-1", "Stage dÃ©veloppeur", "Description", "Bujumbura", 6, statut, 2,
                "POS-1", "DOM-1", "CNV-1", LocalDate.now().plusDays(30), version,
                "AG-1", "AG-1", null,
                LocalDateTime.now().minusDays(1), null, null, null, false);
    }

    private static Convention convention(StatutConvention statut) {
        return new Convention(
                "CNV-1", LocalDate.now().plusDays(10), 10.0, 5.0,
                statut, new TypeConvention("TYP_STAGE"), "ENT-1",
                "storage/conventions/CNV-1.pdf", "hash-1");
    }

    private static ModifierOffreRequest request(int version, LocalDate cloture) {
        return new ModifierOffreRequest(
                "OFF-1", version, "Stage corrigÃ©", "Nouvelle description", "Gitega",
                4, 3, "CNV-1", "DOM-1", "POS-1", cloture,
                null, null, null, null);
    }

    private void preparer(OffresStages offre) {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre));
        when(conventionRepository.trouverParId("CNV-1"))
                .thenReturn(Optional.of(convention(StatutConvention.ACTIVE)));
        when(domaineRepository.existeParId("DOM-1")).thenReturn(true);
        when(posteRepository.existeParId("POS-1")).thenReturn(true);
    }

    @Test
    @DisplayName("Une offre en brouillon est modifiÃ©e et sa version incrÃ©mentÃ©e")
    void modifieUnBrouillon() {
        OffresStages offre = offre(StatutOffre.BROUILLON, 2);
        preparer(offre);

        OffresStages resultat = useCase.executer(
                request(2, LocalDate.now().plusDays(60)), "AG-2");

        assertThat(resultat.getIntitule()).isEqualTo("Stage corrigÃ©");
        assertThat(resultat.getVilleStage()).isEqualTo("Gitega");
        assertThat(resultat.getVersion()).isEqualTo(3);
        assertThat(resultat.getIdDernierModificateur()).isEqualTo("AG-2");
        verify(offreRepository).mettreAJour(offre, 2);
        verify(stockageOffres).renommerRepertoireOffre(
                "Stage dÃ©veloppeur", "Stage corrigÃ©", "OFF-1");
    }

    @Test
    @DisplayName("Une offre suspendue reste modifiable pour correction (RG-13)")
    void modifieUneOffreSuspendue() {
        OffresStages offre = offre(StatutOffre.SUSPENDUE, 4);
        preparer(offre);

        OffresStages resultat = useCase.executer(
                request(4, LocalDate.now().plusDays(60)), "AG-2");

        assertThat(resultat.getStatutOffre()).isEqualTo(StatutOffre.SUSPENDUE);
        assertThat(resultat.getVersion()).isEqualTo(5);
    }

    @Test
    @DisplayName("Les chemins des documents suivent le renommage du rÃ©pertoire")
    void metAJourLesCheminsDesDocuments() {
        preparer(offre(StatutOffre.BROUILLON, 0));
        when(stockageOffres.cheminRepertoireOffre("Stage dÃ©veloppeur", "OFF-1"))
                .thenReturn("storage/offres/stage_developpeur_OFF-1");
        when(stockageOffres.existe("storage/offres/stage_developpeur_OFF-1"))
                .thenReturn(true);
        when(stockageOffres.renommerRepertoireOffre(
                "Stage dÃ©veloppeur", "Stage corrigÃ©", "OFF-1"))
                .thenReturn("storage/offres/stage_corrige_OFF-1");

        useCase.executer(request(0, LocalDate.now().plusDays(60)), "AG-2");

        verify(documentRepository).remplacerPrefixeChemin(
                "storage/offres/stage_developpeur_OFF-1",
                "storage/offres/stage_corrige_OFF-1");
    }

    @Test
    @DisplayName("Une version pÃ©rimÃ©e provoque un conflit (RG-19)")
    void refuseUneVersionPerimee() {
        preparer(offre(StatutOffre.BROUILLON, 3));

        assertThatThrownBy(() -> useCase.executer(
                request(2, LocalDate.now().plusDays(60)), "AG-2"))
                .isInstanceOf(ConflitVersionException.class);

        verify(offreRepository, never()).mettreAJour(any(), anyInt());
    }

    @Test
    @DisplayName("Une offre publiÃ©e n'est pas modifiable (RG-13)")
    void refuseUneOffrePubliee() {
        preparer(offre(StatutOffre.PUBLIEE, 1));

        assertThatThrownBy(() -> useCase.executer(
                request(1, LocalDate.now().plusDays(60)), "AG-2"))
                .isInstanceOf(ModificationOffreImpossibleException.class);
    }

    @Test
    @DisplayName("La date de clÃ´ture reste obligatoire")
    void refuseSansDateDeCloture() {
        preparer(offre(StatutOffre.BROUILLON, 0));

        assertThatThrownBy(() -> useCase.executer(request(0, null), "AG-2"))
                .isInstanceOf(OffreIncompleteException.class);
    }
}









