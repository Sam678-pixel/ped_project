package fonea.ped.test;

import fonea.ped.usecase.offres.SupprimerOffreUseCase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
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
import fonea.ped.entity.exceptions.ConflitVersionException;
import fonea.ped.entity.exceptions.SuppressionOffreImpossibleException;
import fonea.ped.usecase.OffreCompetenceRepository;
import fonea.ped.usecase.OffreCritereRepository;
import fonea.ped.usecase.OffreImageRepository;
import fonea.ped.usecase.OffrePrerequisRepository;
import fonea.ped.usecase.OffreQualificationRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.StockageImage;
import fonea.ped.usecase.StockageOffres;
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

/** Tests de la suppression d'une offre (RG-21). */
class SupprimerOffreUseCaseTest {

    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final OffreImageRepository offreImageRepository = mock(OffreImageRepository.class);
    private final StockageImage stockageImage = mock(StockageImage.class);
    private final PublicationRepository publicationRepository = mock(PublicationRepository.class);
    private final OffreCompetenceRepository offreCompetenceRepository =
            mock(OffreCompetenceRepository.class);
    private final OffreCritereRepository offreCritereRepository = mock(OffreCritereRepository.class);
    private final OffrePrerequisRepository offrePrerequisRepository =
            mock(OffrePrerequisRepository.class);
    private final OffreQualificationRepository offreQualificationRepository =
            mock(OffreQualificationRepository.class);
    private final StockageOffres stockageOffres = mock(StockageOffres.class);

    private final SupprimerOffreUseCase useCase = new SupprimerOffreUseCase(
            offreRepository, offreImageRepository, stockageImage, publicationRepository,
            offreCompetenceRepository, offreCritereRepository,
            offrePrerequisRepository, offreQualificationRepository, stockageOffres);

    private static OffresStages offre(StatutOffre statut, int version) {
        return new OffresStages(
                "OFF-1", "Stage", "Description", "Bujumbura", 6, statut, 2,
                "POS-1", "DOM-1", "CNV-1", LocalDate.now().plusDays(30), version,
                "AG-1", "AG-1", null,
                LocalDateTime.now().minusDays(1), null, null, null, false);
    }

    @Test
    @DisplayName("Un brouillon est supprimé avec ses liaisons")
    void supprimeUnBrouillon() {
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.BROUILLON, 2)));

        useCase.executer("OFF-1", 2);

        verify(offreCompetenceRepository).supprimerParOffre("OFF-1");
        verify(offreCritereRepository).supprimerParOffre("OFF-1");
        verify(offrePrerequisRepository).supprimerParOffre("OFF-1");
        verify(offreQualificationRepository).supprimerParOffre("OFF-1");
        verify(offreRepository).supprimer("OFF-1");
        verify(stockageOffres).supprimerRepertoireOffre("Stage", "OFF-1");
    }

    @Test
    @DisplayName("Une offre publiée ne peut pas être supprimée (RG-21)")
    void refuseUneOffreNonBrouillon() {
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.PUBLIEE, 1)));

        assertThatThrownBy(() -> useCase.executer("OFF-1", 1))
                .isInstanceOf(SuppressionOffreImpossibleException.class);

        verify(offreRepository, never()).supprimer(any());
    }

    @Test
    @DisplayName("Une version périmée bloque la suppression (RG-19)")
    void refuseUneVersionPerimee() {
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.BROUILLON, 3)));

        assertThatThrownBy(() -> useCase.executer("OFF-1", 2))
                .isInstanceOf(ConflitVersionException.class);

        verify(offreRepository, never()).supprimer(any());
    }
}








