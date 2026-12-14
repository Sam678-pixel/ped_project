package fonea.ped.test;

import fonea.ped.usecase.offres.ValiderOffreUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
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
import fonea.ped.entity.Offres.Publication;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.convention.model.TypeConvention;
import fonea.ped.entity.exceptions.ConflitVersionException;
import fonea.ped.entity.exceptions.ConventionNonActiveException;
import fonea.ped.entity.exceptions.DateInvalideException;
import fonea.ped.entity.exceptions.OffreIntrouvableException;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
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
 * Tests de la validation/publication d'une offre par le Directeur de la
 * Publication (RG-15, RG-16, RG-19, RG-22).
 */
class ValiderOffreUseCaseTest {

    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final PublicationRepository publicationRepository = mock(PublicationRepository.class);
    private final ConventionRepository conventionRepository = mock(ConventionRepository.class);
    private final NotificationsRecrutement notifications = mock(NotificationsRecrutement.class);
    private final ValiderOffreUseCase useCase = new ValiderOffreUseCase(
            offreRepository, publicationRepository, conventionRepository, notifications);

    private static OffresStages offre(StatutOffre statut, LocalDate cloture, int version,
                                      boolean dejaPubliee) {
        return new OffresStages(
                "OFF-1", "Stage développeur", "Description", "Bujumbura", 6, statut, 2,
                "POS-1", "DOM-1", "CNV-1", cloture, version,
                "AG-1", "AG-1", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().minusHours(1),
                null, null, dejaPubliee);
    }

    private static Convention convention(StatutConvention statut) {
        return new Convention(
                "CNV-1", LocalDate.now().plusDays(10), 10.0, 5.0,
                statut, new TypeConvention("TYP_STAGE"), "ENT-1",
                "storage/conventions/CNV-1.pdf", "hash-1");
    }

    private void preparer(OffresStages offre, StatutConvention statutConvention) {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre));
        when(conventionRepository.trouverParId("CNV-1"))
                .thenReturn(Optional.of(convention(statutConvention)));
    }

    @Test
    @DisplayName("Une offre en attente est publiee et une trace de publication est creee")
    void publieUneOffreEnAttente() {
        LocalDate cloture = LocalDate.now().plusDays(30);
        preparer(offre(StatutOffre.EN_ATTENTE, cloture, 1, false), StatutConvention.ACTIVE);
        when(publicationRepository.prochainId()).thenReturn("PUB-1");

        ValiderOffreResponse reponse = useCase.executer(
                new ValiderOffreRequest("OFF-1", 1, "DIR-1", "AG-1", null));

        assertThat(reponse.getIdPublication()).isEqualTo("PUB-1");
        assertThat(reponse.getStatutOffre()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(reponse.isPremierePublication()).isTrue();
        assertThat(reponse.getDateCloture()).isEqualTo(cloture);

        verify(offreRepository).mettreAJour(any(OffresStages.class), anyInt());
        verify(publicationRepository).sauvegarder(any(Publication.class));
        verify(notifications).notifierTousLesDiplomes(
                eq(NotificationsRecrutement.OFFRE_PUBLIEE),
                contains("Stage développeur"));
    }

    @Test
    @DisplayName("La date de cloture fournie remplace celle de l'offre")
    void appliqueLaNouvelleDateDeCloture() {
        LocalDate nouvelle = LocalDate.now().plusDays(45);
        preparer(offre(StatutOffre.EN_ATTENTE, LocalDate.now().plusDays(30), 0, false),
                StatutConvention.ACTIVE);
        when(publicationRepository.prochainId()).thenReturn("PUB-1");

        ValiderOffreResponse reponse = useCase.executer(
                new ValiderOffreRequest("OFF-1", 0, "DIR-1", "AG-1", nouvelle));

        assertThat(reponse.getDateCloture()).isEqualTo(nouvelle);
    }

    @Test
    @DisplayName("Republier une offre suspendue n'est pas une premiere publication (RG-22)")
    void republicationApresSuspension() {
        preparer(offre(StatutOffre.SUSPENDUE, LocalDate.now().plusDays(30), 4, true),
                StatutConvention.ACTIVE);
        when(publicationRepository.prochainId()).thenReturn("PUB-1");

        ValiderOffreResponse reponse = useCase.executer(
                new ValiderOffreRequest("OFF-1", 4, "DIR-1", "AG-1", null));

        assertThat(reponse.isPremierePublication()).isFalse();
        assertThat(reponse.getStatutOffre()).isEqualTo(StatutOffre.PUBLIEE);
        verify(notifications, never()).notifierTousLesDiplomes(anyString(), anyString());
    }

    @Test
    @DisplayName("Une offre introuvable est signalee")
    void refuseUneOffreIntrouvable() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(
                new ValiderOffreRequest("OFF-1", 0, "DIR-1", "AG-1", null)))
                .isInstanceOf(OffreIntrouvableException.class);
    }

    @Test
    @DisplayName("Une version perimee est refusee (RG-19)")
    void refuseUneVersionPerimee() {
        preparer(offre(StatutOffre.EN_ATTENTE, LocalDate.now().plusDays(30), 3, false),
                StatutConvention.ACTIVE);

        assertThatThrownBy(() -> useCase.executer(
                new ValiderOffreRequest("OFF-1", 2, "DIR-1", "AG-1", null)))
                .isInstanceOf(ConflitVersionException.class);

        verify(publicationRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une convention non active empêche la publication")
    void refuseUneConventionNonActive() {
        preparer(offre(StatutOffre.EN_ATTENTE, LocalDate.now().plusDays(30), 0, false),
                StatutConvention.RESILIEE);

        assertThatThrownBy(() -> useCase.executer(
                new ValiderOffreRequest("OFF-1", 0, "DIR-1", "AG-1", null)))
                .isInstanceOf(ConventionNonActiveException.class);

        verify(publicationRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une date de cloture passee est refusee")
    void refuseUneDateDeCloturePassee() {
        preparer(offre(StatutOffre.EN_ATTENTE, LocalDate.now().plusDays(30), 0, false),
                StatutConvention.ACTIVE);

        assertThatThrownBy(() -> useCase.executer(
                new ValiderOffreRequest("OFF-1", 0, "DIR-1", "AG-1",
                        LocalDate.now().minusDays(1))))
                .isInstanceOf(DateInvalideException.class);

        verify(publicationRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un brouillon ne peut pas etre valide")
    void refuseUnBrouillon() {
        preparer(offre(StatutOffre.BROUILLON, LocalDate.now().plusDays(30), 0, false),
                StatutConvention.ACTIVE);

        assertThatThrownBy(() -> useCase.executer(
                new ValiderOffreRequest("OFF-1", 0, "DIR-1", "AG-1", null)))
                .isInstanceOf(fonea.ped.entity.exceptions.TransitionOffreImpossibleException.class);

        verify(publicationRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Republier met a jour la trace de publication existante")
    void realigneLaPublicationExistante() {
        preparer(offre(StatutOffre.SUSPENDUE, LocalDate.now().plusDays(20), 2, true),
                StatutConvention.ACTIVE);
        Publication existante = new Publication(
                "PUB-0", LocalDate.now().minusDays(5), LocalDate.now().plusDays(10),
                "AG-1", "OFF-1");
        when(publicationRepository.trouverParOffre("OFF-1"))
                .thenReturn(java.util.List.of(existante));

        useCase.executer(new ValiderOffreRequest("OFF-1", 2, "DIR-1", "AG-1", null));

        assertThat(existante.getDateExpiration())
                .isEqualTo(LocalDate.now().plusDays(20));
        verify(publicationRepository).sauvegarder(existante);
    }
}








