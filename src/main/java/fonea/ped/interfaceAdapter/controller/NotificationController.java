package fonea.ped.interfaceAdapter.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import fonea.ped.entity.securite.Notification;
import fonea.ped.infrastructure.securite.UtilisateurCourant;
import fonea.ped.interfaceAdapter.controller.ApiDtos.CompteurNotificationsVue;
import fonea.ped.interfaceAdapter.controller.ApiDtos.NotificationVue;
import fonea.ped.interfaceAdapter.gateways.SseDiffusionNotifications;
import fonea.ped.usecase.notification.NotificationsUtilisateur;

/**
 * API des notifications personnelles (RG-57).
 *
 * <p>Le même contrat sert le client web et le client mobile : consultation de
 * la boîte de réception, compteur de non-lues, acquittement, suppression et
 * flux temps réel. Aucune notification d'un autre compte n'est accessible.</p>
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationsUtilisateur notifications;
    private final SseDiffusionNotifications diffusion;
    private final UtilisateurCourant utilisateurCourant;

    public NotificationController(NotificationsUtilisateur notifications,
                                  SseDiffusionNotifications diffusion,
                                  UtilisateurCourant utilisateurCourant) {
        this.notifications = notifications;
        this.diffusion = diffusion;
        this.utilisateurCourant = utilisateurCourant;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_NOTIFICATION_RECEVOIR')")
    public List<NotificationVue> lister() {
        return notifications.lister(utilisateurCourant.id()).stream()
                .map(NotificationController::vue)
                .toList();
    }

    @GetMapping("/compteur")
    @PreAuthorize("hasAuthority('PERM_NOTIFICATION_RECEVOIR')")
    public CompteurNotificationsVue compter() {
        String idUtilisateur = utilisateurCourant.id();
        return new CompteurNotificationsVue(
                notifications.lister(idUtilisateur).size(),
                notifications.compterNonLues(idUtilisateur));
    }

    @PostMapping("/{id}/lue")
    @PreAuthorize("hasAuthority('PERM_NOTIFICATION_RECEVOIR')")
    public NotificationVue marquerLue(@PathVariable String id) {
        Notification notification = notifications.marquerLue(utilisateurCourant.id(), id);
        return vue(notification);
    }

    @PostMapping("/lues")
    @PreAuthorize("hasAuthority('PERM_NOTIFICATION_RECEVOIR')")
    public ResponseEntity<Void> marquerToutesLues() {
        notifications.marquerToutesLues(utilisateurCourant.id());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_NOTIFICATION_RECEVOIR')")
    public ResponseEntity<Void> supprimer(@PathVariable String id) {
        notifications.supprimer(utilisateurCourant.id(), id);
        return ResponseEntity.noContent().build();
    }

    /** Flux temps réel consommé par les clients web et mobile. */
    @GetMapping(value = "/flux", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAuthority('PERM_NOTIFICATION_RECEVOIR')")
    public SseEmitter flux() {
        return diffusion.abonner(utilisateurCourant.id());
    }

    private static NotificationVue vue(Notification notification) {
        return new NotificationVue(
                notification.getIdNotification(),
                notification.getTypeNotification(),
                notification.getMessage(),
                notification.isLue(),
                notification.getDateEnvoi());
    }
}



