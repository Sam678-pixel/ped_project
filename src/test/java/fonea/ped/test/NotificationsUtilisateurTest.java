package fonea.ped.test;



import static org.assertj.core.api.Assertions.assertThat;

import static org.assertj.core.api.Assertions.assertThatThrownBy;



import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.api.Test;

import org.springframework.security.access.AccessDeniedException;



import fonea.ped.entity.exceptions.NotificationIntrouvableException;

import fonea.ped.entity.securite.Notification;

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

 * Consultation et acquittement des notifications personnelles (RG-57).

 */

class NotificationsUtilisateurTest {



    private static final String ALICE = "USR-ALICE";

    private static final String BOB = "USR-BOB";



    private NotificationRepositoryEnMemoire repository;

    private NotificationsUtilisateur service;



    @BeforeEach

    void preparer() {

        repository = new NotificationRepositoryEnMemoire();

        service = new NotificationsUtilisateur(repository);

        repository.sauvegarder(new Notification("NTF-1", "OFFRE_PUBLIEE",

                "Nouvelle offre de stage publiée : Développeur", ALICE));

        repository.sauvegarder(new Notification("NTF-2", "ENTRETIEN_PLANIFIE",

                "Entretien planifié le 20/11/2026", ALICE));

        repository.sauvegarder(new Notification("NTF-3", "CONTRAT_PROPOSE",

                "Un contrat vous est proposé", BOB));

    }



    @Test

    @DisplayName("Chaque utilisateur ne voit que ses propres notifications")

    void listeLesNotificationsDeLUtilisateur() {

        assertThat(service.lister(ALICE))

                .extracting(Notification::getIdNotification)

                .containsExactlyInAnyOrder("NTF-1", "NTF-2");

        assertThat(service.lister(BOB))

                .extracting(Notification::getIdNotification)

                .containsExactly("NTF-3");

    }



    @Test

    @DisplayName("Le compteur ne compte que les non-lues de l'utilisateur")

    void compteLesNonLues() {

        assertThat(service.compterNonLues(ALICE)).isEqualTo(2);



        service.marquerLue(ALICE, "NTF-1");



        assertThat(service.compterNonLues(ALICE)).isEqualTo(1);

        assertThat(service.compterNonLues(BOB)).isEqualTo(1);

    }



    @Test

    @DisplayName("Marquer une notification lue la persiste")

    void marqueUneNotificationLue() {

        Notification notification = service.marquerLue(ALICE, "NTF-1");



        assertThat(notification.isLue()).isTrue();

        assertThat(repository.trouverParId("NTF-1")).get()

                .extracting(Notification::isLue).isEqualTo(true);

    }



    @Test

    @DisplayName("Une notification d'un autre compte est refusée")

    void refuseUneNotificationDUnAutreCompte() {

        assertThatThrownBy(() -> service.marquerLue(ALICE, "NTF-3"))

                .isInstanceOf(AccessDeniedException.class)

                .hasMessageContaining("appartient pas");



        assertThatThrownBy(() -> service.supprimer(ALICE, "NTF-3"))

                .isInstanceOf(AccessDeniedException.class);

        assertThat(repository.trouverParId("NTF-3")).isPresent();

    }



    @Test

    @DisplayName("Une notification inconnue est signalée")

    void signaleUneNotificationInconnue() {

        assertThatThrownBy(() -> service.marquerLue(ALICE, "NTF-404"))

                .isInstanceOf(NotificationIntrouvableException.class);

    }



    @Test

    @DisplayName("Marquer toutes les notifications lues ne touche que le destinataire")

    void marqueToutesLesNotificationsLues() {

        service.marquerToutesLues(ALICE);



        assertThat(service.compterNonLues(ALICE)).isZero();

        assertThat(service.compterNonLues(BOB)).isEqualTo(1);

    }



    @Test

    @DisplayName("Supprimer une notification personnelle la retire du stockage")

    void supprimeUneNotificationPersonnelle() {

        service.supprimer(ALICE, "NTF-2");



        assertThat(repository.trouverParId("NTF-2")).isEmpty();

        assertThat(service.lister(ALICE)).hasSize(1);

    }



    @Test

    @DisplayName("L'utilisateur est obligatoire")

    void exigeUnUtilisateur() {

        assertThatThrownBy(() -> service.lister("  "))

                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> service.compterNonLues(null))

                .isInstanceOf(IllegalArgumentException.class);

    }

}







