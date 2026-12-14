package fonea.ped.usecase.notification;

import java.util.List;
import java.util.Objects;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.exceptions.NotificationIntrouvableException;
import fonea.ped.entity.securite.Notification;
import fonea.ped.usecase.notification.NotificationRepository;

/**
 * Consultation et gestion des notifications de l'utilisateur connecté
 * (RG-57).
 *
 * <p>Les notifications sont strictement personnelles : la portée est vérifiée
 * à chaque opération, une notification appartenant à un autre compte est
 * traitée comme introuvable puis refusée. Le service sert aussi bien le client
 * web que le client mobile, qui partagent le même contrat REST.</p>
 */
@Service
@Transactional
public class NotificationsUtilisateur {

    private final NotificationRepository notificationRepository;

    public NotificationsUtilisateur(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /** Boîte de réception de l'utilisateur, de la plus récente à la plus ancienne. */
    public List<Notification> lister(String idUtilisateur) {
        exigerUtilisateur(idUtilisateur);
        return notificationRepository.trouverParUtilisateur(idUtilisateur);
    }

    /** Nombre de notifications non lues, utilisé par le badge web/mobile. */
    public long compterNonLues(String idUtilisateur) {
        exigerUtilisateur(idUtilisateur);
        return notificationRepository.compterNonLues(idUtilisateur);
    }

    /** Marque une notification personnelle comme lue. */
    public Notification marquerLue(String idUtilisateur, String idNotification) {
        Notification notification = chargerNotificationPersonnelle(idUtilisateur, idNotification);
        if (!notification.isLue()) {
            notification.marquerLue();
            notificationRepository.sauvegarder(notification);
        }
        return notification;
    }

    /** Marque toutes les notifications de l'utilisateur comme lues. */
    public void marquerToutesLues(String idUtilisateur) {
        exigerUtilisateur(idUtilisateur);
        notificationRepository.marquerToutesLues(idUtilisateur);
    }

    /** Supprime une notification personnelle. */
    public void supprimer(String idUtilisateur, String idNotification) {
        chargerNotificationPersonnelle(idUtilisateur, idNotification);
        notificationRepository.supprimer(idNotification);
    }

    private Notification chargerNotificationPersonnelle(String idUtilisateur,
                                                        String idNotification) {
        exigerUtilisateur(idUtilisateur);
        Notification notification = notificationRepository.trouverParId(idNotification)
                .orElseThrow(() -> new NotificationIntrouvableException(idNotification));
        if (!Objects.equals(notification.getIdUtilisateur(), idUtilisateur)) {
            throw new AccessDeniedException(
                    "Cette notification n'appartient pas à votre compte.");
        }
        return notification;
    }

    private static void exigerUtilisateur(String idUtilisateur) {
        if (idUtilisateur == null || idUtilisateur.isBlank()) {
            throw new IllegalArgumentException(
                    "L'utilisateur destinataire de la notification est obligatoire.");
        }
    }
}


