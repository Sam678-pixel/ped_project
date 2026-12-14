package fonea.ped.usecase.notification;

import fonea.ped.entity.securite.Notification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cas d'usage et orchestration liÃ©s aux notifications (RG-57).
 * Centralise toutes les actions liÃ©es aux notifications :
 * consultation personnelle, notifications de recrutement et diffusion temps rÃ©el.
 */
@Service
@Transactional
public class NotificationUseCase {

    private final NotificationRepository notificationRepository;
    private final NotificationsUtilisateur notificationsUtilisateur;
    private final NotificationsRecrutement notificationsRecrutement;

    public NotificationUseCase(NotificationRepository notificationRepository,
                               NotificationsUtilisateur notificationsUtilisateur,
                               NotificationsRecrutement notificationsRecrutement) {
        this.notificationRepository = notificationRepository;
        this.notificationsUtilisateur = notificationsUtilisateur;
        this.notificationsRecrutement = notificationsRecrutement;
    }
}
