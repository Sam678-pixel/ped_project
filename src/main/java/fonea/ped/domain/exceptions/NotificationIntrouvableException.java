package fonea.ped.domain.exceptions;

/** Notification demandée inexistante pour l'utilisateur connecté (RG-57). */
public class NotificationIntrouvableException extends DomaineException {

    public NotificationIntrouvableException(Object idNotification) {
        super("La notification avec l'id " + idNotification + " est introuvable.");
    }
}
