package fonea.ped.usecase.notification;

import fonea.ped.entity.securite.Notification;

/**
 * Port de sortie de la diffusion temps réel des notifications (RG-57).
 *
 * <p>Le canal web/mobile est un flux poussé : chaque client authentifié ouvre
 * un abonnement et reçoit les notifications au fil de leur enregistrement. La
 * persistance reste assurée par {@link NotificationRepository} ; la diffusion
 * n'est qu'un accélérateur, jamais la source de vérité.</p>
 */
public interface DiffusionNotifications {

    /** Pousse une notification déjà persistée vers les abonnés d'un utilisateur. */
    void publier(String idUtilisateur, Notification notification);
}

