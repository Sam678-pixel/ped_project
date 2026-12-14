package fonea.ped.test;

import fonea.ped.usecase.offres.AjouterImageOffreUseCase;
import fonea.ped.usecase.offres.SupprimerImageOffreUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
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

import fonea.ped.entity.Offres.OffreImage;
import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.ImageOffreIntrouvableException;
import fonea.ped.entity.exceptions.ImagesOffreLimiteException;
import fonea.ped.entity.exceptions.ModificationOffreImpossibleException;
import fonea.ped.usecase.OffreImageRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.StockageImage;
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

/** Tests de la galerie d'images d'une offre (RG-12, RG-20). */
class ImagesOffreUseCaseTest {

    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final OffreImageRepository offreImageRepository = mock(OffreImageRepository.class);
    private final StockageImage stockageImage = mock(StockageImage.class);

    private final AjouterImageOffreUseCase ajouter =
            new AjouterImageOffreUseCase(offreRepository, offreImageRepository, stockageImage);
    private final SupprimerImageOffreUseCase supprimer =
            new SupprimerImageOffreUseCase(offreRepository, offreImageRepository, stockageImage);

    private static OffresStages offre(StatutOffre statut, int version) {
        return new OffresStages(
                "OFF-1", "Stage", "Description", "Bujumbura", 6, statut, 2,
                "POS-1", "DOM-1", "CNV-1", LocalDate.now().plusDays(30), version,
                "AG-1", "AG-1", null,
                LocalDateTime.now().minusDays(1), null, null, null, false);
    }

    @Test
    @DisplayName("Une image est ajoutée avec l'ordre d'ajout et la version avance")
    void ajouteUneImage() {
        OffresStages offre = offre(StatutOffre.BROUILLON, 0);
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre));
        when(offreImageRepository.compterParOffre("OFF-1")).thenReturn(2);
        when(offreImageRepository.prochainId()).thenReturn("IMG-3");
        when(stockageImage.stocker(eq("OFF-1"), eq("IMG-3"), any(), any()))
                .thenReturn("storage/offres/OFF-1/IMG-3.jpg");

        OffreImage image = ajouter.executer(
                "OFF-1", 0, "photo.jpg", new byte[]{1, 2, 3}, "AG-1");

        assertThat(image.getIdImage()).isEqualTo("IMG-3");
        assertThat(image.getOrdre()).isEqualTo(3);
        assertThat(image.getChemin()).isEqualTo("storage/offres/OFF-1/IMG-3.jpg");
        assertThat(offre.getVersion()).isEqualTo(1);
        verify(offreImageRepository).sauvegarder(image);
        verify(offreRepository).mettreAJour(offre, 0);
    }

    @Test
    @DisplayName("Sixième image refusée (RG-12)")
    void refuseUneSixiemeImage() {
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.BROUILLON, 0)));
        when(offreImageRepository.compterParOffre("OFF-1")).thenReturn(5);

        assertThatThrownBy(() -> ajouter.executer(
                "OFF-1", 0, "photo.jpg", new byte[]{1}, "AG-1"))
                .isInstanceOf(ImagesOffreLimiteException.class);

        verify(stockageImage, never()).stocker(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Une offre publiée n'accepte pas de nouvelle image (RG-13)")
    void refuseSurUneOffrePubliee() {
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.PUBLIEE, 2)));

        assertThatThrownBy(() -> ajouter.executer(
                "OFF-1", 2, "photo.jpg", new byte[]{1}, "AG-1"))
                .isInstanceOf(ModificationOffreImpossibleException.class);
    }

    @Test
    @DisplayName("La suppression d'une image réordonne la galerie et avance la version")
    void supprimeEtReordonne() {
        OffresStages offre = offre(StatutOffre.SUSPENDUE, 1);
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre));

        OffreImage cible = new OffreImage(
                "IMG-1", "storage/offres/OFF-1/IMG-1.jpg",
                LocalDateTime.now(), 1, "OFF-1");
        when(offreImageRepository.trouverParId("IMG-1")).thenReturn(Optional.of(cible));
        OffreImage restante = new OffreImage(
                "IMG-3", "storage/offres/OFF-1/IMG-3.jpg",
                LocalDateTime.now(), 3, "OFF-1");
        when(offreImageRepository.trouverParOffre("OFF-1"))
                .thenReturn(List.of(restante));

        supprimer.executer("OFF-1", "IMG-1", 1, "AG-2");

        verify(stockageImage).supprimer("storage/offres/OFF-1/IMG-1.jpg");
        verify(offreImageRepository).supprimer("IMG-1");
        verify(offreImageRepository).mettreAJourOrdre("IMG-3", 1);
        assertThat(offre.getVersion()).isEqualTo(2);
    }

    @Test
    @DisplayName("Une image d'une autre offre est introuvable")
    void refuseUneImageEtrangere() {
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.BROUILLON, 0)));
        OffreImage autre = new OffreImage(
                "IMG-9", "storage/offres/OFF-9/IMG-9.jpg",
                LocalDateTime.now(), 1, "OFF-9");
        when(offreImageRepository.trouverParId("IMG-9")).thenReturn(Optional.of(autre));

        assertThatThrownBy(() -> supprimer.executer("OFF-1", "IMG-9", 0, "AG-1"))
                .isInstanceOf(ImageOffreIntrouvableException.class);
    }

    @Test
    @DisplayName("Une version périmée bloque l'ajout d'image (RG-19)")
    void refuseUneVersionPerimee() {
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.BROUILLON, 4)));

        assertThatThrownBy(() -> ajouter.executer(
                "OFF-1", 3, "photo.jpg", new byte[]{1}, "AG-1"))
                .isInstanceOf(fonea.ped.entity.exceptions.ConflitVersionException.class);

        verify(offreRepository, never()).mettreAJour(any(), anyInt());
    }
}








