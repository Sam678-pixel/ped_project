package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.convention.model.TypeConvention;
import fonea.ped.entity.diplome.Diplome;
import fonea.ped.entity.securite.Notification;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.offres.ValiderOffreRequest;
import fonea.ped.usecase.*;
import fonea.ped.usecase.offres.ValiderOffreUseCase;
import fonea.ped.usecase.*;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.notification.NotificationsRecrutement;
import fonea.ped.usecase.*;
import fonea.ped.usecase.utilisateur.AgentFoneaRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.notification.DiffusionNotifications;
import fonea.ped.usecase.*;

/**
 * Test d'intÃ©gration du systeme de notifications (RG-22, RG-57).
 *
 * <p>Le cas d'usage reel de publication est branche sur le service reel de
 * notifications et sur une implementation en memoire du port de persistance.
 * Seuls les repositories metier sans lien avec les notifications sont simules.
 * Le scenario verifie la chaine complete : publication, notification de tous
 * les diplomes, persistance puis diffusion temps reel.</p>
 */
class NotificationsSystemeIntegrationTest {

    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final PublicationRepository publicationRepository = mock(PublicationRepository.class);
    private final ConventionRepository conventionRepository = mock(ConventionRepository.class);
    private final SelectionRepository selectionRepository = mock(SelectionRepository.class);
    private final PreselectionRepository preselectionRepository = mock(PreselectionRepository.class);
    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);
    private final AgentFoneaRepository agentFoneaRepository = mock(AgentFoneaRepository.class);
    private final DiplomeRepository diplomeRepository = mock(DiplomeRepository.class);

    private final NotificationRepositoryEnMemoire notificationsPersistees =
            new NotificationRepositoryEnMemoire();
    private final DiffusionEnregistreuse diffusion = new DiffusionEnregistreuse();

    private final NotificationsRecrutement notifications = new NotificationsRecrutement(
            selectionRepository, preselectionRepository, candidatureRepository,
            diplomeRepository, agentFoneaRepository, notificationsPersistees, diffusion);

    private final ValiderOffreUseCase validerOffre = new ValiderOffreUseCase(
            offreRepository, publicationRepository, conventionRepository, notifications);

    @BeforeEach
    void preparer() {
        when(diplomeRepository.trouverTous()).thenReturn(List.of(
                new Diplome("DIP-1", "Ndayishimiye", "Alice",
                        LocalDate.of(2000, 1, 1), "F", "Licence", "2025",
                        "Informatique", "USR-1"),
                new Diplome("DIP-2", "Nkurunziza", "Bob",
                        LocalDate.of(1999, 6, 15), "M", "Master", "2024",
                        "Gestion", "USR-2")));
        when(publicationRepository.trouverParOffre("OFF-1")).thenReturn(List.of());
        when(publicationRepository.prochainId()).thenReturn("PUB-1");
        when(conventionRepository.trouverParId("CNV-1"))
                .thenReturn(Optional.of(convention()));
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.EN_ATTENTE, false)));
    }

    @Test
    @DisplayName("La premiÃ¨re publication notifie tous les diplÃ´mÃ©s et les diffuse (RG-22)")
    void premierePublicationNotifieTousLesDiplomes() {
        validerOffre.executer(new ValiderOffreRequest("OFF-1", 0, "DIR-1", "AG-1", null));

        List<Notification> enregistrees = notificationsPersistees.trouverToutes();
        assertThat(enregistrees)
                .extracting(Notification::getIdUtilisateur)
                .containsExactlyInAnyOrder("USR-1", "USR-2");
        assertThat(enregistrees)
                .extracting(Notification::getTypeNotification)
                .containsOnly(NotificationsRecrutement.OFFRE_PUBLIEE);
        assertThat(enregistrees)
                .extracting(Notification::getMessage)
                .allMatch(message -> message.contains("Stage dÃ©veloppeur"));
        assertThat(enregistrees).noneMatch(Notification::isLue);

        assertThat(diffusion.destinataires).containsExactlyInAnyOrder("USR-1", "USR-2");
        assertThat(diffusion.publiees).hasSize(2);
    }

    @Test
    @DisplayName("Une republication ne renvoie pas de notification (RG-22)")
    void republicationNeNotifiePas() {
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.SUSPENDUE, true)));

        validerOffre.executer(new ValiderOffreRequest("OFF-1", 0, "DIR-1", "AG-1", null));

        assertThat(notificationsPersistees.trouverToutes()).isEmpty();
        assertThat(diffusion.publiees).isEmpty();
    }

    private static OffresStages offre(StatutOffre statut, boolean dejaPubliee) {
        return new OffresStages(
                "OFF-1", "Stage dÃ©veloppeur", "Description", "Bujumbura", 6, statut, 2,
                "POS-1", "DOM-1", "CNV-1", LocalDate.now().plusDays(30), 0,
                "AG-1", "AG-1", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().minusHours(1),
                null, null, dejaPubliee);
    }

    private static Convention convention() {
        return new Convention(
                "CNV-1", LocalDate.now().plusDays(60), 10.0, 5.0,
                StatutConvention.ACTIVE, new TypeConvention("TYP_STAGE"), "ENT-1",
                "storage/conventions/CNV-1.pdf", "hash-1");
    }

    /** Double de test qui conserve la trace des diffusions. */
    private static final class DiffusionEnregistreuse implements DiffusionNotifications {

        private final List<String> destinataires = new ArrayList<>();
        private final List<Notification> publiees = new ArrayList<>();

        @Override
        public void publier(String idUtilisateur, Notification notification) {
            destinataires.add(idUtilisateur);
            publiees.add(notification);
        }
    }
}





