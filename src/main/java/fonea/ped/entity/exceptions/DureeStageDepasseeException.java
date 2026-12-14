package fonea.ped.entity.exceptions;

/**
 * La durée d'une période de stage est limitée à trois mois (RG-46, RG-49).
 */
public class DureeStageDepasseeException extends DomaineException {

    public DureeStageDepasseeException(String message) {
        super(message);
    }
}

