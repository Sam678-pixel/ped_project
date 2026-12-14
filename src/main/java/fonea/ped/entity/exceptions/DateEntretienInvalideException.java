package fonea.ped.entity.exceptions;

/** La date et l'heure de l'entretien sont absentes ou déjà passées. */
public class DateEntretienInvalideException extends DomaineException {

    public DateEntretienInvalideException(String message) {
        super(message);
    }
}

